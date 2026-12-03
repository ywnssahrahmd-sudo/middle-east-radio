package iq.shaghl.shaghl.dev.net

import java.net.InetAddress
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * Shared HTTP client with the Iraqi-network DNS workaround ported from the
 * Flutter app (lib/core/network.dart ResilientHttpOverrides): some Iraqi ISPs
 * fail to resolve *.supabase.co, so on a system-DNS failure we resolve through
 * DNS-over-HTTPS endpoints by IP literal, in the same order as Flutter.
 */
class IraqiFriendlyDns : okhttp3.Dns {
    private val dohClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // Cached pool: a hung system lookup parks one thread without queueing later lookups.
    private val executor = java.util.concurrent.Executors.newCachedThreadPool()
    private val cache = java.util.concurrent.ConcurrentHashMap<String, List<InetAddress>>()

    private val dohEndpoints = listOf(
        "https://1.1.1.1/dns-query",
        "https://8.8.8.8/resolve",
        "https://9.9.9.9:5053/dns-query",
    )

    override fun lookup(hostname: String): List<InetAddress> {
        cache[hostname]?.let { return it }
        try {
            val r = executor.submit<List<InetAddress>> { okhttp3.Dns.SYSTEM.lookup(hostname) }
                .get(4, TimeUnit.SECONDS)
            if (r.isNotEmpty()) {
                cache[hostname] = r
                return r
            }
        } catch (e: Exception) {
            if (!hostname.endsWith("supabase.co")) throw java.net.UnknownHostException(hostname)
        }
        for (base in dohEndpoints) {
            try {
                val req = Request.Builder()
                    .url("$base?name=$hostname&type=A")
                    .header("accept", "application/dns-json")
                    .build()
                dohClient.newCall(req).execute().use { res ->
                    val body = res.body?.string() ?: return@use
                    val answers = JSONObject(body).optJSONArray("Answer") ?: return@use
                    val out = ArrayList<InetAddress>()
                    for (i in 0 until answers.length()) {
                        val a = answers.optJSONObject(i) ?: continue
                        if (a.optInt("type") == 1) out.add(InetAddress.getByName(a.getString("data")))
                    }
                    if (out.isNotEmpty()) {
                        cache[hostname] = out
                        return out
                    }
                }
            } catch (_: Exception) { /* try the next resolver */ }
        }
        throw java.net.UnknownHostException(hostname)
    }
}

object ResilientHttp {
    val client: OkHttpClient = OkHttpClient.Builder()
        .dns(IraqiFriendlyDns())
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
}
