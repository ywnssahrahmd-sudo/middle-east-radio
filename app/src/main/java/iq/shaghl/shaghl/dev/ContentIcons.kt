package iq.shaghl.shaghl.dev

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Phosphor icons (regular + fill) for the posts feed, matching the header icon set. */
object ContentIcons {
    val Heart: ImageVector by lazy {
        ImageVector.Builder("heart", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M178 40C157.35 40 139.27 48.88 128 63.89C116.73 48.88 98.65 40 78 40C43.77 40.04 16.04 67.77 16 102C16 172 119.79 228.66 124.21 231C126.58 232.27 129.42 232.27 131.79 231C136.21 228.66 240 172 240 102C239.96 67.77 212.23 40.04 178 40ZM128 214.8C109.74 204.16 32 155.69 32 102C32.03 76.61 52.61 56.03 78 56C97.45 56 113.78 66.36 120.6 83C121.83 86 124.76 87.96 128 87.96C131.24 87.96 134.17 86 135.4 83C142.22 66.33 158.55 56 178 56C203.39 56.03 223.97 76.61 224 102C224 155.61 146.24 204.15 128 214.8Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val HeartFill: ImageVector by lazy {
        ImageVector.Builder("heart_fill", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M240 102C240 172 136.21 228.66 131.79 231C129.42 232.27 126.58 232.27 124.21 231C119.79 228.66 16 172 16 102C16.04 67.77 43.77 40.04 78 40C98.65 40 116.73 48.88 128 63.89C139.27 48.88 157.35 40 178 40C212.23 40.04 239.96 67.77 240 102Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val ChatCircle: ImageVector by lazy {
        ImageVector.Builder("chat_circle", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128 24C91.48 23.99 57.63 43.14 38.82 74.45C20.02 105.76 19.01 144.64 36.18 176.88L24.83 210.93C22.91 216.68 24.41 223.02 28.69 227.31C32.98 231.59 39.32 233.09 45.07 231.17L79.12 219.82C117.33 240.14 164.12 234.68 196.63 206.11C229.13 177.53 240.54 131.82 225.28 91.33C210.02 50.83 171.27 24.02 128 24ZM128 216C112.53 216.01 97.33 211.94 83.94 204.19C81.96 203.04 79.58 202.8 77.4 203.52L40 216L52.47 178.6C53.2 176.43 52.96 174.04 51.81 172.06C31.87 137.58 37.57 94 65.72 65.81C93.87 37.63 137.44 31.87 171.95 51.77C206.46 71.67 223.29 112.27 212.99 150.75C202.7 189.23 167.83 215.99 128 216Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
}
