# Simple Shulker Preview
![GitHub license](https://img.shields.io/github/license/BVengo/simple-shulker-preview.svg)
![GitHub release](https://img.shields.io/github/release/BVengo/simple-shulker-preview.svg)
![GitHub issues](https://img.shields.io/github/issues/BVengo/simple-shulker-preview.svg)

Simple Shulker Preview is a small Fabric mod that displays an icon indicating the contents of a shulker. This icon appears on top of the shulker icon in inventory slots. It also works seamlessly with custom/modded shulkers and can display content preview icons on bundles, too.


![Example image](src/main/resources/assets/simpleshulkerpreview/example.png)

For other download pages, please see [CurseForge](https://www.curseforge.com/minecraft/mc-mods/simple-shulker-preview) or [Modrinth](https://modrinth.com/mod/simple-shulker-preview).

## Dependencies
This mod requires [YetAnotherConfigLib (YACL) v3](https://modrinth.com/mod/yacl) to manage configurations, and [ModMenu](https://www.curseforge.com/minecraft/mc-mods/modmenu) to access the config screen in-game.

## Configs
I won't go through all the configs, since they've increased over time. A brief overview is as follows:

![Config screen](src/main/resources/assets/simpleshulkerpreview/shulker-preview-general-screen.png)

| **Option**                                | **Description**                                                                           |
|-------------------------------------------|-------------------------------------------------------------------------------------------|
| `Preview Selection Logic`                 | Decides which item in the container should be displayed based on position or quantity.    |
| `Icon Based on Container Name`            | Provides options to display an icon based on custom-named containers.                      |
| `Preview Icon Position & Size`            | Adjust the x and y offsets of the icon, as well as scale (general, stacked, or bundle).   |
| `Show Capacity Bar`                       | Toggle the capacity bar, indicating how full the container is.                           |
| `Capacity Bar Options`                    | Set the position, size, orientation, and shadow of the capacity bar.                      |
| `Thresholds to Show Preview Icon`         | Set minimum limits for the number of items/slots required to display an icon.             |
| `Preview Icons on Bundles / Modded`       | Toggle compatibility modes for Bundles, other container items, etc.                       |
| `Enable Mod`                              | Globally enables or disables all preview icons and capacity bars.                         |

When using custom named shulkers, you need to name it using the same conventions required for spawning in items. For example, naming a shulker `minecraft:grass_block` (or simply `grass_block`) will display a grass block. If an invalid name has been given, it will continue to follow the 'Preview Selection Logic' configuration (unless 'Icon Based on Container Name' has been set to 'Hide Icons Unless Named', of course).

## Contributing
Contributions and suggestions are always welcome! Please limit all issues to only one feature at a time - feel free to open multiple at once if you have many ideas. Similarly, please limit pull requests to a single feature at a time and try to follow the existing code style.


To further discuss or get notifications of new updates, check out my [Discord](https://discord.gg/gyTa5v7kKk). If you like what I do, consider supporting me on Ko-Fi! [![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/C0C7DZ3FB)

## Building

Use Java 25 and the Gradle wrapper. Build the 26.1, 26.2, 26.3 and 26.4 Fabric
baselines with an explicit ModKit 0.1.0 source checkout:

```sh
./gradlew -Pmodkit.includeBuild=/path/to/bvengo-modkit -Pmodcore.artifacts=/path/to/bvengo-modcore/build/libs buildAll
```

Alternatively, use `-Pmodkit.repository=file:///path/to/maven-repository` with a
repository containing ModKit 0.1.0. Collected JARs are in `build/libs`.

Java packages and the Maven group use `dev.bvengo`. The Maven artifact ID remains
`simpleshulkerpreview`. Integrations must use the updated package names and group.

## Shared rendering and UI

This mod requires BVengo ModCore 0.1.x, installed separately. Use the combined
ModCore JAR for your Minecraft version. The 26.1 JAR also covers 26.1.1 and
26.1.2. Separate JARs cover 26.2, 26.3 and 26.4.
Build ModCore first, then build this mod with:

```sh
./gradlew -Pmodkit.includeBuild=../bvengo-modkit -Pmodcore.artifacts=../bvengo-modcore/build/libs buildAll
```

Use the ModKit and ModCore source revisions pinned in `.github/workflows/build.yml`
for a matching source build.
