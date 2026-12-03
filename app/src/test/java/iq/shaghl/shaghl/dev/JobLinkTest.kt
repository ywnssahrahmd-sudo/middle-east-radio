package iq.shaghl.shaghl.dev

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class JobLinkTest {
    private val id = "4bf441fb-7850-4228-a8ec-cf72a840316a"
    private fun view(u: String) = Intent(Intent.ACTION_VIEW, Uri.parse(u))

    @Test fun roundTrip() {
        val short = JobLink.encode(id)
        assertEquals(22, short.length)
        assertEquals(id, JobLink.decode(short))
    }

    @Test fun parsesNewOldAndScheme() {
        assertEquals(id, JobLink.parse(view(JobLink.url(id))))
        assertEquals(id, JobLink.parse(view("https://ywnssahrahmd-sudo.github.io/middle-east-radio/shaghl/job/?id=$id")))
        assertEquals(id, JobLink.parse(view("shaghl://job/$id")))
        assertNull(JobLink.parse(view("https://ywnssahrahmd-sudo.github.io/middle-east-radio/shaghl/j/?garbage")))
    }

    @Test fun urlLength() {
        println("LINK=" + JobLink.url(id) + " len=" + JobLink.url(id).length)
    }
}
