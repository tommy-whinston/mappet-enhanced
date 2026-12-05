# Mappet: Reforged Enchanced (Fabric 1.20.1)

[GitHub repository](https://github.com/tommy-whinston/mappet-reforged-enchanced)

Fabric port of McHorse's **Mappet** adventure map toolset for Minecraft 1.20.1,
with the Reforged Enchanced additions (client scripts, client-local UI, docs split
and stability fixes).

> **AI-assisted project.** The code, documentation and build tooling in this
> repository are developed with AI assistance. Original Mappet, Blockbuster,
> McLib, Metamorph and Aperture assets remain the property of their authors.
>
> **Проект разрабатывается с помощью ИИ.** Код, документация и сборка создаются
> с использованием ИИ. Оригинальные Mappet, Blockbuster, McLib, Metamorph и
> Aperture принадлежат их авторам.

## Requirements

- JDK 21 (Gradle runs on it; the mod targets Java 17 bytecode)
- Minecraft 1.20.1 with Fabric Loader 0.16.14+
- Blockbuster 2.7.2 for 1.20.1 at runtime

## Build

```bat
gradlew.bat build
```

The output jar is written to `build/libs/mappet-<version>.jar`.

After a successful `build`, the `deployMod` task copies the remapped jar into the
folders configured by `mods_dir` and `mods_dir_extra`. These are local machine
paths, so they live in `local.properties` (gitignored):

```properties
mods_dir=C:/path/to/.minecraft/mods
mods_dir_extra=C:/path/to/another/instance/mods
```

Copy `local.properties.example` to `local.properties` and edit the paths. Use
forward slashes. Missing folders are skipped instead of failing the build.

## Client scripts

Client scripts are stored on the server in the world's `mappet/client_scripts`
folder and sent to every client on join. Their local states are stored only on
the client in `config/mappet/client_states.json`.

## Run the client

```bat
gradlew.bat runClient
```

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java` | Mod sources |
| `src/main/resources` | Assets, mixins, `fabric.mod.json` |
| `src/docgen/java` | Script documentation generator |
| `libs/` | Local Blockbuster 2.7.2 jar (bundles the McLib/Metamorph/Aperture compat layers) |

## License

MIT — see `LICENSE.md`.
