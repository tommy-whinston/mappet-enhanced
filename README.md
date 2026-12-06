# Mappet Enhanced (Fabric 1.20.1)

[Репозиторий на GitHub](https://github.com/tommy-whinston/mappet-enhanced)

Fabric-порт набора инструментов для приключенческих карт **Mappet** от McHorse
для Minecraft 1.20.1 с добавлениями Enhanced: клиентские скрипты, локальный
клиентский UI, клиентские states, раздельная документация и исправления
стабильности.

> **Проект разрабатывается с помощью ИИ.** Код, документация и сборка создаются
> с использованием ИИ. Оригинальные Mappet, Blockbuster, McLib, Metamorph и
> Aperture принадлежат их авторам.

## Требования

- JDK 21 (на нём работает Gradle; сам мод собирается в байткод Java 17)
- Minecraft 1.20.1 с Fabric Loader 0.16.14+
- Blockbuster 2.7.2 для 1.20.1 во время игры

## Сборка

```bat
gradlew.bat build
```

Готовый jar появляется в `build/libs/mappet-<версия>.jar`.

После успешной сборки задача `deployMod` копирует remapped jar в папки,
указанные в `mods_dir`, `mods_dir_extra` и `mods_dir_server`. Это локальные
пути, поэтому они хранятся в `local.properties` (файл не попадает в git):

```properties
mods_dir=C:/path/to/.minecraft/mods
mods_dir_extra=C:/path/to/another/instance/mods
mods_dir_server=C:/path/to/server/mods
```

Скопируйте `local.properties.example` в `local.properties` и отредактируйте
пути. Используйте прямые слеши. Файл читается в UTF-8, поэтому кириллица в
путях поддерживается. Несуществующие папки пропускаются, сборка не падает.

## Клиентские скрипты и настройки

Клиентские скрипты хранятся на сервере в папке мира
`mappet/client_scripts` и отправляются каждому клиенту при входе.

Клиентские события и горячие клавиши настраиваются во вкладке «Настройки
клиента». Они хранятся в мире в `mappet/client_settings.json`, при входе
отправляются всем клиентам и синхронизируются между операторами.

Клиентские states остаются личными у каждого игрока и хранятся у клиента в
`config/mappet/states/`. Для сервера файл называется по адресу и порту
(`host_port.json`), для одиночного мира — по имени папки мира с коротким хешем
пути (`worldname_a1b2c3d4.json`), поэтому миры с одинаковыми названиями не
смешиваются. Изменения записываются на диск не чаще раза в секунду.

## Запуск клиента

```bat
gradlew.bat runClient
```

## Структура проекта

| Путь | Назначение |
| --- | --- |
| `src/main/java` | Исходники мода |
| `src/main/resources` | Ассеты, миксины, `fabric.mod.json` |
| `src/docgen/java` | Генератор документации скриптов |
| `libs/` | Локальный jar Blockbuster 2.7.2 (содержит слои совместимости McLib/Metamorph/Aperture) |

## Лицензия

MIT — см. `LICENSE.md`.
