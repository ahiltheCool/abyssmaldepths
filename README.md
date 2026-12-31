# Abyssmal Depths

A Fabric mod that expands Minecraft with an ocean-themed dimension, marine creatures, custom equipment, and Poseidon-inspired content. The project includes custom dimension and biome data, aquatic entity behavior and rendering, a portal for accessing the dimension, and the Poseidon Colosseum structure.

## Features

- The `abyss_ocean` dimension, with abyssal and lush-cavern biomes and custom noise settings.
- Custom aquatic entities: sharks, swordfish, and anglerfish, plus the Poseidon entity.
- A prismarine-frame portal, custom blocks, food, weapons, and sharkbone armor.
- Custom entity and armor models, animations, textures, and client renderers.
- Data-driven biome and structure definitions, including the Poseidon Colosseum.

## Architecture

The mod is organized in the `io.github.ahiltheCool.abyssmaldepths` Java package:

- `Main` is the Fabric common entry point. It initializes registries and gameplay hooks; registration helpers such as `ModItems`, `ModBlocks`, and `ModEntityTypes` group related content.
- Gameplay classes implement custom entities, items, blocks, portal behavior, and the Colosseum feature/structure.
- Client entry points and renderer/model classes provide entity and equipment visuals separately from common registration.
- `src/main/resources/assets/abyssmaldepths` contains client assets such as models, textures, animations, blockstates, and translations.
- `src/main/resources/data/abyssmaldepths` contains data-driven content such as dimension, biome, and world-generation definitions. `fabric.mod.json` declares the mod metadata, dependencies, and entry points; `abyssmaldepths.mixins.json` lists the mixin configuration.

## Tech stack

- Minecraft `26.1.2`
- Java `25`
- Fabric Loader `0.19.3` and Fabric API `0.155.3+26.1.2`
- Fabric Loom `1.17-SNAPSHOT` with the Gradle wrapper
- GeckoLib for animated models, plus the `armor_model_api` mod dependency

Versions are configured in `gradle.properties`; dependencies and compilation settings are in `build.gradle`.

## Development

### Requirements

Install a JDK 25 and use the included Gradle wrapper. Clone the repository and enter its directory:

```text
git clone https://github.com/ahiltheCool/abyssmaldepths.git
cd abyssmaldepths
```

Run the development client:

```text
# Windows PowerShell
.\gradlew.bat runClient

# macOS/Linux
./gradlew runClient
```

Build the mod with the wrapper:

```text
# Windows PowerShell
.\gradlew.bat build

# macOS/Linux
./gradlew build
```

The built artifacts are produced under `build/libs`. The repository currently has no `src/test` test suite, so validate gameplay or resource changes in the development client as well as running the build.

## Contributing

1. Fork the repository and create a focused branch for your change.
2. Keep changes consistent with the existing Java and resource conventions. When adding content, check that its registry identifiers, data definitions, and assets agree.
3. Run `build` and, when relevant, `runClient` to verify the change. In a pull request, state what changed and which checks you ran; include screenshots or logs for visual or runtime fixes when useful.
4. Open a pull request with a concise description, the motivation, and any known limitations.

## License

This project is distributed under the MIT License; see [`LICENSE`](LICENSE).