# Asset Architecture

## Overview

This document describes the asset structure extracted from the original Uplink v1.0.7 APK and how they're organized in the Rebuilt project.

## Asset Catalog

### File Structure

```
app/src/main/assets/uplink_data/
├── world.dat              # Game world/level data
├── graphics.dat           # Sprite and texture assets
├── music.dat              # Audio metadata
├── dungeon.ttf            # Retro monospace font
├── music/                 # 6 original tracks (OGG/M4A format)
│   ├── track_01.ogg
│   ├── track_02.ogg
│   ├── track_03.ogg
│   ├── track_04.ogg
│   ├── track_05.ogg
│   └── track_06.ogg
└── sfx/                   # 19 sound effects (WAV format)
    ├── alert.wav
    ├── beep.wav
    ├── click.wav
    ├── error.wav
    ├── hack.wav
    ├── warning.wav
    └── ... (13 more)
```

### Extraction Process

See **README.md > Build** section for the full asset extraction workflow.

### Asset Loading

Assets are loaded at runtime via Android's `AssetManager`:

```kotlin
val assetManager = context.assets
val worldData = assetManager.open("uplink_data/world.dat")
```

### Music Playback

Music files are handled by Media3/ExoPlayer:

```kotlin
val mediaItem = MediaItem.fromUri(Uri.parse("file:///android_asset/uplink_data/music/track_01.ogg"))
player.setMediaItem(mediaItem)
player.play()
```

### Sound Effects

SFX are loaded into Android's `SoundPool` or Media3 for low-latency playback.

## Legal Considerations

- All assets are extracted from the original Uplink v1.0.7 APK
- Assets belong to Introversion Software (© 2001)
- This project is for educational and preservation purposes
- Respect original copyright and licensing terms

## Future Extensions

- Procedural asset generation for extended gameplay
- Asset modding support
- Custom music/SFX libraries
