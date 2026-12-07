# Тест видимости морфов Mappet Enhanced 1.2.0

Цель теста — проверить `setMorphVisibleTo`, `setLocalMorph`, `getLocalMorph`, сброс морфов через `setMorph` и сохранение после перезапуска сервера.

## Игроки

- `Tommy_Whinston` — цель;
- `Lilya_Whinston` — должна видеть алмазный блок;
- `Tester_Whinston` — должна видеть изумрудный блок.

## Куда положить файлы

Для сервера файлы уже лежат в `testmappet/world/mappet`.

Запуск тестового сервера:

```powershell
cd "E:\Desktop\СЕРВЕРА\СЕРВЕРА\testmappet"
java -Xmx4G -jar fabric.jar nogui
```

Для одиночного мира с открытым LAN скопируй папку `release-test/world/mappet` в папку выбранного мира:

```text
<saves>/<название мира>/mappet/
```

Или запусти из папки `release-test`:

```powershell
.\install-to-world.ps1 "C:\Users\frash\AppData\Roaming\.tlauncher\legacy\Minecraft\game\home\Trench RolePlay\saves\<название мира>"
```

После копирования перезапусти мир/сервер — серверные скрипты читаются при старте.

Для LAN:

1. Зайди в тестовый мир как `Tommy_Whinston`.
2. Включи читы и открой мир для сети.
3. Подключи `Lilya_Whinston` и `Tester_Whinston` как LAN-клиентов.
4. Команды выполняй от имени Tommy.

## Команды

Выполняй из консоли сервера или в чате от оператора.

```text
mp script_server exec Tommy_Whinston morph_visibility_test setup
mp script_server exec Tommy_Whinston morph_visibility_test debug
mp script_server exec Tommy_Whinston morph_visibility_test state
mp script_server exec Tommy_Whinston morph_visibility_test clear
mp script_server exec Tommy_Whinston morph_visibility_test clearA
mp script_server exec Tommy_Whinston morph_visibility_test base
mp script_server exec Tommy_Whinston morph_visibility_test base2
mp script_server exec Tommy_Whinston morph_visibility_test base3
mp script_server exec Tommy_Whinston morph_visibility_test localSet
mp script_server exec Tommy_Whinston morph_visibility_test localClear
mp script_server exec Tommy_Whinston morph_visibility_test npcSetup
mp script_server exec Tommy_Whinston morph_visibility_test npcBase
mp script_server exec Tommy_Whinston morph_visibility_test npcClear
mp script_server exec Tommy_Whinston morph_visibility_test npcCleanup
```

В чате от оператора можно использовать `@s` вместо ника:

```text
/mp script_server exec @s morph_visibility_test setup
```

## Важно

Выполняй тесты по порядку и **не запускай `clear`, `clearA`, `base` или `base2` до тестов перезахода, смены измерения и перезапуска сервера**. Эти команды специально сбрасывают морфы.

## Проверка

### 1. Разные морфы для разных игроков

Выполни `setup`, затем `debug`.

В чате должно быть примерно:

```text
PLAYER setup: Lilya_Whinston=diamond block, Tester_Whinston=emerald block
DEBUG overrides=2 tracking=0 applied=0 pending=0
```

- Lilya видит Tommy как алмазный блок;
- Tester видит Tommy как изумрудный блок;
- сам Tommy и остальные видят обычного Tommy.

### 2. Перезаход viewer'а

Не запускай пока никакие сбросы.

- Lilya выходит и заходит — снова видит алмазный блок.
- Tester выходит и заходит — снова видит изумрудный блок.

После перезахода выполни `debug`. Ожидаемо:

```text
DEBUG overrides=2 tracking=... applied=... pending=0
```

`tracking` должен увеличиться. Если после перезахода `tracking` не растёт, значит mixin не срабатывает.
`applied` должен увеличиться, когда сработал override.

### 3. Смена измерения и позднее появление

- Lilya уходит в Нижний мир или Энд и возвращается — снова видит алмазный блок.
- Можно также отойти далеко, чтобы Tommy перестал трекаться, и вернуться — морф должен вернуться.

### 4. Перезапуск сервера

Останови сервер командой `stop`, проверь файл:

```text
world/data/mappet_MorphVisibility.dat
```

Запусти сервер снова, зайди Lilya и Tester — каждый снова должен увидеть свой морф.

Если после рестарта морфов нет, сначала выполни `debug`:
- `tracking` не растёт — проблема в mixin/трекинге;
- `overrides=0` — данные не загрузились;
- `applied` не растёт — override не применяется.

### 5. Сброс только для одного viewer'а

Только после тестов 2–4:

1. Выполни `setup`.
2. Выполни `clearA`.

- Lilya должна увидеть обычный морф Tommy;
- Tester всё ещё должен видеть изумрудный блок;
- после перезахода Lilya всё ещё должна видеть обычный морф, а Tester — изумрудный блок.

### 6. Сброс через setMorph

1. Выполни `setup`.
2. Выполни `state` и посмотри текущий `BASE`.
3. Выполни `base` (золотой), `base2` (железный) или `base3` (лазуритовый) — выбери тот, который **отличается** от текущего `BASE`.

Проверь:

- Lilya и Tester видят выбранный новый блок;
- старые алмазный/изумрудный блоки не вернулись;
- `debug` показывает `overrides=0`;
- после перезахода кого-то из viewer'ов тоже остаётся новый блок.

Потом снова выполни `setup` и выбери **другой** базовый блок из `base`/`base2`/`base3`. Снова проверь, что старые морфы не вернулись.

`setMorph` с тем же самым морфом не считается сменой морфа и не сбрасывает override.

### 7. Локальный морф

Выполни `localSet`.

- Tommy должен увидеть redstone_block;
- в чате: `LOCAL set: true`.

Теперь подожди и выполни `localClear`.

- Tommy должен увидеть золотой блок;
- в чате: `AFTER setMorph local is null: true`.

### 8. Клиентский скрипт

На каждом клиенте отдельно:

```text
mp script_client exec Lilya_Whinston morph_client_test clientSet
```

- клиент должен увидеть redstone_block;
- в чате: `CLIENT morph set: true`.

Потом:

```text
mp script_client exec Lilya_Whinston morph_client_test clientClear
```

- морф снимается;
- в чате: `CLIENT morph cleared: true`.

Повтори для Tester.

### 9. NPC

Выполни `npcSetup`.

- рядом с Tommy появится тестовый NPC;
- Lilya видит у NPC алмазный блок, Tester — изумрудный блок, остальные — обычный морф NPC;
- после перезахода viewer'а морф должен вернуться;
- после `npcBase` старые морфы должны сброситься;
- после перезапуска сервера override должен сохраниться, если UUID NPC не менялся.

Удалить тестовых NPC:

```text
mp script_server exec Tommy_Whinston morph_visibility_test npcCleanup
```

## Что смотреть в логах

Клиент и сервер:

```text
logs/latest.log
```

Ищи ошибки:

- `Mixin apply failed`
- `EntityTrackerEntry`
- `MorphVisibility`
- `Exception`

Если в логах есть ошибка при `setMorphVisibleTo` или после рестарта — пришли `latest.log`, `world/data/mappet_MorphVisibility.dat` и вывод команды `debug`.
