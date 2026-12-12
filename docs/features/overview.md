# Features Overview

## Current Features

### Creative Mode Tab

The mod registers a single creative mode tab:

- **Registry Name**: `lavainfused:lava_infused_tab`
- **Translation Key**: `itemGroup.lavainfused.lava_infused`
- **Display Name**: "Lava Infused"
- **Icon**: Vanilla Lava Bucket (`minecraft:lava_bucket`)
- **Position**: Before the Combat tab

The tab is currently empty — no items or blocks are added to it yet.

```java
// From LavaInfused.java
public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAVA_INFUSED_TAB =
    CREATIVE_MODE_TABS.register("lava_infused_tab", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.lavainfused.lava_infused"))
        .withTabsBefore(CreativeModeTabs.COMBAT)
        .icon(() -> Items.LAVA_BUCKET.getDefaultInstance())
        .displayItems((parameters, output) -> {
            // Mod content will be added here as features are implemented.
        })
        .build());
```

## Compatibility

- **Minecraft**: 26.1.2 only
- **NeoForge**: 26.1.2.130+
- **Java**: 25
- **Other mods**: No hard dependencies

## Technical Details

- **Mod ID**: `lavainfused`
- **Namespace**: `lavainfused`
- **Creative Tab Registry**: `lavainfused:lava_infused_tab`
- **Language File**: `assets/lavainfused/lang/en_us.json`

## Data Generation

The project has `runData` configured but currently generates **zero files** — no block models, item models, language files beyond the manual one, or recipe JSONs exist yet.