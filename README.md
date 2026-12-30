# Simple Shulker Preview
![GitHub license](https://img.shields.io/github/license/BVengo/simple-shulker-preview.svg)
![GitHub release](https://img.shields.io/github/release/BVengo/simple-shulker-preview.svg)
![GitHub issues](https://img.shields.io/github/issues/BVengo/simple-shulker-preview.svg)

Simple Shulker Preview is a small Fabric and NeoForge mod that displays an icon indicating the contents of a shulker. This icon appears on top of the shulker icon in inventory slots. It also works with custom/modded shulkers and can display content preview icons on bundles, too.


![Example image](src/main/resources/assets/simpleshulkerpreview/example.png)

For other download pages, please see [CurseForge](https://www.curseforge.com/minecraft/mc-mods/simple-shulker-preview) or [Modrinth](https://modrinth.com/mod/simple-shulker-preview).

## Dependencies
This mod requires [BVengo ModCore](https://github.com/BVengo/bvengo-modcore). Open the configuration through [ModMenu](https://www.curseforge.com/minecraft/mc-mods/modmenu) on Fabric or the mods list on NeoForge.

## Configs

Existing YACL settings migrate automatically, with a backup of the original file.
See [configuration and migration](docs/configuration.md).
I won't go through all the configs, since they've increased over time. A brief overview is as follows:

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

## Running

ModCore supplies configuration, rendering and UI components. ModKit supplies the
build tooling. Build ModCore first using the same ModKit checkout.

The 26.4 binary also supports 26.4.1 on Fabric. NeoForge 26.4.1 requires
an upstream loader release.

Use Java 25 and the Gradle wrapper with the ModKit and ModCore source revisions
pinned in `.github/workflows/build.yml`. The matrix covers Fabric baselines from
1.18 through 1.21.11 and both loaders for 26.1, 26.2, 26.3 and 26.4:

```sh
./gradlew -Pmodkit.includeBuild=/path/to/bvengo-modkit \
    -Pmodcore.artifacts=/path/to/bvengo-modcore/build/libs buildAll
```

Alternatively, use `-Pmodkit.repository=file:///path/to/maven-repository` with a
repository containing the same ModKit revision. Installable JARs are in `build/libs`. Historical targets remain Fabric-only.
The 26.x baselines each produce a combined Fabric/NeoForge JAR.

Install a separate [BVengo ModCore](https://modrinth.com/mod/bvengo-modcore) 0.2.x
JAR matching the Minecraft version. Public releases currently provide ModCore
0.1.0 through 26.3. The required 0.2.0 builds, including 26.4 and historical
targets, still require publication.
