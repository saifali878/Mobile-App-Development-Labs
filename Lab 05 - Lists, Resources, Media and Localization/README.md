# Lab 05 — Lists, Resources, Media and Localization

**App:** Kissan Media & Urdu Guide (`pk.edu.mnsuam.kissan.lab05`)  
**Course:** IT-603 Mobile Application Development (Week 5)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Objectives
1. Render a crop advisory catalog using `LazyColumn` with stable item keys and placeholder visuals.
2. Provide complete English (`values/strings.xml`) and Urdu (`values-ur/strings.xml`) localization with automatic RTL mirroring (`start`/`end`).
3. Support Light and Dark Material 3 themes.
4. Integrate an offline audio advisory player using **Media3 ExoPlayer** (or generated local WAV/MP3 advisory asset) with proper `DisposableEffect { onDispose { player.release() } }` cleanup.
