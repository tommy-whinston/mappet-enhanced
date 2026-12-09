# Аудит чистки Mappet Enhanced

Дата: 2026-12-10

Цель: найти неиспользуемый код, файлы, ресурсы и технический мусор. Часть пунктов уже удалена (см. раздел 7).

## Кратко

- 4 неиспользуемых GUI-класса и 1 обработчик событий без регистрации.
- 82 неиспользуемых импорта.
- 2 legacy-файла `.lang`, которые не читаются в 1.20.1.
- 5 неиспользуемых private-полей/методов.
- Несколько устаревших комментариев и примеров в документации.
- Локальные артефакты сборки, которые лежат вне git.

## 1. Неиспользуемые классы

Проверено поиском по Java-коду и ресурсам: ссылок нет.

| Файл | Размер | Комментарий |
|---|---:|---|
| `client/gui/elements/GuiFacadeFaceElement.java` | ~5.8 КБ | Старая версия сетки граней. Заменена на `GuiFacadeNetElement`, которая используется в `GuiFacadeScreen`. |
| `client/gui/utils/GuiItemsElement.java` | ~2.6 КБ | Нет ссылок. Похоже на старый элемент списка предметов. |
| `client/gui/utils/overlays/GuiEntityOverlayPanel.java` | ~0.7 КБ | Нет ссылок. Старый оверлей выбора сущности. |
| `client/gui/utils/text/GuiClickableText.java` | ~0.9 КБ | Нет ссылок. Старый кликабельный текст. |

Отдельно:

- `capabilities/character/CharacterStorage.java` — **не удалять**: публичный API-совместимый класс, помечен как «retained for API compatibility».
- `utils/MetamorphHandler.java` — нигде не регистрируется. Либо удалить, либо зарегистрировать в `Mappet.EVENT_BUS`; сейчас блэклист `mappet:npc` для Metamorph фактически не работает.

## 2. Неиспользуемые private-поля и методы

| Файл | Член | Комментарий |
|---|---|---|
| `client/gui/panels/GuiHUDScenePanel.java` | `lastTick` | Нигде не читается и не пишется. |
| `client/gui/panels/GuiMappetDashboardPanel.java` | `copy()` | Не вызывается. При этом есть lang-ключ `mappet.gui.panels.context.copy` и рабочий `paste()` — похоже, потерялось действие «Копировать» в контекстном меню. |
| `client/gui/scripts/GuiTextEditor.java` | `SignatureHelp.getSignature()` | Не вызывается. |
| `client/gui/scripts/GuiTextEditor.java` | `SignatureHelp.getKindName()` | Не вызывается. |
| `common/ScriptedItemProps.java` | `initialState` | Не используется. Возможно, остаток от механизма сброса состояний. |

## 3. Неиспользуемые импорты

82 импорта. Полный список по файлам:

| Файл | Кол-во | Импорты |
|---|---:|---|
| `api/scripts/code/entities/ScriptEntity.java` | 2 | `EntityType`, `ServerCommandSource` |
| `api/scripts/code/items/ScriptInventory.java` | 1 | `Text` |
| `api/scripts/code/ScriptFactory.java` | 1 | `Checker` |
| `api/scripts/code/ScriptWorld.java` | 3 | `Predicate`, `NbtHelper`, `Chunk` |
| `api/scripts/Script.java` | 1 | `ScriptFactory` |
| `api/scripts/user/IScriptConditionModel.java` | 1 | `Condition` |
| `api/ui/components/UIComponent.java` | 3 | `IconRegistry`, `Icons`, `MinecraftClient` |
| `api/ui/components/UIMorphComponent.java` | 11 | `DecimalFormat`, `GuiMappetDashboard`, `GuiMorphRenderer`, `GuiElement`, `GuiTrackpadElement`, `Icons`, `IKey`, `MorphManager`, `GuiNestedEdit`, `Screen`, `MinecraftClient` |
| `api/utils/logs/MappetLogger.java` | 1 | `IOException` |
| `client/gui/conditions/GuiConditionOverlayPanel.java` | 1 | `Screen` |
| `client/gui/GuiJournalScreen.java` | 2 | `GuiElement`, `IKey` |
| `client/gui/huds/GuiHUDMorphsOverlayPanel.java` | 1 | `Screen` |
| `client/gui/npc/utils/GuiNpcStatesOverlayPanel.java` | 1 | `Screen` |
| `client/gui/panels/GuiLogPanel.java` | 1 | `Screen` |
| `client/gui/panels/GuiMappetDashboardPanel.java` | 1 | `Screen` |
| `client/gui/panels/GuiScriptPanel.java` | 4 | `APIcons`, `BBIcons`, `MPIcons`, `ColorUtils` |
| `client/gui/scripts/GuiTextEditor.java` | 1 | `Screen` |
| `client/gui/scripts/scriptedItem/GuiFormattedTextElement.java` | 1 | `Screen` |
| `client/gui/scripts/scriptedItem/util/Textbox.java` | 1 | `Screen` |
| `client/gui/triggers/GuiTriggerOverlayPanel.java` | 1 | `Screen` |
| `client/gui/utils/graphics/IconGraphic.java` | 1 | `ColorUtils` |
| `client/gui/utils/graphics/ImageGraphic.java` | 1 | `ColorUtils` |
| `client/gui/utils/UIMorphComponentRenderer.java` | 1 | `GuiElement` |
| `client/scripts/ClientControl.java` | 2 | `GlStateManager`, `Consumer` |
| `client/scripts/ClientScriptEvent.java` | 1 | `Text` |
| `commands/CommandMappet.java` | 1 | `PlayerEntity` |
| `commands/data/CommandDataBase.java` | 2 | `Nullable`, `BlockPos` |
| `commands/data/CommandDataClear.java` | 3 | `Nullable`, `Dispatcher`, `BlockPos` |
| `commands/data/CommandDataLoad.java` | 2 | `Nullable`, `BlockPos` |
| `commands/factions/CommandFactionBase.java` | 3 | `Nullable`, `PlayerEntity`, `BlockPos` |
| `commands/huds/CommandHudBase.java` | 2 | `Nullable`, `BlockPos` |
| `commands/npc/CommandNpcSummon.java` | 2 | `Nullable`, `BlockPos` |
| `commands/scripts/CommandScriptBase.java` | 2 | `Nullable`, `BlockPos` |
| `commands/scripts/CommandScriptExec.java` | 2 | `Nullable`, `BlockPos` |
| `commands/states/CommandStateBase.java` | 2 | `Nullable`, `BlockPos` |
| `compat/events/legacy/LegacyEvents.java` | 1 | `Text` |
| `entities/EntityNpc.java` | 1 | `EntitySelector` |
| `EventHandler.java` | 6 | `Field`, `ReflectionUtils`, `AbstractClientPlayerEntity`, `ClientPlayerEntity`, `OtherClientPlayerEntity`, `EntitySelector` |
| `Mappet.java` | 2 | `ValueFloat`, `EnvType` |
| `network/client/content/ClientHandlerClientSettings.java` | 1 | `MinecraftClient` |
| `RegisterHandler.java` | 1 | `EntityDimensions` |
| `tile/TileConditionModel.java` | 1 | `Box` |
| `tile/TileFacade.java` | 2 | `HashMap`, `Map` |
| `utils/MappetNpcSelector.java` | 1 | `EntitySelectorReader` |

Замечание: в таблице для `UIMorphComponent` указано больше импортов, чем в исходном списке (там часть строк относилась к другим классам); перед удалением лучше прогнать компиляцию.

## 4. Legacy-ресурсы

- `src/main/resources/assets/mappet/lang/en_US.lang`
- `src/main/resources/assets/mappet/lang/ru_RU.lang`

Fabric 1.20.1 читает языковые файлы из `lang/*.json`; `.lang` в коде нигде не загружаются. Эти два файла — наследие старых версий и не используются. JSON-файлы (`en_us.json`, `ru_ru.json`) остаются.

## 5. Устаревшие комментарии и документация

- `api/scripts/user/package-info.java:6` — пример с `/mp script eval @r example`, но команда удалена.
- `api/scripts/user/IScriptEvent.java:94,189` — примеры `c.get("block")` и `c.get("message")`, хотя метода `c.get` нет; правильно `c.getValue(...)`.
- `assets/mappet/docs_server.json` (строки ~197, ~244, ~20293) — те же устаревшие примеры `c.get(...)` и `/mp script eval`.
- `commands/CommandMappet.java:32` — комментарий всё ещё упоминает старую команду `/mp script exec`.
- `resources/fabric.mod.json` — в `description` битая кодировка: `... (AI-assisted development / ࠧࠡ�⪺ � ������� ��)`. Стоит заменить на чистый текст.

## 6. Технический долг

- `api/npcs/NpcState.java` — 7 комментариев `//TODO make it work with ValueAPI` (строки ~39, 142, 165, 170, 175, 192, 208).
- `api/scripts/ScriptManager.java` — две похожие ветки компиляции: `compileScripts()` и `rebuildCompiledScripts()`. Кандидат на унификацию, но не мёртвый код.
- Пустые `catch` без логирования: `DataContext.parse()`, `CommandStateBase`, `ClientScriptWorld`. Проверить, не скрывают ли они ошибки.
- `NpcState` и старые `LegacyEvents` — много совместимости с 1.12; удалять только после отдельного аудита.

## 7. Совместимость со старыми мирами

Удалено:

- миграция `ClientTriggers` из старого `settings.json` в `client_settings.json`;
- автоматический перенос папок `scripts` → `scripts_server` и `client_scripts` → `scripts_client`;
- миграция старых файлов `*.js.json`;
- чтение и запись `.json`-метаданных скриптов;
- миграция `hotkeys.json` в `settings.json`.

Старые миры с такими форматами больше не поддерживаются: скрипты читаются только из `.js`, папки должны называться `scripts_server` и `scripts_client`.

Осталось не трогать:

- `LegacyEvents` и `FabricEventBridge` — на них держится совместимость триггеров, а не старых файлов мира.
- `CharacterStorage` — публичный API.

## 8. Локальный мусор (вне git)

Эти файлы уже в `.gitignore`, но лежат в папке проекта:

- `desktop-build.log`
- `hs_err_pid2744.log`
- `release-test.zip`
- `local.properties`
- `release-test/`

Их можно удалить локально, на репозиторий это не влияет.

## 9. Рекомендуемый порядок чистки

1. Удалить 4 неиспользуемых GUI-класса.
2. Удалить 82 неиспользуемых импорта и проверить `./gradlew compileJava`.
3. Решить по `MetamorphHandler`: зарегистрировать или удалить.
4. Удалить legacy `.lang`-файлы.
5. Починить устаревшие примеры в Javadoc и `docs_server.json`, а также битое описание в `fabric.mod.json`.
6. Отдельно, не в этой чистке: унификация `ScriptManager` и TODO в `NpcState`.
