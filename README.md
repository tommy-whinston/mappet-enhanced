<div align="center">
  <img src="assets/readme/banner.svg" alt="Mappet Enhanced — adventure map toolset for Minecraft 1.20.1" width="100%">
  <br><br>

  <a href="https://discord.gg/jThCnm8kGr">
    <img src="https://img.shields.io/badge/Discord-join%20the%20server-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord">
  </a>
  <a href="https://github.com/tommy-whinston/mappet-enhanced/releases">
    <img src="https://img.shields.io/github/v/release/tommy-whinston/mappet-enhanced?style=for-the-badge&logo=github&label=release" alt="Latest release">
  </a>
  <a href="CHANGELOG.md">
    <img src="https://img.shields.io/badge/changelog-open-0ea5e9?style=for-the-badge" alt="Changelog">
  </a>

  <br><br>

  <img src="https://img.shields.io/badge/Minecraft-1.20.1-4caf50?style=flat-square" alt="Minecraft 1.20.1">
  <img src="https://img.shields.io/badge/Fabric-0.16.14%2B-1976d2?style=flat-square" alt="Fabric">
  <img src="https://img.shields.io/badge/License-MIT-facc15?style=flat-square" alt="MIT License">
  <img src="https://img.shields.io/badge/AI-assisted-8b5cf6?style=flat-square" alt="AI-assisted development">
</div>

---

**Mappet Enhanced** — поддерживаемый форк **Mappet Reforged** (порта оригинального **Mappet** от [McHorse](https://github.com/mchorse/mappet) на Minecraft 1.20.1 от [Bay4lly](https://github.com/Bay4lly/mappet-reforged)).

Проект ориентирован исключительно на профессиональных создателей приключенческих карт. Чтобы сфокусироваться на ключевых инструментах, стабильности и оптимизации, часть устаревшего функционала оригинала сознательно убрана.

> [!IMPORTANT]
> **Проект развивается с помощью ИИ.** Код и документация создаются с использованием ИИ-инструментов. Если вы принципиально против такого подхода — пожалуйста, не используйте проект.

## Что внутри

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🧠 Клиентские скрипты</h3>
      <p>Полноценный клиентский scripting API: события, сущности, предметы, инвентари, блоки и локальный мир.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🪄 Локальный UI и states</h3>
      <p>Клиентский UI без пакетов на сервер, клиентские states и синхронизация между клиентом и сервером.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎬 Редактор и документация</h3>
      <p>Автодополнение с сигнатурами, подсветка ошибок, импорты скриптов и встроенная документация API.</p>
    </td>
    <td width="50%" valign="top">
      <h3>⚡ Производительность</h3>
      <p>Кэширование, меньше лишних синхронизаций и оптимизации серверных скриптов и HUD-сцен.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🧩 События</h3>
      <p>70+ серверных и 30+ клиентских событий: игрок, мир, блоки, сущности, GUI, предметы и контейнеры.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🔧 Для карт, а не для всего</h3>
      <p>Фокус на инструментах для приключенческих карт и RP-режимов, без устаревшего балласта оригинала.</p>
    </td>
  </tr>
</table>

## Требования

| Компонент | Версия |
| --- | --- |
| Minecraft | 1.20.1 |
| Fabric Loader | 0.16.14+ |
| Fabric API | для 1.20.1 |
| Blockbuster | 2.7.2+ |
| Java | 17+ |

## Установка

1. Установите Fabric Loader для Minecraft 1.20.1.
2. Добавьте в `mods` Fabric API и Blockbuster.
3. Положите `mappet-*.jar` в папку `mods`.
4. Используйте одну и ту же версию Mappet Enhanced на клиенте и сервере.

## Полезные ссылки

| | |
| --- | --- |
| 💬 Discord | [Сервер сообщества](https://discord.gg/jThCnm8kGr) |
| 🚀 Релизы | [GitHub Releases](https://github.com/tommy-whinston/mappet-enhanced/releases) |
| 📜 Changelog | [Полный список изменений](CHANGELOG.md) |
| 🐞 Ошибки и идеи | [GitHub Issues](https://github.com/tommy-whinston/mappet-enhanced/issues) |
| 🧩 Исходники | [GitHub](https://github.com/tommy-whinston/mappet-enhanced) |

## Разработка

<details>
<summary><b>Сборка из исходников</b></summary>

### Требования для сборки

- JDK 21 — на нём работает Gradle; сам мод собирается в байткод Java 17.
- Minecraft 1.20.1 с Fabric Loader 0.16.14+.
- Blockbuster 2.7.2 для 1.20.1.

### Сборка

```bash
gradlew.bat build
```

Готовый jar появится в `build/libs/mappet-<версия>.jar`.

Для запуска клиента:

```bash
gradlew.bat runClient
```

### Деплой в локальные папки

Задача `deployMod` копирует remapped jar в папки из `local.properties`:

```properties
mods_dir=C:/path/to/.minecraft/mods
mods_dir_extra=C:/path/to/another/instance/mods
mods_dir_server=C:/path/to/server/mods
```

Скопируйте `local.properties.example` в `local.properties` и укажите свои пути. Файл не попадает в git.

### Структура проекта

| Путь | Назначение |
| --- | --- |
| `src/main/java` | Исходники мода |
| `src/main/resources` | Ассеты, миксины, `fabric.mod.json` |
| `src/docgen/java` | Генератор документации скриптов |
| `libs/` | Локальный jar Blockbuster 2.7.2 |

</details>

## Благодарности

- [McHorse](https://github.com/mchorse/mappet) — оригинальный Mappet.
- [Bay4lly](https://github.com/Bay4lly/mappet-reforged) — порт Mappet Reforged на 1.20.1.
- [Mappet Extras](https://github.com/TorayLife/MappetExtras) — дополнительные иконки и материалы.
- Сообщество — баг-репорты, идеи и тесты.

## Лицензия

MIT — см. [LICENSE.md](LICENSE.md).
