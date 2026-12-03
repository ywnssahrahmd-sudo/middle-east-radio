# Shaghl — native Kotlin rebuild (منصة شغل)

Phase 1: foundation + design system. Test package `iq.shaghl.shaghl.dev`
installs side by side with the Flutter app. Backend (Supabase) untouched.

## Build
- JDK 17, Android SDK 34, Gradle 8.9 (local, not committed)
- `gradle :app:assembleDebug`

## Structure
- `core:ui` — design system: exact v62 palette, Rubik/Plex typography
  (shipped plain Material 3 sizes, TEXT_SCALE switch for x1.15), one-shot
  0.6s shimmer, static-pill bottom bar (5 tabs, badges), 12ms/26 haptic,
  flat components (cards r16, buttons r14, inputs r12).
- `app` — Phase 1 demo: splash with real logo, v62 home replica, shimmer
  cover on tab open, language switch (ar/ckb/en, instant, RTL), dark mode.

## Decisions carried from v62
- Plain M3 font sizes (user confirmed; +15% never took effect in Flutter).
- No sliding pill; static secondaryContainer pill radius 12 over icon+label.
- Shimmer: single 0.6s L-to-R sweep on list pages; spinner elsewhere.
