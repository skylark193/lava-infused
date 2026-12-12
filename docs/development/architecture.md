# Architecture

## Project Structure

```
lava-infused/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/skylark193/lavainfused/
│   │   │       └── LavaInfused.java          # Main mod class
│   │   ├── resources/
│   │   │   └── assets/lavainfused/
│   │   │       └── lang/en_us.json           # English translations
│   │   └── templates/
│   │       └── META-INF/neoforge.mods.toml   # Mod metadata template
│   └── generated/
│       └── resources/                        # Data generator output (currently empty)
├── build.gradle                              # Gradle build script
├── gradle.properties                         # Version & mod properties
├── settings.gradle                           # Gradle settings
└── mkdocs.yml                                # Documentation config
```

## Key Components

### Main Mod Class (`LavaInfused.java`)

```java
@Mod(LavaInfused.MODID)
public class LavaInfused {
    public static final String MODID = "lavainfused";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAVA_INFUSED_TAB =
        CREATIVE_MODE_TABS.register("lava_infused_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lavainfused.lava_infused"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> Items.LAVA_BUCKET.getDefaultInstance())
            .displayItems((parameters, output) -> {
                // Mod content will be added here as features are implemented.
            })
            .build());

    public LavaInfused(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
```

- **Entry point**: Constructor called by NeoForge mod loading system
- **Registration**: Uses `DeferredRegister` for creative mode tabs
- **Event bus**: Registers tabs on the mod event bus

### Mod Metadata (`neoforge.mods.toml`)

Template expanded by Gradle during `processResources`:

```toml
modId="${mod_id}"           # → lavainfused
version="${mod_version}"    # → 1.0.0
displayName="${mod_name}"   # → Lava Infused
displayURL="https://Skylark193.github.io/lava-infused/"
authors="Skylark193"
```

Dependencies declared:
- `neoforge` — required, version range `[26.1.2.130,)`
- `minecraft` — required, version range `[26.1.2]`

### Language File (`en_us.json`)

```json
{
  "itemGroup.lavainfused.lava_infused": "Lava Infused"
}
```

Single translation key for the creative tab title.

## Build System

### Gradle Plugins

| Plugin | Version | Purpose |
|--------|---------|---------|
| `net.neoforged.moddev` | 2.0.149 | NeoForge development plugin |
| `java-library` | Built-in | Java library conventions |
| `maven-publish` | Built-in | Maven publishing |
| `idea` | Built-in | IntelliJ IDEA project generation |

### Key Gradle Configuration

- **Java Toolchain**: Java 25 (Minecraft 26.1.2 requirement)
- **Source Sets**: Includes `src/generated/resources` for data generator output
- **Run Configurations**: `client`, `server`, `gameTestServer`, `data`
- **ModDevGradle**: Handles NeoForge setup, mappings, run configs

### Data Generation

Configured `data` run config:

```groovy
data {
    clientData()
    programArguments.addAll '--mod', project.mod_id,
        '--all', '--output', file('src/generated/resources/').getAbsolutePath(),
        '--existing', file('src/main/resources/').getAbsolutePath()
}
```

**Currently produces zero files** — no `BlockStateProvider`, `ItemModelProvider`, `RecipeProvider`, or `LanguageProvider` implementations exist.

## Runtime Architecture

### Mod Loading Flow

1. NeoForge scans `mods/` folder for JARs with `neoforge.mods.toml`
2. Reads `modId="lavainfused"` and loads `com.skylark193.lavainfused.LavaInfused`
3. Instantiates `LavaInfused` with mod event bus
4. Constructor registers `CREATIVE_MODE_TABS` deferred register
5. Deferred register queues `lava_infused_tab` for registration
6. During registry events, tab is registered to `Registries.CREATIVE_MODE_TAB`

### Creative Tab Registration

- **Registry**: `Registries.CREATIVE_MODE_TAB`
- **Key**: `lavainfused:lava_infused_tab`
- **Icon Supplier**: `() -> Items.LAVA_BUCKET.getDefaultInstance()`
- **Display Items**: Empty lambda (no items added)
- **Tab Ordering**: `.withTabsBefore(CreativeModeTabs.COMBAT)`

## Extending the Architecture

### Adding Blocks/Items

1. Create `DeferredRegister.Blocks` and `DeferredRegister.Items`
2. Register in `LavaInfused` constructor
3. Add to `LAVA_INFUSED_TAB` via `displayItems` callback
4. Implement data generation providers

### Adding Recipes

1. Implement `RecipeProvider` in data generation
2. Output JSON to `src/generated/resources/data/lavainfused/recipe/`
3. Register recipe serializers if custom types needed