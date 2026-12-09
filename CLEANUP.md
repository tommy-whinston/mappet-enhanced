# Аудит чистки Mappet Enhanced

Дата: 2026-12-10

Цель: ещё раз внимательно проверить код после недавних изменений, убедиться, что ничего не сломано, и собрать понятный список того, что осталось почистить.

## 1. Итог проверки

- `./gradlew build -x test` — **успешно**.
- В скриптовом коде не осталось `unique`/`Unique` (кроме NPC и UUID-методов сущностей).
- Не осталось вызовов старых миграций: `migrateClientSettings`, `migrateScriptsFolder`, `migrateJsMetadata`, `hotkeys.json`.
- Скрипты читаются и сохраняются только как `.js`; `.json`-метаданные больше не создаются и не читаются.
- Папки: `mappet/scripts_server` и `mappet/scripts_client`.
- Клиентская синхронизация отправляет только `Id` и `Code`, без `Unique` и без `.json`.
- Контекстное меню «Дублировать» работает для любого скрипта, а не только открытого.
- Уведомление об обновлении отключается в настройках интерфейса.

Важно: сборка проверяет только компиляцию. После чистки всё равно нужен короткий игровой прогон: вход, `client_join`, `client_tick`, хоткей, запуск скрипта из редактора, дублирование, сохранение/перезагрузка.

## 2. Что уже удалено и проверено

- **Non-unique режим скриптов**: поле `unique`, ветки выполнения с чистыми биндингами, переключатель в редакторе, сравнения в синхронизации.
- **Старые миры**:
    - миграция `ClientTriggers` из `settings.json`;
    - перенос папок `scripts`/`client_scripts`;
    - миграция `*.js.json`;
    - чтение/запись `.json`-метаданных скриптов;
    - миграция `hotkeys.json`.
- **Старый формат скриптов**: `.js` — единственный источник; старые `.json` игнорируются.
- **Папки**: используются только `scripts_server` и `scripts_client`.

Эти пункты больше не нужно чистить — они уже удалены. Если старый мир использовал такие форматы, он не подхватится автоматически; это ожидаемо.

## 3. Безопасно удалить

### 3.1. Мёртвые GUI-классы

| Файл | Комментарий |
|---|---|
| `client/gui/elements/GuiFacadeFaceElement.java` | Старая сетка граней; заменена на `GuiFacadeNetElement`, которая используется в `GuiFacadeScreen`. |
| `client/gui/utils/GuiItemsElement.java` | Нет ссылок в Java и ресурсах. |
| `client/gui/utils/overlays/GuiEntityOverlayPanel.java` | Нет ссылок. |
| `client/gui/utils/text/GuiClickableText.java` | Нет ссылок. |

Удалять можно по одной штуке, после каждого шага — `compileJava`.

### 3.2. Legacy-языковые файлы

- `src/main/resources/assets/mappet/lang/en_US.lang`
- `src/main/resources/assets/mappet/lang/ru_RU.lang`

Fabric 1.20.1 читает только `lang/*.json`; `.lang` в коде нигде не загружаются. JSON-файлы остаются.

### 3.3. Неиспользуемые private-члены

| Файл | Член | Комментарий |
|---|---|---|
| `client/gui/panels/GuiHUDScenePanel.java` | `lastTick` | Нигде не используется. |
| `client/gui/scripts/GuiTextEditor.java` | `SignatureHelp.getSignature()` | Не вызывается. |
| `client/gui/scripts/GuiTextEditor.java` | `SignatureHelp.getKindName()` | Не вызывается. |
| `common/ScriptedItemProps.java` | `initialState` | Не используется; возможно, остаток от сброса состояний. |

`GuiMappetDashboardPanel.copy()` пока **не удалять** — см. раздел 4.

## 4. Требует решения, а не слепого удаления

### 4.1. `MetamorphHandler`

Файл: `utils/MetamorphHandler.java`.

Класс нигде не регистрируется. Сейчас он не делает ничего. Варианты:

- **зарегистрировать** в `Mappet.EVENT_BUS`, чтобы блэклист `mappet:npc` для Metamorph заработал;
- **удалить**, если этот блэклист не нужен.

Если удалить молча, поведение не изменится (он и так не работает), но если блэклист был задуман — это будет потерянная функция.

### 4.2. `GuiMappetDashboardPanel.copy()`

Метод не вызывается, но в lang есть ключ `mappet.gui.panels.context.copy`, а `paste()` работает. Похоже, из контекстного меню потерялось действие «Копировать».

Варианты:

- добавить действие «Копировать» для выбранного файла (по аналогии с «Дублировать»);
- удалить метод и lang-ключ, если копирование не нужно.

### 4.3. `ScriptedItemProps.initialState`

Поле не используется. Возможно, это остаток механизма сброса триггеров скриптового предмета. Если такого поведения нет — удалить.

## 5. Неиспользуемые импорты

Сейчас **82 импорта**. Это не влияет на игру, но засоряет код. Удалять только после проверки компиляцией.

| Файл | Кол-во |
|---|---:|
| `api/scripts/code/entities/ScriptEntity.java` | 2 |
| `api/scripts/code/items/ScriptInventory.java` | 1 |
| `api/scripts/code/ScriptFactory.java` | 1 |
| `api/scripts/code/ScriptWorld.java` | 3 |
| `api/scripts/Script.java` | 1 |
| `api/scripts/user/IScriptConditionModel.java` | 1 |
| `api/ui/components/UIComponent.java` | 3 |
| `api/ui/components/UIMorphComponent.java` | 11 |
| `api/utils/logs/MappetLogger.java` | 1 |
| `client/gui/conditions/GuiConditionOverlayPanel.java` | 1 |
| `client/gui/GuiJournalScreen.java` | 2 |
| `client/gui/huds/GuiHUDMorphsOverlayPanel.java` | 1 |
| `client/gui/npc/utils/GuiNpcStatesOverlayPanel.java` | 1 |
| `client/gui/panels/GuiLogPanel.java` | 1 |
| `client/gui/panels/GuiMappetDashboardPanel.java` | 1 |
| `client/gui/panels/GuiScriptPanel.java` | 4 |
| `client/gui/scripts/GuiTextEditor.java` | 1 |
| `client/gui/scripts/scriptedItem/GuiFormattedTextElement.java` | 1 |
| `client/gui/scripts/scriptedItem/util/Textbox.java` | 1 |
| `client/gui/triggers/GuiTriggerOverlayPanel.java` | 1 |
| `client/gui/utils/graphics/IconGraphic.java` | 1 |
| `client/gui/utils/graphics/ImageGraphic.java` | 1 |
| `client/gui/utils/UIMorphComponentRenderer.java` | 1 |
| `client/scripts/ClientControl.java` | 2 |
| `client/scripts/ClientScriptEvent.java` | 1 |
| `commands/CommandMappet.java` | 1 |
| `commands/data/CommandDataBase.java` | 2 |
| `commands/data/CommandDataClear.java` | 3 |
| `commands/data/CommandDataLoad.java` | 2 |
| `commands/factions/CommandFactionBase.java` | 3 |
| `commands/huds/CommandHudBase.java` | 2 |
| `commands/npc/CommandNpcSummon.java` | 2 |
| `commands/scripts/CommandScriptBase.java` | 2 |
| `commands/scripts/CommandScriptExec.java` | 2 |
| `commands/states/CommandStateBase.java` | 2 |
| `compat/events/legacy/LegacyEvents.java` | 1 |
| `entities/EntityNpc.java` | 1 |
| `EventHandler.java` | 6 |
| `Mappet.java` | 2 |
| `network/client/content/ClientHandlerClientSettings.java` | 1 |
| `RegisterHandler.java` | 1 |
| `tile/TileConditionModel.java` | 1 |
| `tile/TileFacade.java` | 2 |
| `utils/MappetNpcSelector.java` | 1 |

<details>
<summary>Полный список импортов</summary>

- `api/scripts/code/entities/ScriptEntity.java` — `EntityType`, `ServerCommandSource`
- `api/scripts/code/items/ScriptInventory.java` — `Text`
- `api/scripts/code/ScriptFactory.java` — `Checker`
- `api/scripts/code/ScriptWorld.java` — `Predicate`, `NbtHelper`, `Chunk`
- `api/scripts/Script.java` — `ScriptFactory`
- `api/scripts/user/IScriptConditionModel.java` — `Condition`
- `api/ui/components/UIComponent.java` — `IconRegistry`, `Icons`, `MinecraftClient`
- `api/ui/components/UIMorphComponent.java` — `DecimalFormat`, `GuiMappetDashboard`, `GuiMorphRenderer`, `GuiElement`, `GuiTrackpadElement`, `Icons`, `IKey`, `MorphManager`, `GuiNestedEdit`, `Screen`, `MinecraftClient`
- `api/utils/logs/MappetLogger.java` — `IOException`
- `client/gui/conditions/GuiConditionOverlayPanel.java` — `Screen`
- `client/gui/GuiJournalScreen.java` — `GuiElement`, `IKey`
- `client/gui/huds/GuiHUDMorphsOverlayPanel.java` — `Screen`
- `client/gui/npc/utils/GuiNpcStatesOverlayPanel.java` — `Screen`
- `client/gui/panels/GuiLogPanel.java` — `Screen`
- `client/gui/panels/GuiMappetDashboardPanel.java` — `Screen`
- `client/gui/panels/GuiScriptPanel.java` — `APIcons`, `BBIcons`, `MPIcons`, `ColorUtils`
- `client/gui/scripts/GuiTextEditor.java` — `Screen`
- `client/gui/scripts/scriptedItem/GuiFormattedTextElement.java` — `Screen`
- `client/gui/scripts/scriptedItem/util/Textbox.java` — `Screen`
- `client/gui/triggers/GuiTriggerOverlayPanel.java` — `Screen`
- `client/gui/utils/graphics/IconGraphic.java` — `ColorUtils`
- `client/gui/utils/graphics/ImageGraphic.java` — `ColorUtils`
- `client/gui/utils/UIMorphComponentRenderer.java` — `GuiElement`
- `client/scripts/ClientControl.java` — `GlStateManager`, `Consumer`
- `client/scripts/ClientScriptEvent.java` — `Text`
- `commands/CommandMappet.java` — `PlayerEntity`
- `commands/data/CommandDataBase.java` — `Nullable`, `BlockPos`
- `commands/data/CommandDataClear.java` — `Nullable`, `Dispatcher`, `BlockPos`
- `commands/data/CommandDataLoad.java` — `Nullable`, `BlockPos`
- `commands/factions/CommandFactionBase.java` — `Nullable`, `PlayerEntity`, `BlockPos`
- `commands/huds/CommandHudBase.java` — `Nullable`, `BlockPos`
- `commands/npc/CommandNpcSummon.java` — `Nullable`, `BlockPos`
- `commands/scripts/CommandScriptBase.java` — `Nullable`, `BlockPos`
- `commands/scripts/CommandScriptExec.java` — `Nullable`, `BlockPos`
- `commands/states/CommandStateBase.java` — `Nullable`, `BlockPos`
- `compat/events/legacy/LegacyEvents.java` — `Text`
- `entities/EntityNpc.java` — `EntitySelector`
- `EventHandler.java` — `Field`, `ReflectionUtils`, `AbstractClientPlayerEntity`, `ClientPlayerEntity`, `OtherClientPlayerEntity`, `EntitySelector`
- `Mappet.java` — `ValueFloat`, `EnvType`
- `network/client/content/ClientHandlerClientSettings.java` — `MinecraftClient`
- `RegisterHandler.java` — `EntityDimensions`
- `tile/TileConditionModel.java` — `Box`
- `tile/TileFacade.java` — `HashMap`, `Map`
- `utils/MappetNpcSelector.java` — `EntitySelectorReader`

</details>

## 6. Устаревшая документация и метаданные

- `api/scripts/user/package-info.java:6` — пример с `/mp script eval @r example`, но команда удалена.
- `api/scripts/user/IScriptEvent.java:94,189` — примеры `c.get("block")` и `c.get("message")`; метода `c.get` нет, правильно `c.getValue(...)`.
- `assets/mappet/docs_server.json` (строки ~197, ~244, ~20293) — те же устаревшие примеры.
- `commands/CommandMappet.java:32` — комментарий всё ещё упоминает старую команду `/mp script exec`.
- `resources/fabric.mod.json` — в `description` битая кодировка: `... (AI-assisted development / ࠧࠡ�⪺ � ������� ��)`. Лучше заменить на чистый текст.

Это не влияет на игру, но вводит в заблуждение.

## 7. Технический долг

- `api/npcs/NpcState.java` — 7 комментариев `//TODO make it work with ValueAPI`.
- `api/scripts/ScriptManager.java` — две похожие ветки компиляции: `compileScripts()` и `rebuildCompiledScripts()`. Не мёртвый код, но кандидат на унификацию.
- Пустые `catch` без логирования: `DataContext.parse()`, `CommandStateBase`, `ClientScriptWorld`. Проверить, не скрывают ли они ошибки.
- `ScriptManager` всё ещё наследует `BaseManager` с `.json`-кэшем, хотя `.json` больше не используется. Это не ломает игру, но можно упростить отдельным рефакторингом.

## 8. Не трогать

- `capabilities/character/CharacterStorage.java` — публичный API-совместимый класс.
- `LegacyEvents` и `FabricEventBridge` — совместимость триггеров, а не старых файлов мира.
- Миксины и их регистрацию в `mappet.mixins.json`.
- Сетевые пакеты и их регистрацию в `Dispatcher`.
- `MappetUpdateChecker` и настройку уведомлений.
- `KeyboardHandler`, `ClientTriggerManager`, `ClientScriptSync` — недавние исправления; менять только с отдельным тестом.

## 9. Локальный мусор (вне git)

Эти файлы уже в `.gitignore`, но лежат в папке проекта:

- `desktop-build.log`
- `hs_err_pid2744.log`
- `release-test.zip`
- `local.properties`
- `release-test/`

Их можно удалить локально, на репозиторий это не влияет.

## 10. Рекомендуемый порядок

1. Удалить 4 мёртвых GUI-класса.
2. Удалить 82 неиспользуемых импорта и сразу проверить `compileJava`.
3. Удалить legacy `.lang`-файлы.
4. Удалить `lastTick`, `getSignature()`, `getKindName()`, `initialState`.
5. Решить по `MetamorphHandler`: зарегистрировать или удалить.
6. Решить по `copy()`: вернуть действие «Копировать» или удалить метод и ключ.
7. Починить устаревшие примеры в Javadoc/доках и битое описание в `fabric.mod.json`.
8. Отдельно, уже не в этой чистке: TODO в `NpcState` и унификация `ScriptManager`.
