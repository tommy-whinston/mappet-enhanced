<div align="center">
  <h1>Mappet Enhanced</h1>
  <p><b>Adventure map toolset for Minecraft 1.20.1 · Fabric</b></p>
  <p>
    <sub><a href="https://github.com/Bay4lly/mappet-reforged">forked from <b>Bay4lly/mappet-reforged</b></a></sub>
  </p>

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

## Возможности

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🧠 Клиентские скрипты</h3>
      <p>Клиентские скрипты с доступом к игроку, сущностям, предметам и миру.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🪄 Интерфейс и состояния</h3>
      <p>Клиентский интерфейс и состояния для сложных карт и режимов.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎬 Редактор и документация</h3>
      <p>Удобный редактор скриптов с подсказками, проверкой ошибок, встроенной документацией и набором тем оформления.</p>
    </td>
    <td width="50%" valign="top">
      <h3>⚡ Производительность</h3>
      <p>Улучшена производительность и стабильность.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🧩 События</h3>
      <p>Большой набор серверных и клиентских событий.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🔧 Не для всего</h3>
      <p>Фокус на инструментах для игровых режимов и серверов.</p>
    </td>
  </tr>
</table>

## Требования

| Компонент | Версия |
| --- | --- |
| Minecraft | 1.20.1 |
| Fabric Loader | 0.16.14+ |
| Fabric API | для 1.20.1 |
| Blockbuster | 2.7.3+ |
| Sodium | 0.5.11+ (нужен для Indium, только клиент) |
| Indium | 1.0.36+ для 1.20.1 (только клиент) |
| Java | 17+ |

## Установка

1. Установите Fabric Loader для Minecraft 1.20.1.
2. Добавьте в `mods` Fabric API и Blockbuster. На клиенте дополнительно нужны Sodium и Indium — без Indium мод не запустится. На выделенный сервер Indium и Sodium класть не нужно.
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
- Blockbuster 2.7.3 для 1.20.1.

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
| `libs/` | Локальный jar Blockbuster 2.7.3 |

</details>

## Благодарности

- [McHorse](https://github.com/mchorse/mappet) — оригинальный Mappet.
- [Bay4lly](https://github.com/Bay4lly/mappet-reforged) — порт Mappet Reforged на 1.20.1.
- [Mappet Extras](https://github.com/TorayLife/MappetExtras) — дополнительные иконки и материалы.
- [Nashorn](https://github.com/openjdk/nashorn) — встроенный JavaScript-движок (GPLv2 + Classpath Exception).
- Сообщество — баг-репорты, идеи и тесты.

## Лицензия

MIT — см. [LICENSE.md](LICENSE.md).

© 2021 McHorse · © 2026 Bay4lly · © 2026 Tommy_Whinston
