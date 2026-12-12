# Troubleshooting

## Mod Not Loading

### Mod doesn't appear in the Mods list

1. **Verify NeoForge version** — Must be 26.1.2.130 or later
   - Check the Mods screen → NeoForge entry shows version
2. **Check JAR location** — Must be in the correct `mods` folder for your NeoForge profile
3. **Check logs** — Open `logs/latest.log` and search for `lavainfused` or `LavaInfused`
   - Dependency errors indicate missing/incorrect NeoForge version
   - Class loading errors indicate JAR corruption or Java version mismatch

### Crash on startup

**Error**: `NoClassDefFoundError` referencing `net.neoforged`
- **Cause**: NeoForge version mismatch or missing
- **Fix**: Reinstall NeoForge 26.1.2.130+

**Error**: Mod loading failed for `lavainfused`
- **Cause**: Corrupt JAR or Java version mismatch
- **Fix**: Re-download the mod JAR; ensure Java 25 is used

## Creative Tab Issues

### Tab not visible in creative inventory

- The tab only appears in **Creative mode** (not Survival)
- It is positioned **before the Combat tab**
- Icon is a vanilla **Lava Bucket**
- If using a creative inventory mod (e.g., CreativeCore), check its tab filtering settings

### Tab appears but is empty

!!! info "Expected Behavior"
    The tab is **intentionally empty** in the current version. No items or blocks have been added yet. This is not a bug.

## Reporting Issues

Before reporting:

1. Check [GitHub Issues](https://github.com/Skylark193/lava-infused/issues) for existing reports
2. Include:
   - Minecraft version (26.1.2)
   - NeoForge version (from Mods screen)
   - Lava Infused version (from Mods screen)
   - Full `latest.log` (pastebin/GitHub Gist)
   - Steps to reproduce

## Known Limitations

- **No gameplay content** — Only a creative tab exists
- **No config** — Cannot disable or modify anything
- **No datagen** — No models, recipes, or tags generated
- **Single language** — Only `en_us.json` provided