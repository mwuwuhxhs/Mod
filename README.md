# Visual Cosmetics

Client-side Fabric mod project for **Minecraft 26.1.2**.

## Current prototype

- Press **O** in-game to open the wardrobe.
- Cycle through cape, wings, and headwear style selections.
- Selections are currently UI/state prototypes; player-model rendering and saving selections are not implemented yet.

## Build

Requires JDK 25. From the project root:

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

GitHub Actions also builds the project on pushes to `main` and uploads the JAR as a workflow artifact.

## Compatibility

- Minecraft 26.1.2
- Fabric Loader 0.19.5+
- Fabric API 0.155.3+26.1.2
- Java 25+
