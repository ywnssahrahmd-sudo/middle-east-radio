package iq.shaghl.shaghl.dev

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Small stroked icons for the home action cards, in the v62 outline style. */
object DemoIcons {

    val Document: ImageVector by lazy {
        ImageVector.Builder("doc", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 3f); horizontalLineTo(14f); lineTo(19f, 8f); verticalLineTo(21f)
                horizontalLineTo(6f); close()
                moveTo(14f, 3f); verticalLineTo(8f); horizontalLineTo(19f)
                moveTo(9f, 13f); horizontalLineTo(15.5f)
                moveTo(9f, 16.5f); horizontalLineTo(15.5f)
            }
        }.build()
    }

    val Buildings: ImageVector by lazy {
        ImageVector.Builder("buildings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 20.5f); horizontalLineTo(20.5f)
                moveTo(5f, 20.5f); verticalLineTo(9f); horizontalLineTo(12f); verticalLineTo(20.5f)
                moveTo(12f, 20.5f); verticalLineTo(4.5f); horizontalLineTo(19f); verticalLineTo(20.5f)
                moveTo(14.5f, 8f); horizontalLineTo(16.5f)
                moveTo(14.5f, 11.5f); horizontalLineTo(16.5f)
                moveTo(14.5f, 15f); horizontalLineTo(16.5f)
                moveTo(7f, 12f); horizontalLineTo(10f)
                moveTo(7f, 15.5f); horizontalLineTo(10f)
            }
        }.build()
    }
}
