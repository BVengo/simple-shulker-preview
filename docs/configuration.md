# Configuration

Open settings through Mod Menu on Fabric, the mods list on NeoForge, or ModCore's
settings registry. YACL is no longer required. Settings apply immediately to the
preview and gameplay. Done or Escape saves them. A save error keeps the editor
available for retry.

General, Visuals and Advanced retain the existing settings, descriptions, defaults
and slider limits. Icon scale also accepts zero, preserving the older hidden-icon
setting. Each setting has a reset button. Reset all restores defaults
across all categories. Undo changes restores the values present when the screen
opened. Search filters the selected category, including collapsed groups. Bundle
and stacked position controls become available when their overrides are enabled.
Hover or focus a bundle setting to switch the live preview to a bundle. Preview
items require an active world. The title screen shows a placeholder.

## Migration from YACL and Cloth AutoConfig

The first startup automatically migrates `config/simpleshulkerpreview.json`.
Players do not need to run a script or keep YACL installed. New installations
create an editable file containing the defaults. The filename, setting
names, enum values and defaults remain unchanged for YACL files. Nested camelCase
and historical snake_case keys are accepted. Cloth AutoConfig files also migrate
`displayItem`, `useCustomName` and `positionOptions*` to their current names.
Older separate bundle and stacked positions remain enabled. Position values,
including zero scale, are preserved. Retired unknown fields remain in the JSON
without becoming active settings. Missing settings receive their existing defaults.
Unknown fields are retained when migrating and saving.

Before replacing a legacy file, migration creates an exact copy named
`simpleshulkerpreview.json.yacl.bak` alongside it. The migrated file has
`schemaVersion: 1`. Subsequent starts leave an already migrated file unchanged.
The original backup is never overwritten.

Malformed JSON, invalid types, null settings, unknown enum values, values outside
the existing slider limits, conflicting naming aliases and unsupported schema
versions stop loading with an error. The original file remains untouched. An
existing backup also blocks any further migration that would change the file.
Resolve the reported error before restarting. To roll back to YACL, preserve the
current file elsewhere and copy the backup to the original filename.

## Manual migration

The migration script uses the same Java implementation as startup. It requires
Java 25, the source checkout, and matching local ModKit and ModCore builds:

```sh
sh scripts/migrate-config.sh /path/to/config/simpleshulkerpreview.json \
    -Pmodkit.includeBuild=/path/to/bvengo-modkit \
    -Pmodcore.artifacts=/path/to/bvengo-modcore/build/libs
```

On Windows, invoke the Gradle task directly:

```text
gradlew.bat :26.4-fabric:migrateConfig -Pmodkit.targets=26.4-fabric -PconfigFile=C:/path/to/config/simpleshulkerpreview.json -Pmodkit.includeBuild=C:/path/to/bvengo-modkit -Pmodcore.artifacts=C:/path/to/bvengo-modcore/build/libs
```

The command validates an existing file before writing. It fails if the supplied
file is absent. An already migrated file is validated without replacing its backup.

## Historical builds

The same configuration schema and editor bindings are shared across the declared
Minecraft targets from 1.18 onwards. Native rendering, input and container storage
use version adapters. Fabric builds before 26.1 require their matching remapped
ModCore binary. Historical Fabric and NeoForge archives use different runtime
namespaces and must not be interchanged.

Target declarations describe intended coverage. Publication requires a passing
build, migration checks and applicable packaged-client validation for that target.

## Validation

`buildAll` runs configuration parity and migration tests on every declared target.
Historical Fabric builds also check native container storage in a vanilla registry
bootstrap. Current component binding and NeoForge require a running loader and
world. `ContainerDataChecks` in the test sources supplies the same insertion,
extraction, order and fullness checks for those client probes. Keep these test
classes out of installable mod archives.
