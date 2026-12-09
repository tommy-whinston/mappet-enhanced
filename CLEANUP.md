# Чистка Mappet Enhanced — статус

Дата: 2026-12-10

## 1. Что уже сделано

- Удалён `client/gui/elements/GuiFacadeFaceElement.java` — старая сетка граней, заменённая на `GuiFacadeNetElement`.
- Удалён `client/gui/utils/GuiItemsElement.java` и связанный ключ `mappet.gui.items.context.remove` — старый редактор списка предметов.
- Удалены legacy-файлы `en_US.lang` и `ru_RU.lang`; Fabric 1.20.1 читает только JSON.
- Удалены неиспользуемые private-члены:
    - `GuiHUDScenePanel.lastTick`;
    - `GuiTextEditor.Completion.getSignature()`;
    - `GuiTextEditor.Completion.getKindName()`;
    - `ScriptedItemProps.initialState`.
- Удалены 82 неиспользуемых импорта. `getArguments()` в `Completion` оставлен — он используется.
- Исправлены устаревшие примеры:
    - `package-info.java` — путь `mappet/scripts_server/example.js` и команда `/mp script server exec @s example`;
    - `IScriptEvent.java` — `c.getValue(...)` вместо `c.get(...)`;
    - `docs_server.json` — те же исправления;
    - комментарий в `CommandMappet.java` — `/mp script server exec`.
- Удалён локальный мусор: `desktop-build.log`, `hs_err_pid2744.log`, `release-test.zip`, папка `release-test/`.

## 2. Проверка

- `./gradlew build -x test` — **успешно**.
- Неиспользуемых импортов по эвристике — **0**.
- Ссылок на удалённый `GuiFacadeFaceElement` нет.
- Скрипты читаются и сохраняются только как `.js`.
- Папки: `mappet/scripts_server` и `mappet/scripts_client`.
- Клиентская синхронизация отправляет только `Id` и `Code`, без `Unique` и `.json`.
- Non-unique режим удалён: все скрипты работают как unique.
- Старые миры и форматы больше не мигрируются.

Важно: сборка проверяет компиляцию, но не игровое поведение. Нужен короткий прогон: вход, `client_join`, `client_tick`, хоткей, F6/кнопка запуска, дублирование, сохранение и повторная загрузка скрипта.

## 3. `MetamorphHandler` — что это

Файл: `utils/MetamorphHandler.java`.

```java
public class MetamorphHandler
{
    @SubscribeEvent
    public void onMorphBlacklist(RegisterBlacklistEvent event)
    {
        event.blacklist.add("mappet:npc");
    }
}
```

Он должен добавлять морф `mappet:npc` в чёрный список Metamorph. Проще говоря: не давать игрокам выбирать морф NPC Mappet в меню морфов Metamorph.

Но сейчас класс **нигде не регистрируется**, поэтому обработчик не вызывается и блэклист не работает. Варианты:

- зарегистрировать его в `Mappet.EVENT_BUS` — тогда блэклист начнёт работать;
- удалить класс, если блэклист не нужен.

Пока не трогал.

## 4. Что осталось решить

### 4.1. Два мёртвых GUI-класса

Не удалял, потому что ты явно одобрил только `GuiFacadeFaceElement` и `GuiItemsElement`:

- `client/gui/utils/overlays/GuiEntityOverlayPanel.java` — нет ссылок;
- `client/gui/utils/text/GuiClickableText.java` — нет ссылок.

Если они не нужны — можно удалить тем же порядком: удалить → `compileJava`.

### 4.2. `GuiMappetDashboardPanel.copy()`

Метод не вызывается, но в lang есть ключ `mappet.gui.panels.context.copy`, а `paste()` работает. Похоже, из контекстного меню потерялось действие «Копировать».

Варианты:

- вернуть действие «Копировать» для выбранного файла;
- удалить метод и lang-ключ, если копирование не нужно.

### 4.3. Технический долг

- `api/npcs/NpcState.java` — 7 комментариев `//TODO make it work with ValueAPI`.
- `api/scripts/ScriptManager.java` — две похожие ветки компиляции: `compileScripts()` и `rebuildCompiledScripts()`.
- Пустые `catch` без логирования: `DataContext.parse()`, `CommandStateBase`, `ClientScriptWorld`.
- `ScriptManager` всё ещё наследует `BaseManager` с `.json`-кэшем, хотя `.json` больше не используется.

Это не мёртвый код, а кандидаты на отдельный рефакторинг.

## 5. Не трогать

- `capabilities/character/CharacterStorage.java` — публичный API-совместимый класс.
- `LegacyEvents` и `FabricEventBridge` — совместимость триггеров, а не старых файлов мира.
- Миксины и `mappet.mixins.json`.
- Сетевые пакеты и `Dispatcher`.
- `MappetUpdateChecker` и настройку уведомлений.
- `KeyboardHandler`, `ClientTriggerManager`, `ClientScriptSync` — недавние исправления.

## 6. Локальные файлы

Удалены: `desktop-build.log`, `hs_err_pid2744.log`, `release-test.zip`, `release-test/`.

`local.properties` **оставлен**: он не мусор, `build.gradle` читает из него пути деплоя (`mods_dir`, `mods_dir_extra`, `mods_dir_server`). Если удалить — сборка перестанет автоматически раскладывать jar.

## 7. Следующие шаги

1. Решить по `MetamorphHandler`: зарегистрировать или удалить.
2. Решить по двум оставшимся GUI-классам.
3. Решить по `copy()`.
4. Отдельно — TODO в `NpcState` и унификация `ScriptManager`.
