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
`config/mappet/states/`. Для сервера имя файла — хеш адреса и порта
(`server_ab12cd34ef56.json`), чтобы адрес не был виден. Для одиночного мира —
имя папки мира плюс хеш пути (`worldname_a1b2c3d4.json`), поэтому миры с
одинаковыми названиями не смешиваются.

Состояния кэшируются в памяти, пишутся на диск не чаще раза в секунду и при
выходе из мира. Запись атомарная: сначала во временный файл, потом замена
основного.

У серверных скриптов прямого доступа к клиентским states нет. Значения
запрашиваются через `sendToClient`, а клиент отвечает через `sendToServer`;
ответ приходит в серверный триггер `client_data`.

Во вкладке «Настройки клиента» оператор может выбрать другого игрока и
посмотреть его клиентские states. Сервер запрашивает снапшот у клиента
игрока, а изменения отправляются обратно и сохраняются у него.

У `sendToClient` и `sendToServer` есть вариант с каналом:

```js
c.getSubject().sendToClient("shop:open", { item: "sword" });
c.getClient().sendToServer("shop:buy", { item: "sword" });
```

В принимающем триггере канал доступен как `c.getValue("channel")`, а данные —
как `c.getValue("obj")` или `c.getValue("nbt")`.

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

## Благодарности

TorayLife за иконки из [MappetExtras](https://github.com/TorayLife/MappetExtras).

## Лицензия

MIT — см. `LICENSE.md`.
