package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp

/** Exact CupertinoIcons glyphs shipped in v62 (SVG exports from the Flutter project).
 *  Square 528x528 viewport (the font em square): glyph centered horizontally via
 *  translationX=(528-W)/2 so uniform scaling into square boxes never distorts it.
 *  y-flip via group(scaleY=-1, translationY=454) matches the source scale(1,-1). */
object ShaghlIcons {
    val House: ImageVector by lazy {
        ImageVector.Builder("house", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 13.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M110 -33Q61 -33 61 14V209L34 184Q27 177 18 177Q0 177 0 194Q0 202 6 208L225 407Q235 417 250.0 417.0Q265 417 276 407L361 329V402Q361 417 376 417H404Q420 417 420 402V276L494 208Q501 201 501.0 194.0Q501 187 495.5 182.0Q490 177 482 177Q476 177 467 184L439 210V14Q439 -33 391 -33ZM312 143V1H384Q405 1 405 23V241L258 375Q255 378 250 378Q246 378 243 375L96 241V23Q96 1 117 1H188V143Q188 160 205 160H296Q312 160 312 143Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val HouseFill: ImageVector by lazy {
        ImageVector.Builder("house_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 13.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M0 194Q0 202 6 208L225 407Q236 417 250 417Q266 417 276 407L361 329V402Q361 417 377 417H405Q420 417 420 402V275L494 208Q501 201 501.0 194.0Q501 187 495.5 182.0Q490 177 482.0 177.0Q474 177 467 184L258 375Q254 378 250.0 378.0Q246 378 243 375L34 184Q27 177 18 177Q0 177 0 194ZM61 14V170L243 334Q249 338 250 338Q254 338 257 335L439 171V14Q439 -33 391 -33H305V119Q305 135 288 135H213Q196 135 196 119V-33H110Q87 -33 74.0 -20.5Q61 -8 61 14Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Jobs: ImageVector by lazy {
        ImageVector.Builder("briefcase", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 25.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M66 -14Q0 -14 0 51V259Q0 325 66 325H112V338Q112 398 172 398H305Q366 398 366 338V325H411Q477 325 477 259V51Q477 -14 411 -14ZM145 341V325H332V341Q332 367 306 367H172Q145 367 145 341ZM34 258V201H443V258Q443 290 411 290H67Q34 290 34 258ZM67 20H411Q443 20 443 53V169H323V156Q323 128 296 128H182Q154 128 154 156V169H34V53Q34 20 67 20Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val JobsFill: ImageVector by lazy {
        ImageVector.Builder("briefcase_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 28f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M142 339V320H330V339Q330 366 303 366H169Q142 366 142 339ZM472 257V202H0V257Q0 320 64 320H109V337Q109 397 170 397H303Q363 397 363 337V320H408Q472 320 472 257ZM64 -13Q0 -13 0 50V173H149V160Q149 132 177 132H294Q322 132 322 160V173H472V50Q472 -13 408 -13Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Platform: ImageVector by lazy {
        ImageVector.Builder("globe", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128,24h0A104,104,0,1,0,232,128,104.12,104.12,0,0,0,128,24Zm88,104a87.61,87.61,0,0,1-3.33,24H174.16a157.44,157.44,0,0,0,0-48h38.51A87.61,87.61,0,0,1,216,128ZM102,168H154a115.11,115.11,0,0,1-26,45A115.27,115.27,0,0,1,102,168Zm-3.9-16a140.84,140.84,0,0,1,0-48h59.88a140.84,140.84,0,0,1,0,48ZM40,128a87.61,87.61,0,0,1,3.33-24H81.84a157.44,157.44,0,0,0,0,48H43.33A87.61,87.61,0,0,1,40,128ZM154,88H102a115.11,115.11,0,0,1,26-45A115.27,115.27,0,0,1,154,88Zm52.33,0H170.71a135.28,135.28,0,0,0-22.3-45.6A88.29,88.29,0,0,1,206.37,88ZM107.59,42.4A135.28,135.28,0,0,0,85.29,88H49.63A88.29,88.29,0,0,1,107.59,42.4ZM49.63,168H85.29a135.28,135.28,0,0,0,22.3,45.6A88.29,88.29,0,0,1,49.63,168Zm98.78,45.6a135.28,135.28,0,0,0,22.3-45.6h35.66A88.29,88.29,0,0,1,148.41,213.6Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val PlatformFill: ImageVector by lazy {
        ImageVector.Builder("globe_fill", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128,24h0A104,104,0,1,0,232,128,104.12,104.12,0,0,0,128,24Zm78.36,64H170.71a135.28,135.28,0,0,0-22.3-45.6A88.29,88.29,0,0,1,206.37,88ZM216,128a87.61,87.61,0,0,1-3.33,24H174.16a157.44,157.44,0,0,0,0-48h38.51A87.61,87.61,0,0,1,216,128ZM128,43a115.27,115.27,0,0,1,26,45H102A115.11,115.11,0,0,1,128,43ZM102,168H154a115.11,115.11,0,0,1-26,45A115.27,115.27,0,0,1,102,168Zm-3.9-16a140.84,140.84,0,0,1,0-48h59.88a140.84,140.84,0,0,1,0,48Zm50.35,61.6a135.28,135.28,0,0,0,22.3-45.6h35.66A88.29,88.29,0,0,1,148.41,213.6Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    val Messages: ImageVector by lazy {
        ImageVector.Builder("chat_bubble", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 28f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M158 50Q179 58 201 53Q219 50 236 50Q321 50 380.5 99.0Q440 148 440.0 215.0Q440 282 380.5 330.5Q321 379 236.0 379.0Q151 379 91.5 330.5Q32 282 32 215Q32 143 98 94L104 90L107 87Q108 87 107 88L109 87L110 85Q134 68 136 39Q150 47 158 50ZM0 214Q0 296 69.5 354.0Q139 412 236.0 412.0Q333 412 402.5 354.0Q472 296 472.0 214.0Q472 132 402.5 74.0Q333 16 236 16Q214 16 195 19Q179 23 146.0 2.5Q113 -18 77 -27Q54 -33 71 -15Q90 4 97.0 24.0Q104 44 91 58L79 66Q0 124 0 214Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val MessagesFill: ImageVector by lazy {
        ImageVector.Builder("chat_bubble_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 28f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M0 214Q0 296 69.5 354.0Q139 412 236.0 412.0Q333 412 402.5 354.0Q472 296 472.0 214.0Q472 132 402.5 74.0Q333 16 236 16Q214 16 195 19Q179 23 146.0 2.5Q113 -18 77 -27Q54 -33 71 -15Q90 4 97.0 24.0Q104 44 91 58L79 66Q0 124 0 214Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Profile: ImageVector by lazy {
        ImageVector.Builder("person", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 77f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M252.5 221.5Q225 192 187.0 192.0Q149 192 122.0 221.5Q95 251 95.0 292.0Q95 333 122.0 361.5Q149 390 187.0 390.0Q225 390 252.5 361.5Q280 333 280.0 292.0Q280 251 252.5 221.5ZM187 224Q211 224 228.0 244.0Q245 264 245.0 292.0Q245 320 228.0 339.0Q211 358 187.0 358.0Q163 358 146.0 339.0Q129 320 129.0 292.0Q129 264 146.5 244.0Q164 224 187 224ZM53 -6Q0 -6 0 28Q0 75 53.0 120.0Q106 165 187.0 165.0Q268 165 321.0 120.0Q374 75 374 28Q374 -6 322 -6ZM42 26H332Q340 26 340 32Q340 64 297.0 98.5Q254 133 187.0 133.0Q120 133 77.0 98.5Q34 64 34 32Q34 26 42 26Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val ProfileFill: ImageVector by lazy {
        ImageVector.Builder("person_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 83.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M266 292Q266 252 240.5 225.0Q215 198 180.0 198.0Q145 198 120.0 225.5Q95 253 95.0 292.0Q95 331 120.0 358.0Q145 385 180.0 385.0Q215 385 240.5 358.0Q266 331 266 292ZM46 -1Q0 -1 0 28Q0 74 51.0 116.5Q102 159 180.0 159.0Q258 159 309.5 116.5Q361 74 361 28Q361 -1 315 -1Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Bell: ImageVector by lazy {
        ImageVector.Builder("bell", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 62f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M32 48Q17 48 8.5 55.5Q0 63 0 74Q0 78 1.0 82.5Q2 87 5.0 92.0Q8 97 10.0 100.5Q12 104 17.0 109.5Q22 115 24.0 117.5Q26 120 32.0 126.0Q38 132 40 134Q56 151 60 204Q62 334 140 363Q145 385 162.0 399.0Q179 413 202.0 413.0Q225 413 242.0 399.0Q259 385 264 363Q342 334 345 204Q349 150 364 134Q404 94 404 74Q404 63 395.5 55.5Q387 48 372 48H282Q280 16 257.5 -6.5Q235 -29 202.0 -29.0Q169 -29 147.0 -6.5Q125 16 123 48H156Q157 26 169.5 13.5Q182 1 202.0 1.0Q222 1 234.5 13.5Q247 26 248 48ZM42 80H363V83Q361 86 350.5 97.0Q340 108 335 114Q313 139 310 201Q308 317 244 334Q236 336 236 344Q235 361 226.0 371.5Q217 382 202 382Q171 382 169 344Q169 336 160 334Q96 317 94 201Q91 138 70 114Q65 108 54.5 97.0Q44 86 42 83Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val BellFill: ImageVector by lazy {
        ImageVector.Builder("bell_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 62f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M32 53Q17 53 8.5 60.5Q0 68 0 79Q0 85 2.0 91.0Q4 97 9.5 104.0Q15 111 17.5 114.5Q20 118 29.5 127.5Q39 137 40 138Q56 155 60 208Q62 339 140 368Q146 390 162.5 404.0Q179 418 202.0 418.0Q225 418 241.5 404.0Q258 390 264 368Q342 339 345 208Q349 154 364 138Q404 98 404 79Q404 68 395.5 60.5Q387 53 372 53ZM137 23H268Q266 -1 247.0 -17.5Q228 -34 202.0 -34.0Q176 -34 157.5 -17.5Q139 -1 137 23Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val BellSlash: ImageVector by lazy {
        ImageVector.Builder("bell_slash", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 52.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M321 139Q312 156 311 195Q310 318 244 334Q236 336 236 344Q235 361 226.0 371.5Q217 382 202 382Q171 382 169 344Q169 338 160 334Q151 332 135 322L110 347Q123 358 140 363Q146 386 163.0 399.5Q180 413 202.0 413.0Q224 413 241.0 399.5Q258 386 264 363Q343 334 345 196Q346 151 370 125Q403 92 403 76Q403 68 398 61ZM395 -20 18 356Q14 360 14.0 368.0Q14 376 18.0 380.0Q22 384 29.0 384.0Q36 384 41 380L418 3Q422 -2 422.0 -9.0Q422 -16 418.0 -20.0Q414 -24 407.0 -24.0Q400 -24 395 -20ZM32 48Q0 48 0 74Q0 78 1.0 82.5Q2 87 5.0 92.0Q8 97 10.0 100.5Q12 104 17.0 109.5Q22 115 24.0 117.5Q26 120 32.0 126.0Q38 132 40 134Q56 151 60 204Q60 237 67 272L97 242Q94 224 94 201Q91 138 70 114Q65 108 54.5 97.0Q44 86 42 83V80H259L291 48H277L281 44Q279 13 256.5 -8.0Q234 -29 202 -29Q169 -29 147.0 -6.5Q125 16 123 48H156Q157 26 169.5 13.5Q182 1 202.0 1.0Q222 1 234.5 13.5Q247 26 248 48Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Paperplane: ImageVector by lazy {
        ImageVector.Builder("paperplane", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 39.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M268 -32Q245 -32 235 5L190 158L36 203Q0 213 0 236Q0 257 32 269L401 410Q416 416 426 416Q449 416 449 394Q449 383 443 368L303 1Q290 -32 268 -32ZM200 190 347 338Q354 345 371.0 358.5Q388 372 391 375Q390 375 370.5 366.0Q351 357 341 353L52 243Q48 242 48 239Q48 237 52 236ZM275 19 385 309Q389 318 397.0 335.0Q405 352 408 359Q392 336 370 315L223 167L268 20Q270 15 272.0 15.0Q274 15 275 19Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val PaperplaneFill: ImageVector by lazy {
        ImageVector.Builder("paperplane_fill", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 39.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M268 -32Q245 -32 235 5L201 118Q196 137 206 149L425 385Q429 389 425 393Q422 396 417 392L182 173Q171 162 152 168L36 203Q0 213 0 236Q0 257 32 269L401 410Q416 416 426 416Q449 416 449 394Q449 383 443 368L303 1Q290 -32 268 -32Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Search: ImageVector by lazy {
        ImageVector.Builder("search", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 62f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M165 66Q97 66 48.5 114.5Q0 163 0.0 231.0Q0 299 48.5 347.5Q97 396 165.0 396.0Q233 396 281.5 347.5Q330 299 330 231Q330 176 296 131L397 30Q404 23 404 13Q404 2 397.0 -5.0Q390 -12 380 -12Q369 -12 362 -5L261 97Q217 66 165 66ZM74.0 140.0Q112 102 165.0 102.0Q218 102 256.0 140.0Q294 178 294.0 231.0Q294 284 256.0 322.0Q218 360 165.0 360.0Q112 360 74.0 322.0Q36 284 36.0 231.0Q36 178 74.0 140.0Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val Gear: ImageVector by lazy {
        ImageVector.Builder("gear", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 50.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M280 13Q283 14 288.0 16.5Q293 19 295 20Q295 58 321.5 84.0Q348 110 385 110Q386 113 388.5 118.0Q391 123 392 125Q364 152 364.5 190.0Q365 228 393 254Q392 257 390.5 261.0Q389 265 388 268Q348 266 320.5 294.0Q293 322 295 362L296 364Q294 365 290.0 366.5Q286 368 284 369L283 367Q256 337 216.5 337.0Q177 337 150 367L147 371Q145 371 141.5 369.5Q138 368 137 367V362Q139 321 111.5 293.5Q84 266 43 268H38Q38 266 36.0 263.0Q34 260 34 259L38 255Q68 228 68.0 188.5Q68 149 38 122L36 121Q37 119 38.5 115.5Q40 112 41 110H43Q83 112 111.0 84.5Q139 57 137 17Q140 16 144.0 14.5Q148 13 151 12Q177 40 215.0 40.5Q253 41 280 13ZM166 -22Q131 -14 103 2L104 25Q106 48 90.0 63.0Q74 78 52 77L27 75Q10 102 1 135L21 152Q38 167 38.0 189.0Q38 211 21 226L0 244Q8 276 24 303L52 301Q74 300 90.0 315.0Q106 330 104 353L102 381Q129 397 161 405L180 385Q195 368 216.5 368.0Q238 368 253 385L270 404Q303 395 330 378L329 353Q328 330 343.0 315.0Q358 300 381 301L403 303Q419 275 427 240L412 226Q396 211 396.0 189.0Q396 167 412 152L426 139Q417 104 399 76L381 77Q358 78 343.0 63.0Q328 48 329 25L330 6Q302 -12 266 -21L253 -7Q238 10 216.5 10.0Q195 10 180 -7ZM174.0 153.5Q190 137 213.0 137.0Q236 137 252.0 153.5Q268 170 268.0 192.0Q268 214 252.0 230.5Q236 247 213.0 247.0Q190 247 174.0 230.5Q158 214 158.0 192.0Q158 170 174.0 153.5ZM271.0 134.0Q247 110 213.0 110.0Q179 110 155.0 134.0Q131 158 131.0 192.0Q131 226 155.0 250.0Q179 274 213.0 274.0Q247 274 271.0 250.0Q295 226 295.0 192.0Q295 158 271.0 134.0Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val GearSolid: ImageVector by lazy {
        ImageVector.Builder("gear_solid", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 50.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M166 -22Q131 -14 103 2L104 25Q106 48 90.0 63.0Q74 78 52 77L27 75Q10 102 1 135L21 152Q38 167 38.0 189.0Q38 211 21 226L0 244Q8 276 24 303L52 301Q74 300 90.0 315.0Q106 330 104 353L102 381Q129 397 161 405L180 385Q195 368 216.5 368.0Q238 368 253 385L270 404Q303 395 330 378L329 353Q328 330 343.0 315.0Q358 300 381 301L403 303Q419 275 427 240L412 226Q396 211 396.0 189.0Q396 167 412 152L426 139Q417 104 399 76L381 77Q358 78 343.0 63.0Q328 48 329 25L330 6Q302 -12 266 -21L253 -7Q238 10 216.5 10.0Q195 10 180 -7ZM213 101Q251 101 278.0 128.0Q305 155 305.0 192.0Q305 229 278.0 256.0Q251 283 213 283Q176 283 149.0 256.5Q122 230 122.0 192.0Q122 154 149.0 127.5Q176 101 213 101Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    val PersonAdd: ImageVector by lazy {
        ImageVector.Builder("person_add", 24.dp, 24.dp, 528f, 528f).apply {
            group(translationX = 24.5f, translationY = 454f, scaleY = -1f) {
                addPath(addPathNodes("M199 328Q199 368 226.5 397.0Q254 426 292.0 426.0Q330 426 357.0 397.5Q384 369 384.0 328.0Q384 287 357.0 257.0Q330 227 292.0 227.0Q254 227 226.5 257.0Q199 287 199 328ZM292 260Q316 260 333.0 280.0Q350 300 350.0 328.0Q350 356 333.0 375.0Q316 394 292.0 394.0Q268 394 251.0 375.0Q234 356 234.0 328.0Q234 300 251.5 280.0Q269 260 292 260ZM292 201Q373 201 426.0 156.0Q479 111 479 64Q479 29 426 29H242Q247 46 247 62H437Q444 62 444 68Q444 100 401.5 134.5Q359 169 292 169Q250 169 216 153Q206 166 192 177Q235 201 292 201ZM109 -42Q64 -42 32.0 -10.0Q0 22 0.0 67.0Q0 112 32.0 144.0Q64 176 109.0 176.0Q154 176 186.0 144.0Q218 112 218 67Q218 23 185.5 -9.5Q153 -42 109 -42ZM123 9V54H164Q177 54 177.0 67.0Q177 80 164 80H123V124Q123 137 109.0 137.0Q95 137 95 124V80H54Q41 80 41.0 67.0Q41 54 54 54H95V9Q95 -4 109.0 -4.0Q123 -4 123 9Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
            }
        }.build()
    }
    /** 4ag: log/record icon (document with lines), Phosphor-style outline, 256 grid. */
    val LogPh: ImageVector by lazy {
        ImageVector.Builder("logph", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M56 24H200A16 16 0 0 1 216 40V216A16 16 0 0 1 200 232H56A16 16 0 0 1 40 216V40A16 16 0 0 1 56 24ZM56 40V216H200V40Z"), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
            addPath(addPathNodes("M88 88H168V104H88ZM88 120H168V136H88ZM88 152H144V168H88Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    /** Phosphor regular (user's pick, option 5). 256x256 native, no flip. */
    val RequestsPlane: ImageVector by lazy {
        ImageVector.Builder("requestsplane", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M227.32,28.68a16,16,0,0,0-15.66-4.08l-.15,0L19.57,82.84a16,16,0,0,0-2.49,29.8L102,154l41.3,84.87A15.86,15.86,0,0,0,157.74,248q.69,0,1.38-.06a15.88,15.88,0,0,0,14-11.51l58.2-191.94c0-.05,0-.1,0-.15A16,16,0,0,0,227.32,28.68ZM157.83,231.85l-.05.14,0-.07-40.06-82.3,48-48a8,8,0,0,0-11.31-11.31l-48,48L24.08,98.25l-.07,0,.14,0L216,40Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    /** Phosphor regular (user's pick, option 5). 256x256 native, no flip. */
    val BellPh: ImageVector by lazy {
        ImageVector.Builder("bellph", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M221.8,175.94C216.25,166.38,208,139.33,208,104a80,80,0,1,0-160,0c0,35.34-8.26,62.38-13.81,71.94A16,16,0,0,0,48,200H88.81a40,40,0,0,0,78.38,0H208a16,16,0,0,0,13.8-24.06ZM128,216a24,24,0,0,1-22.62-16h45.24A24,24,0,0,1,128,216ZM48,184c7.7-13.24,16-43.92,16-80a64,64,0,1,1,128,0c0,36.05,8.28,66.73,16,80Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    /** Phosphor regular (user's pick, option 5). 256x256 native, no flip. */
    val GearPh: ImageVector by lazy {
        ImageVector.Builder("gearph", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128,80a48,48,0,1,0,48,48A48.05,48.05,0,0,0,128,80Zm0,80a32,32,0,1,1,32-32A32,32,0,0,1,128,160Zm109.94-52.79a8,8,0,0,0-3.89-5.4l-29.83-17-.12-33.62a8,8,0,0,0-2.83-6.08,111.91,111.91,0,0,0-36.72-20.67,8,8,0,0,0-6.46.59L128,41.85,97.88,25a8,8,0,0,0-6.47-.6A112.1,112.1,0,0,0,54.73,45.15a8,8,0,0,0-2.83,6.07l-.15,33.65-29.83,17a8,8,0,0,0-3.89,5.4,106.47,106.47,0,0,0,0,41.56,8,8,0,0,0,3.89,5.4l29.83,17,.12,33.62a8,8,0,0,0,2.83,6.08,111.91,111.91,0,0,0,36.72,20.67,8,8,0,0,0,6.46-.59L128,214.15,158.12,231a7.91,7.91,0,0,0,3.9,1,8.09,8.09,0,0,0,2.57-.42,112.1,112.1,0,0,0,36.68-20.73,8,8,0,0,0,2.83-6.07l.15-33.65,29.83-17a8,8,0,0,0,3.89-5.4A106.47,106.47,0,0,0,237.94,107.21Zm-15,34.91-28.57,16.25a8,8,0,0,0-3,3c-.58,1-1.19,2.06-1.81,3.06a7.94,7.94,0,0,0-1.22,4.21l-.15,32.25a95.89,95.89,0,0,1-25.37,14.3L134,199.13a8,8,0,0,0-3.91-1h-.19c-1.21,0-2.43,0-3.64,0a8.08,8.08,0,0,0-4.1,1l-28.84,16.1A96,96,0,0,1,67.88,201l-.11-32.2a8,8,0,0,0-1.22-4.22c-.62-1-1.23-2-1.8-3.06a8.09,8.09,0,0,0-3-3.06l-28.6-16.29a90.49,90.49,0,0,1,0-28.26L61.67,97.63a8,8,0,0,0,3-3c.58-1,1.19-2.06,1.81-3.06a7.94,7.94,0,0,0,1.22-4.21l.15-32.25a95.89,95.89,0,0,1,25.37-14.3L122,56.87a8,8,0,0,0,4.1,1c1.21,0,2.43,0,3.64,0a8.08,8.08,0,0,0,4.1-1l28.84-16.1A96,96,0,0,1,188.12,55l.11,32.2a8,8,0,0,0,1.22,4.22c.62,1,1.23,2,1.8,3.06a8.09,8.09,0,0,0,3,3.06l28.6,16.29A90.49,90.49,0,0,1,222.9,142.12Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    /** Phosphor regular map-pin (jobs location, design mock). 256x256 native, no flip. */
    val MapPin: ImageVector by lazy {
        ImageVector.Builder("mappin", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M128,64a40,40,0,1,0,40,40A40,40,0,0,0,128,64Zm0,64a24,24,0,1,1,24-24A24,24,0,0,1,128,128Zm0-112a88.1,88.1,0,0,0-88,88c0,31.4,14.51,64.68,42,96.25a254.19,254.19,0,0,0,41.45,38.3,8,8,0,0,0,9.18,0A254.19,254.19,0,0,0,174,200.25c27.45-31.57,42-64.85,42-96.25A88.1,88.1,0,0,0,128,16Zm0,206c-16.53-13-72-60.75-72-118a72,72,0,0,1,144,0C200,161.23,144.53,209,128,222Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
    /** Phosphor regular (user's pick, option 5). 256x256 native, no flip. */
    val SearchPh: ImageVector by lazy {
        ImageVector.Builder("searchph", 24.dp, 24.dp, 256f, 256f).apply {
            addPath(addPathNodes("M229.66,218.34l-50.07-50.06a88.11,88.11,0,1,0-11.31,11.31l50.06,50.07a8,8,0,0,0,11.32-11.32ZM40,112a72,72,0,1,1,72,72A72.08,72.08,0,0,1,40,112Z"), pathFillType = PathFillType.NonZero, fill = SolidColor(Color.Black))
        }.build()
    }
}
