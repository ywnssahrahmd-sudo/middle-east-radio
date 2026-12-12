package iq.shaghl.shaghl.dev

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import iq.shaghl.core.ui.ShaghlColors
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.core.ui.ShaghlTextField
import iq.shaghl.shaghl.dev.data.GovName

/**
 * Post a property: the write side of the العقارات domain.
 *
 * Photos upload to the listing-media bucket first, then the row inserts, so a
 * listing never points at an image that failed. Everything the database
 * enforces (purpose, type, title 3-80, price >= 0) is checked here first with a
 * readable message instead of a raw PostgREST error.
 */
@Composable
fun PostListingScreen(
    language: ShaghlLanguage,
    viewModel: ListingsViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    userId: String?,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val post by viewModel.post.collectAsStateWithLifecycle()
    val govs by viewModel.governorates.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val myGov by viewModel.myGovernorate.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    var purpose by remember { mutableStateOf("sale") }
    var propertyType by remember { mutableStateOf("apartment") }
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var rooms by remember { mutableStateOf("") }
    var baths by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var govId by remember { mutableStateOf<Int?>(null) }
    var areaId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.resetPost()
        viewModel.loadGovernorates(token, refreshToken)
        viewModel.loadMyGovernorate(token, refreshToken, userId)
    }
    // Iraq-wide app: the governorate is required, so start on the viewer's own.
    LaunchedEffect(myGov) { if (govId == null && myGov != null) govId = myGov }
    LaunchedEffect(govId) { viewModel.loadAreas(token, refreshToken, govId) }
    LaunchedEffect(post.done) { if (post.done) onDone() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents(),
    ) { uris -> if (uris.isNotEmpty()) photos = (photos + uris).take(6) }

    val heading = when (language) {
        ShaghlLanguage.Arabic -> "نشر عقار"
        ShaghlLanguage.Kurdish -> "بڵاوکردنەوەی خانووبەرە"
        else -> "Post a property"
    }
    val backLabel = when (language) {
        ShaghlLanguage.Arabic -> "رجوع"
        ShaghlLanguage.Kurdish -> "گەڕانەوە"
        else -> "Back"
    }
    val purposes = when (language) {
        ShaghlLanguage.Arabic -> listOf("sale" to "للبيع", "rent" to "للإيجار")
        ShaghlLanguage.Kurdish -> listOf("sale" to "بۆ فرۆشتن", "rent" to "بۆ بەکرێدان")
        else -> listOf("sale" to "For sale", "rent" to "For rent")
    }
    val types = when (language) {
        ShaghlLanguage.Arabic -> listOf(
            "apartment" to "شقة", "house" to "بيت", "land" to "أرض",
            "shop" to "محل", "office" to "مكتب",
        )
        ShaghlLanguage.Kurdish -> listOf(
            "apartment" to "شوقە", "house" to "خانوو", "land" to "زەوی",
            "shop" to "دوکان", "office" to "ئۆفیس",
        )
        else -> listOf(
            "apartment" to "Apartment", "house" to "House", "land" to "Land",
            "shop" to "Shop", "office" to "Office",
        )
    }
    val tTitle = when (language) {
        ShaghlLanguage.Arabic -> "عنوان الإعلان"
        ShaghlLanguage.Kurdish -> "ناونیشان"
        else -> "Listing title"
    }
    val tPrice = when (language) {
        ShaghlLanguage.Arabic -> "السعر (دينار)"
        ShaghlLanguage.Kurdish -> "نرخ (دینار)"
        else -> "Price (IQD)"
    }
    val tArea = when (language) {
        ShaghlLanguage.Arabic -> "المساحة (م²)"
        ShaghlLanguage.Kurdish -> "ڕووبەر (م²)"
        else -> "Area (m2)"
    }
    val tRooms = when (language) {
        ShaghlLanguage.Arabic -> "الغرف"
        ShaghlLanguage.Kurdish -> "ژوورەکان"
        else -> "Rooms"
    }
    val tBaths = when (language) {
        ShaghlLanguage.Arabic -> "الحمامات"
        ShaghlLanguage.Kurdish -> "حەمامەکان"
        else -> "Baths"
    }
    val tDistrict = when (language) {
        ShaghlLanguage.Arabic -> "المنطقة / الحي"
        ShaghlLanguage.Kurdish -> "ناوچە"
        else -> "District / area"
    }
    val tDesc = when (language) {
        ShaghlLanguage.Arabic -> "التفاصيل"
        ShaghlLanguage.Kurdish -> "وردەکاری"
        else -> "Details"
    }
    val addPhotos = when (language) {
        ShaghlLanguage.Arabic -> "أضف صور"
        ShaghlLanguage.Kurdish -> "وێنە زیاد بکە"
        else -> "Add photos"
    }
    val submitLabel = when (language) {
        ShaghlLanguage.Arabic -> "نشر العقار"
        ShaghlLanguage.Kurdish -> "بڵاوکردنەوە"
        else -> "Publish"
    }
    val tGov = when (language) {
        ShaghlLanguage.Arabic -> "المحافظة"
        ShaghlLanguage.Kurdish -> "پارێزگا"
        else -> "Governorate"
    }
    val tAreaPick = when (language) {
        ShaghlLanguage.Arabic -> "القضاء (اختياري)"
        ShaghlLanguage.Kurdish -> "قەزا (ئارەزوومەندانە)"
        else -> "District (optional)"
    }
    val pickPlaceholder = when (language) {
        ShaghlLanguage.Arabic -> "اختر"
        ShaghlLanguage.Kurdish -> "هەڵبژێرە"
        else -> "Select"
    }

    fun govLabel(g: GovName): String = when (language) {
        ShaghlLanguage.Arabic -> g.ar
        ShaghlLanguage.Kurdish -> g.ckb
        else -> g.en
    }.ifBlank { g.ar }

    val govOptions = govs.toSortedMap().map { entry -> entry.key to govLabel(entry.value) }
    val areaOptions = areas.map { t ->
        t.first to if (language == ShaghlLanguage.English) t.third.ifBlank { t.second } else t.second
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = backLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ShaghlColors.TextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onBack() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = heading,
                style = MaterialTheme.typography.headlineSmall,
                color = ShaghlColors.TextPrimary,
            )
        }
        Spacer(Modifier.height(18.dp))

        // Purpose: two chips, the active one is the only filled control.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            purposes.forEach { pair ->
                val value = pair.first
                val active = purpose == value
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) ShaghlColors.Primary else ShaghlColors.Surface)
                        .border(1.dp, if (active) ShaghlColors.Primary else ShaghlColors.Hairline, RoundedCornerShape(50))
                        .clickable { purpose = value }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = pair.second,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) ShaghlColors.OnPrimary else ShaghlColors.TextSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // Property type: neutral chips, selection shown by the hairline only.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            types.take(3).forEach { pair ->
                TypeChip(pair.second, propertyType == pair.first) { propertyType = pair.first }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            types.drop(3).forEach { pair ->
                TypeChip(pair.second, propertyType == pair.first) { propertyType = pair.first }
            }
        }
        Spacer(Modifier.height(18.dp))

        GeoOptionsField(
            selected = govOptions.firstOrNull { it.first == govId }?.second,
            placeholder = pickPlaceholder,
            options = govOptions.map { it.second },
            label = tGov,
        ) { picked ->
            govId = govOptions.firstOrNull { it.second == picked }?.first
            areaId = null
            viewModel.clearPostError()
        }
        Spacer(Modifier.height(12.dp))
        GeoOptionsField(
            selected = areaOptions.firstOrNull { it.first == areaId }?.second,
            placeholder = pickPlaceholder,
            options = areaOptions.map { it.second },
            label = tAreaPick,
        ) { picked ->
            areaId = areaOptions.firstOrNull { it.second == picked }?.first
        }
        Spacer(Modifier.height(18.dp))

        ShaghlTextField(value = title, onValueChange = { if (it.length <= 80) title = it }, label = tTitle)
        Spacer(Modifier.height(14.dp))
        ShaghlTextField(value = price, onValueChange = { v -> price = v.filter { it.isDigit() } }, label = tPrice, keyboardType = KeyboardType.Number)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) {
                ShaghlTextField(value = area, onValueChange = { v -> area = v.filter { it.isDigit() } }, label = tArea, keyboardType = KeyboardType.Number)
            }
            Box(Modifier.weight(1f)) {
                ShaghlTextField(value = rooms, onValueChange = { v -> rooms = v.filter { it.isDigit() } }, label = tRooms, keyboardType = KeyboardType.Number)
            }
            Box(Modifier.weight(1f)) {
                ShaghlTextField(value = baths, onValueChange = { v -> baths = v.filter { it.isDigit() } }, label = tBaths, keyboardType = KeyboardType.Number)
            }
        }
        Spacer(Modifier.height(14.dp))
        ShaghlTextField(value = district, onValueChange = { district = it }, label = tDistrict)
        Spacer(Modifier.height(14.dp))
        ShaghlTextField(value = description, onValueChange = { description = it }, label = tDesc)
        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(120.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ShaghlColors.Surface)
                    .border(1.dp, ShaghlColors.Hairline, RoundedCornerShape(12.dp))
                    .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = addPhotos,
                    style = MaterialTheme.typography.labelLarge,
                    color = ShaghlColors.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
            photos.forEach { uri ->
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ShaghlColors.Bg),
                ) {
                    coil.compose.AsyncImage(
                        model = uri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        post.error?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = ShaghlColors.Red,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            )
        }

        if (post.busy) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ShaghlColors.Primary, strokeWidth = 2.dp)
            }
        } else {
            ShaghlPrimaryButton(
                text = submitLabel,
                onClick = {
                    val payload = photos.mapNotNull { uri ->
                        val bytes = try {
                            ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        } catch (_: Exception) { null }
                        if (bytes == null) null else bytes to extOf(ctx.contentResolver.getType(uri))
                    }
                    viewModel.submit(
                        token = token,
                        refresh = refreshToken,
                        userId = userId,
                        purpose = purpose,
                        propertyType = propertyType,
                        title = title,
                        description = description,
                        priceText = price,
                        areaText = area,
                        roomsText = rooms,
                        bathsText = baths,
                        districtText = district,
                        governorateId = govId,
                        areaId = areaId,
                        photos = payload,
                    )
                },
                enabled = title.trim().length >= 3 && price.isNotBlank() && govId != null,
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}

private fun extOf(mime: String?): String = when (mime) {
    "image/png" -> "png"
    "image/webp" -> "webp"
    else -> "jpg"
}

@Composable
private fun TypeChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(ShaghlColors.Surface)
            .border(1.dp, if (active) ShaghlColors.TextPrimary else ShaghlColors.Hairline, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) ShaghlColors.TextPrimary else ShaghlColors.TextSecondary,
        )
    }
}
