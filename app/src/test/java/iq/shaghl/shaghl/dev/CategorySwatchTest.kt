package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.shaghl.dev.data.Job
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class CategorySwatchTest {
    private fun job(title: String) = Job(
        id = "x", title = title, description = "", salaryText = null, jobType = "full_time", companyName = null,
        governorateId = 1, governorateNameAr = null, governorateNameCkb = null, governorateNameEn = null,
        qualifications = null, workHours = null, experienceYears = null, skills = emptyList(),
        postedBy = "p", posterName = "p", areaId = null, areaNameAr = null, areaNameCkb = null, areaNameEn = null,
    )

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun category_swatch() {
        val titles = listOf(
            "حلاق", "صيدلاني", "فني مختبر", "طبيب أسنان", "ممرض", "طبيب", "معلم", "حارس أمن", "خدمة عملاء", "مبرمج",
            "مصور", "محاسب", "سائق", "فني تكييف", "كهربائي", "سباك", "نجار", "مبلط سيراميك", "حداد", "ميكانيكي",
            "خياط", "خباز", "طباخ", "عامل نظافة", "مزارع", "عتال", "كاشير", "عامل", "عامل مطعم", "barber", "xyz", "سائق سيارة",
        )
        captureRoboImage("app/build/outputs/roborazzi/category_swatch.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FlowRow(
                        Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        titles.forEach { t ->
                            Column(Modifier.width(72.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                JobSquare(job(t))
                                Text(t, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun jobs_server_empty() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_server_empty.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobsServerEmpty(stringsFor(ShaghlLanguage.Arabic), canPost = true, onPostJob = {})
                }
            }
        }
    }
}
