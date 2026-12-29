# TapCard v3 — Android

**تَپ‌کارت** — a native Android shortcut app inspired by Apple Shortcuts.

Kotlin · Jetpack Compose · Material 3 · minSdk 26 (Android 8+) · targetSdk 35

## Features

- **Library** — uniform 2-column grid of calm neutral tiles (icon squircle carries the colour). Tap a tile to run it with a compact top HUD banner; `⋯` menu: Edit / Duplicate / Delete.
- **Sentence editor** — every action is a neutral sentence card with inline tinted parameter pills (`FlowRow`). Tap a pill for a clean bottom-sheet picker; `+ Add action` opens a categorized, searchable action browser. Icon & colour (Sky `#38BDF8`, Steel `#4A7BB7`, Violet `#8B5CF6`) picker.
- **Real Android actions** — Do Not Disturb (with permission prompt), brightness, flashlight, volume, ringer mode, timer, alarm, open URL, Telegram/WhatsApp/SMS share, clipboard copy, notification, text-to-speech, wait, webhook.
- **Gallery** — curated ready-to-add TapCards grouped by category.
- **Friends** — local account profile with generated friend code (`TC-XXXX`), copy button, sample friends (Sara `TC-4829`, Amir `TC-7K2M`), add/remove friends, shared tasks and shared shortcuts persisted locally (SharedPreferences + JSON), ready for Phase 2 server sync.
- **Bilingual** — Persian (RTL) and English (LTR) switch instantly from Settings (or the header pill) through `CompositionLocalProvider(LocalLayoutDirection …)`.
- **Themes** — Dark / Light / System. Dark canvas `#0B0B0F`, card `#15151A`, elevated `#1C1C22`, 1px hairline borders; Light canvas `#F5F7FA`, card `#FFFFFF`, elevated `#EEF2F6`.
- **Typography** — Vazirmatn (Regular / Medium / SemiBold / Bold).

## Build

The GitHub Actions workflow (`.github/workflows/build.yml`) builds the debug APK on every push to `main`:

```bash
./gradlew assembleDebug --no-daemon
# → app/build/outputs/apk/debug/app-debug.apk
```

The workflow uploads it as the `tapcard-apk` artifact.

## Structure

```
app/src/main/java/com/tapcard/app/
  MainActivity.kt            single Activity, edge-to-edge, hosts Compose
  data/Models.kt             Shortcut / ShortcutAction / Social models
  data/ActionCatalog.kt      bilingual action catalogue, sentences, seeds, gallery
  data/Store.kt              SharedPreferences + kotlinx.serialization persistence
  engine/ActionExecutor.kt   real Android system actions + permission helpers
  ui/Controller.kt           state holder (library, editor draft, run engine, social)
  ui/TapCardApp.kt           root, header, tab bar, run HUD, toast
  ui/LibraryScreen.kt        library grid + tile menu
  ui/EditorScreen.kt         sentence editor, action browser, parameter sheets, icon picker
  ui/GalleryScreen.kt        gallery rows + detail sheet
  ui/FriendsScreen.kt        account, friends, shared tasks/shortcuts
  ui/SettingsScreen.kt       language, theme, system permissions, about
  ui/Theme.kt / Components.kt design tokens, typography, shared UI kit
```
