package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Bottom-bar and header icons, hand-drawn to match the v62 Cupertino-style
 * look: filled variant when selected, outlined when not.
 */
object ShaghlIcons {

    private const val VP = 24f

    // ---- Home (house) ----
    val HomeFilled: ImageVector by lazy {
        ImageVector.Builder("home_fill", VP.dp, VP.dp, VP, VP).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 3f); lineTo(2f, 12f); horizontalLineTo(5f)
                verticalLineTo(20f); horizontalLineTo(10f); verticalLineTo(14f)
                horizontalLineTo(14f); verticalLineTo(20f); horizontalLineTo(19f)
                verticalLineTo(12f); horizontalLineTo(22f); close()
            }
        }.build()
    }

    val HomeOutline: ImageVector by lazy {
        ImageVector.Builder("home", VP.dp, VP.dp, VP, VP).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 11f); lineTo(12f, 3.5f); lineTo(20.5f, 11f)
                moveTo(5.5f, 9.5f); verticalLineTo(20f); horizontalLineTo(18.5f); verticalLineTo(9.5f)
                moveTo(9.5f, 20f); verticalLineTo(14f); horizontalLineTo(14.5f); verticalLineTo(20f)
            }
        }.build()
    }

    // ---- Jobs (briefcase) ----
    val JobsFilled: ImageVector by lazy {
        ImageVector.Builder("briefcase_fill", VP.dp, VP.dp, VP, VP).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(20f, 6f); horizontalLineTo(16f); verticalLineTo(4f)
                curveTo(16f, 2.89f, 15.11f, 2f, 14f, 2f); horizontalLineTo(10f)
                curveTo(8.89f, 2f, 8f, 2.89f, 8f, 4f); verticalLineTo(6f)
                horizontalLineTo(4f); curveTo(2.89f, 6f, 2.01f, 6.89f, 2.01f, 8f)
                lineTo(2f, 19f); curveTo(2f, 20.11f, 2.89f, 21f, 4f, 21f)
                horizontalLineTo(20f); curveTo(21.11f, 21f, 22f, 20.11f, 22f, 19f)
                verticalLineTo(8f); curveTo(22f, 6.89f, 21.11f, 6f, 20f, 6f)
                close()
                moveTo(14f, 6f); horizontalLineTo(10f); verticalLineTo(4f)
                horizontalLineTo(14f); verticalLineTo(6f); close()
            }
        }.build()
    }

    val JobsOutline: ImageVector by lazy {
        ImageVector.Builder("briefcase", VP.dp, VP.dp, VP, VP).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 6f); verticalLineTo(4.8f)
                curveTo(9f, 4.24f, 9.24f, 3.8f, 9.8f, 3.8f); horizontalLineTo(14.2f)
                curveTo(14.76f, 3.8f, 15f, 4.24f, 15f, 4.8f); verticalLineTo(6f)
                moveTo(4f, 6f); horizontalLineTo(20f)
                moveTo(4f, 6f); curveTo(2.9f, 6f, 2f, 6.9f, 2f, 8f); verticalLineTo(19f)
                curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f); horizontalLineTo(20f)
                curveTo(21.1f, 21f, 22f, 20.1f, 22f, 19f); verticalLineTo(8f)
                curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                moveTo(2f, 12.5f); horizontalLineTo(22f)
            }
        }.build()
    }

    // ---- Platform (text bubble with dots) ----
    val PlatformFilled: ImageVector by lazy {
        ImageVector.Builder("textbubble_fill", VP.dp, VP.dp, VP, VP).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(20f, 2f); horizontalLineTo(4f)
                curveTo(2.9f, 2f, 2.01f, 2.9f, 2.01f, 4f); lineTo(2f, 22f)
                lineTo(6f, 18f); horizontalLineTo(20f)
                curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
                moveTo(7f, 9f); horizontalLineTo(9f); verticalLineTo(11f); horizontalLineTo(7f); close()
                moveTo(11f, 9f); horizontalLineTo(13f); verticalLineTo(11f); horizontalLineTo(11f); close()
                moveTo(15f, 9f); horizontalLineTo(17f); verticalLineTo(11f); horizontalLineTo(15f); close()
            }
        }.build()
    }

    val PlatformOutline: ImageVector by lazy {
        ImageVector.Builder("textbubble", VP.dp, VP.dp, VP, VP).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 2.5f); horizontalLineTo(4f)
                curveTo(2.9f, 2.5f, 2f, 3.4f, 2f, 4.5f); verticalLineTo(16f)
                curveTo(2f, 17.1f, 2.9f, 18f, 4f, 18f); horizontalLineTo(6f)
                lineTo(2f, 22f); verticalLineTo(4.5f)
            }
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 2.5f); curveTo(21.1f, 2.5f, 22f, 3.4f, 22f, 4.5f); verticalLineTo(16f)
                curveTo(22f, 17.1f, 21.1f, 18f, 20f, 18f); horizontalLineTo(6f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.9f, 8.9f); horizontalLineTo(8.1f); verticalLineTo(11.1f); horizontalLineTo(5.9f); close()
                moveTo(10.9f, 8.9f); horizontalLineTo(13.1f); verticalLineTo(11.1f); horizontalLineTo(10.9f); close()
                moveTo(15.9f, 8.9f); horizontalLineTo(18.1f); verticalLineTo(11.1f); horizontalLineTo(15.9f); close()
            }
        }.build()
    }

    // ---- Messages (chat bubble) ----
    val MessagesFilled: ImageVector by lazy {
        ImageVector.Builder("chat_fill", VP.dp, VP.dp, VP, VP).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(20f, 2f); horizontalLineTo(4f)
                curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f); verticalLineTo(22f)
                lineTo(6f, 18f); horizontalLineTo(20f)
                curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
            }
        }.build()
    }

    val MessagesOutline: ImageVector by lazy {
        ImageVector.Builder("chat", VP.dp, VP.dp, VP, VP).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 2.5f); horizontalLineTo(20f)
                curveTo(21.1f, 2.5f, 22f, 3.4f, 22f, 4.5f); verticalLineTo(16f)
                curveTo(22f, 17.1f, 21.1f, 18f, 20f, 18f); horizontalLineTo(6f)
                lineTo(2f, 22f); verticalLineTo(4.5f)
                curveTo(2f, 3.4f, 2.9f, 2.5f, 4f, 2.5f); close()
            }
        }.build()
    }

    // ---- Profile (person) ----
    val ProfileFilled: ImageVector by lazy {
        ImageVector.Builder("person_fill", VP.dp, VP.dp, VP, VP).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 12f)
                curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
                curveTo(16f, 5.79f, 14.21f, 4f, 12f, 4f)
                curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
                curveTo(8f, 10.21f, 9.79f, 12f, 12f, 12f); close()
                moveTo(12f, 14f)
                curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f); verticalLineTo(20f)
                horizontalLineTo(20f); verticalLineTo(18f)
                curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f); close()
            }
        }.build()
    }

    val ProfileOutline: ImageVector by lazy {
        ImageVector.Builder("person", VP.dp, VP.dp, VP, VP).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 12.5f)
                curveTo(14.35f, 12.5f, 16.2f, 10.65f, 16.2f, 8.3f)
                curveTo(16.2f, 5.95f, 14.35f, 4.1f, 12f, 4.1f)
                curveTo(9.65f, 4.1f, 7.8f, 5.95f, 7.8f, 8.3f)
                curveTo(7.8f, 10.65f, 9.65f, 12.5f, 12f, 12.5f); close()
                moveTo(4f, 20f)
                curveTo(4f, 16.6f, 8.2f, 14.5f, 12f, 14.5f)
                curveTo(15.8f, 14.5f, 20f, 16.6f, 20f, 20f)
            }
        }.build()
    }
}
