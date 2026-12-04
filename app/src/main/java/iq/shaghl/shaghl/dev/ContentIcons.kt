package iq.shaghl.shaghl.dev

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Phosphor icons (regular + fill) for the posts feed, matching the header icon set. */
object ContentIcons {
    val Smiley: ImageVector by lazy {
        ImageVector.Builder("smiley", 24.dp, 24.dp, 24f, 24f).apply {
            addPath(addPathNodes("M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8zM15.5,11c0.83,0 1.5,-0.67 1.5,-1.5S16.33,8 15.5,8 14,8.67 14,9.5s0.67,1.5 1.5,1.5zM8.5,11c0.83,0 1.5,-0.67 1.5,-1.5S9.33,8 8.5,8 7,8.67 7,9.5 7.67,11 8.5,11zM12,17.5c2.33,0 4.31,-1.46 5.11,-3.5H6.89c0.8,2.04 2.78,3.5 5.11,3.5z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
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
    val Bookmark: ImageVector by lazy {
        ImageVector.Builder("bookmark", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M184,32H72A16,16,0,0,0,56,48V224a8,8,0,0,0,12.24,6.78L128,193.43l59.77,37.35A8,8,0,0,0,200,224V48A16,16,0,0,0,184,32Zm0,177.57-51.77-32.35a8,8,0,0,0-8.48,0L72,209.57V48H184Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    // 4g: Phosphor paper-plane-tilt (regular) — points NE; the caller rotates it to point UP.
    val PaperPlane: ImageVector by lazy {
        ImageVector.Builder("paper_plane", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M227.32,28.68a16,16,0,0,0-15.66-4.08l-.15,0L19.57,82.84a16,16,0,0,0-2.49,29.8L102,154l41.3,84.87A15.86,15.86,0,0,0,157.74,248q.69,0,1.38-.06a15.88,15.88,0,0,0,14-11.51l58.2-191.94c0-.05,0-.1,0-.15A16,16,0,0,0,227.32,28.68ZM157.83,231.85l-.05.14,0-.07-40.06-82.3,48-48a8,8,0,0,0-11.31-11.31l-48,48L24.08,98.25l-.07,0,.14,0L216,40Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val BookmarkFill: ImageVector by lazy {
        ImageVector.Builder("bookmark_fill", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M184,32H72A16,16,0,0,0,56,48V224a8,8,0,0,0,12.24,6.78L128,193.43l59.77,37.35A8,8,0,0,0,200,224V48A16,16,0,0,0,184,32Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val ChatCircle: ImageVector by lazy {
        ImageVector.Builder("chat_circle", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128 24C91.48 23.99 57.63 43.14 38.82 74.45C20.02 105.76 19.01 144.64 36.18 176.88L24.83 210.93C22.91 216.68 24.41 223.02 28.69 227.31C32.98 231.59 39.32 233.09 45.07 231.17L79.12 219.82C117.33 240.14 164.12 234.68 196.63 206.11C229.13 177.53 240.54 131.82 225.28 91.33C210.02 50.83 171.27 24.02 128 24ZM128 216C112.53 216.01 97.33 211.94 83.94 204.19C81.96 203.04 79.58 202.8 77.4 203.52L40 216L52.47 178.6C53.2 176.43 52.96 174.04 51.81 172.06C31.87 137.58 37.57 94 65.72 65.81C93.87 37.63 137.44 31.87 171.95 51.77C206.46 71.67 223.29 112.27 212.99 150.75C202.7 189.23 167.83 215.99 128 216Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val Flag: ImageVector by lazy {
        ImageVector.Builder("flag", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M42.76,50A8,8,0,0,0,40,56V224a8,8,0,0,0,16,0V179.77c26.79-21.16,49.87-9.75,76.45,3.41,16.4,8.11,34.06,16.85,53,16.85,13.93,0,28.54-4.75,43.82-18a8,8,0,0,0,2.76-6V56A8,8,0,0,0,218.76,50c-28,24.23-51.72,12.49-79.21-1.12C111.07,34.76,78.78,18.79,42.76,50ZM216,172.25c-26.79,21.16-49.87,9.74-76.45-3.41-25-12.35-52.81-26.13-83.55-8.4V59.79c26.79-21.16,49.87-9.75,76.45,3.4,25,12.35,52.82,26.13,83.55,8.4Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val SealCheck: ImageVector by lazy {
        ImageVector.Builder("seal_check", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M225.86,102.82c-3.77-3.94-7.67-8-9.14-11.57-1.36-3.27-1.44-8.69-1.52-13.94-.15-9.76-.31-20.82-8-28.51s-18.75-7.85-28.51-8c-5.25-.08-10.67-.16-13.94-1.52-3.56-1.47-7.63-5.37-11.57-9.14C146.28,23.51,138.44,16,128,16s-18.27,7.51-25.18,14.14c-3.94,3.77-8,7.67-11.57,9.14C88,40.64,82.56,40.72,77.31,40.8c-9.76.15-20.82.31-28.51,8S41,67.55,40.8,77.31c-.08,5.25-.16,10.67-1.52,13.94-1.47,3.56-5.37,7.63-9.14,11.57C23.51,109.72,16,117.56,16,128s7.51,18.27,14.14,25.18c3.77,3.94,7.67,8,9.14,11.57,1.36,3.27,1.44,8.69,1.52,13.94.15,9.76.31,20.82,8,28.51s18.75,7.85,28.51,8c5.25.08,10.67.16,13.94,1.52,3.56,1.47,7.63,5.37,11.57,9.14C109.72,232.49,117.56,240,128,240s18.27-7.51,25.18-14.14c3.94-3.77,8-7.67,11.57-9.14,3.27-1.36,8.69-1.44,13.94-1.52,9.76-.15,20.82-.31,28.51-8s7.85-18.75,8-28.51c.08-5.25.16-10.67,1.52-13.94,1.47-3.56,5.37-7.63,9.14-11.57C232.49,146.28,240,138.44,240,128S232.49,109.73,225.86,102.82Zm-11.55,39.29c-4.79,5-9.75,10.17-12.38,16.52-2.52,6.1-2.63,13.07-2.73,19.82-.1,7-.21,14.33-3.32,17.43s-10.39,3.22-17.43,3.32c-6.75.1-13.72.21-19.82,2.73-6.35,2.63-11.52,7.59-16.52,12.38S132,224,128,224s-9.15-4.92-14.11-9.69-10.17-9.75-16.52-12.38c-6.1-2.52-13.07-2.63-19.82-2.73-7-.1-14.33-.21-17.43-3.32s-3.22-10.39-3.32-17.43c-.1-6.75-.21-13.72-2.73-19.82-2.63-6.35-7.59-11.52-12.38-16.52S32,132,32,128s4.92-9.15,9.69-14.11,9.75-10.17,12.38-16.52c2.52-6.1,2.63-13.07,2.73-19.82.1-7,.21-14.33,3.32-17.43S70.51,56.9,77.55,56.8c6.75-.1,13.72-.21,19.82-2.73,6.35-2.63,11.52-7.59,16.52-12.38S124,32,128,32s9.15,4.92,14.11,9.69,10.17,9.75,16.52,12.38c6.1,2.52,13.07,2.63,19.82,2.73,7,.1,14.33.21,17.43,3.32s3.22,10.39,3.32,17.43c.1,6.75.21,13.72,2.73,19.82,2.63,6.35,7.59,11.52,12.38,16.52S224,124,224,128,219.08,137.15,214.31,142.11ZM173.66,98.34a8,8,0,0,1,0,11.32l-56,56a8,8,0,0,1-11.32,0l-24-24a8,8,0,0,1,11.32-11.32L112,148.69l50.34-50.35A8,8,0,0,1,173.66,98.34Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val Image: ImageVector by lazy {
        ImageVector.Builder("image", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M216,40H40A16,16,0,0,0,24,56V200a16,16,0,0,0,16,16H216a16,16,0,0,0,16-16V56A16,16,0,0,0,216,40Zm0,16V158.75l-26.07-26.06a16,16,0,0,0-22.63,0l-20,20-44-44a16,16,0,0,0-22.62,0L40,149.37V56ZM40,172l52-52,80,80H40Zm176,28H194.63l-36-36,20-20L216,181.38V200ZM144,100a12,12,0,1,1,12,12A12,12,0,0,1,144,100Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val ImagesSquare: ImageVector by lazy {
        ImageVector.Builder("images_square", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M208,32H80A16,16,0,0,0,64,48V64H48A16,16,0,0,0,32,80V208a16,16,0,0,0,16,16H176a16,16,0,0,0,16-16V192h16a16,16,0,0,0,16-16V48A16,16,0,0,0,208,32ZM80,48H208v69.38l-16.7-16.7a16,16,0,0,0-22.62,0L93.37,176H80Zm96,160H48V80H64v96a16,16,0,0,0,16,16h96Zm32-32H116l64-64,28,28v36Zm-88-64A24,24,0,1,0,96,88,24,24,0,0,0,120,112Zm0-32a8,8,0,1,1-8,8A8,8,0,0,1,120,80Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
}
