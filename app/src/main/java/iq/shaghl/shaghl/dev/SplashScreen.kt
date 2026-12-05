package iq.shaghl.shaghl.dev

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4bd splash (his final pick: #1 on the 8-option sheet - "توهج داكن"): dark navy with a soft blue
 *  glow, white rings logo, "منصة شغل" under it, tagline "شغلك يبدأ من هنا".
 *  Timing (his word): exactly 5 seconds, fixed.
 */
@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF0E2A47), Color(0xFF081627))),
        ),
    ) {
        // soft blue glow behind the logo
        Box(
            Modifier.align(Alignment.Center).offset(y = (-40).dp).size(260.dp).clip(CircleShape)
                .background(Color(0xFF1B4E7E).copy(alpha = 0.35f)),
        )
        Column(
            Modifier.align(Alignment.Center).offset(y = (-40).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.shaghl_mark_white),
                contentDescription = null,
                modifier = Modifier.width(132.dp),
            )
            Spacer(Modifier.height(26.dp))
            Text("منصة شغل", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text(
            "شغلك يبدأ من هنا",
            fontSize = 13.sp,
            color = Color(0xFF9FC3E0).copy(alpha = 0.8f),
            modifier = Modifier.align(Alignment.Center).offset(y = 120.dp),
        )
    }
}
