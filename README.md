# Material Core

Material Core is a material registration library for Minecraft 1.21.1 and NeoForge 21.1.266. A material definition can generate items, storage blocks, molten fluids, buckets and Mekanism slurries. The mod ID is `material_core`.

## Using the library

For a NeoForge ModDevGradle project, use Java 21 and the following dependency declaration once this version has been published. The library's development mods are optional for consumers. Declare KubeJS or Mekanism separately when compiling against their integration APIs.

```groovy
repositories {
    maven { url = "https://maven.lirxowo.com/releases" }
}

dependencies {
    implementation("top.matcha:material-core:1.21.1-1.0.0") {
        transitive = false
    }
}
```

## Registering materials

Java mods register a listener for `RegisterMaterialEvent` on their mod event bus. Material Core dispatches the event during `NewRegistryEvent`, collects definitions from all mods and KubeJS startup scripts, and queues the products for their respective NeoForge registry events. The first definition of a material ID takes precedence.

With KubeJS installed, add a file to `kubejs/startup_scripts/` and restart the game.

```js
MaterialEvents.register(event => {
    event.setNamespace("example")
    event.setCreativeTab("minecraft:ingredients")
    event.register("chromium")
        .color(0xEBE3E4, 0xB2ACAD)
        .isMetal()
        .ingot()
        .dust()
        .block()
        .molten()
})
```

This definition registers items including `example:chromium_ingot`, a storage block named `example:chromium_block`, and the molten source, flowing fluid and bucket. Call `.slurry()` or `.dirtySlurry()` to request the corresponding Mekanism chemicals. When Mekanism is absent, Material Core skips those products and registers the remaining forms.

## Resources and extensions

Material Core creates built-in client and server packs at runtime. They supply item and block models, blockstates, block loot tables, tags and English names. The default models read grayscale layers from the material's texture namespace (by default `material_core`). Item layers are under `textures/item/material/color/`. Storage blocks use `textures/block/material/color/`. Fluid types supply still and flowing textures, which a material can override with `fluidTextures`.

- `MaterialDefinition` holds the material ID, enabled forms, colors, sound, mining level, creative tab and resource overrides.
- `IMaterialType` defines a product's naming, construction, textures and tags. Use the builders on `MaterialTypes` or implement the interface and override `register` for custom behavior.
- `IMaterialKind` describes which registry a product's tags refer to and where those tags are generated. The built-in kinds are item, block, fluid and slurry.
- `IMiningLevel` identifies the tool requirement tag. `MiningLevels` supplies the vanilla and NeoForge tool levels.

## Compatibility with the 1.20.1 version

Material and product IDs keep their existing naming patterns. Built-in common tags use the `c` namespace. Custom tag directory paths should use the 1.21.1 singular names, such as `tags/item` and `tags/block`. Mekanism 10.7 stores clean and dirty slurries in `mekanism:chemical`. The Java slurry getters now return `Chemical`. KubeJS retains `MaterialEvents.register` and the `create` and `register` methods on its event object.

Existing worlds have not been migration-tested. In particular, conversion of stored 1.20.1 Mekanism slurries is unverified.
