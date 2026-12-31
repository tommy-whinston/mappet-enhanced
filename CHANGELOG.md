# Список изменений

## Версия 1.4.3 (в разработке)

Пользовательские команды, расширение скриптового API и доработки интерфейса.

### Полный список изменений:

- Новые возможности:
    - В серверной панели появился редактор пользовательских команд: название, алиасы, аргументы с типами и подсказками, триггер и условие включения. Команды показываются в подсказках чата только при выполненном условии включения и с учётом прав; в скриптах доступны значения `command`, `args`, `arg1`, `arg2`... и значения именованных аргументов.
    - Глобальные события в серверной панели показываются компактными карточками с переменными и кнопкой редактирования действий, с фильтром по категориям, поиском и подсказками переменных при наведении; состояния вынесены на первую вкладку.
    - Вкладка «Клиентские настройки» оформлена так же: состояния первой вкладкой и компактные карточки клиентских событий с фильтром и поиском.
    - В состояниях появились типы Array и Object; состояния можно читать и изменять как типизированные значения, работать с массивами, объектами, вложенными путями, фракциями, копировать, сериализовать в NBT/JSON и выполнять пакетные изменения.
    - Условия и триггеры можно выполнять из скриптов, собирать, копировать и сохранять в NBT; добавлены флаги `not`/`or`, обёртки State/Faction/Entity/Permission-условий, сравнение и селектор, запуск триггеров и частоты блоков; добавлены функции выражений `state_has`, `state_len`, `state_num`, `state_str`, `state_get`, `random`, `inv_count`, `player_permission`.
    - В мире доступны флаги обновления блоков и разрушение с дропом, безопасные массовые операции с лимитами, блочные сущности с позицией и состоянием, погода и время, измерения по ключу, звук по категориям, параметрические частицы, расширенный рейкаст с игнорированием сущностей, взрывы с режимами.
    - В серверном API появились консольные команды, права/OP, сохранение мира, сложность, боссбар, скорборд, планировщик скриптов, расширенные схематики (поворот, зеркало, размеры), операции с файлами, математика, уровни логгера и состояние речи в голосовом чате.
    - Для игрока и сущностей добавлены воздух, истощение, полёт, огонь, неуязвимость, точки спавна с измерением, титры/actionbar/таб-лист, контейнеры, достижения, рецепты, атрибуты и именованные модификаторы, урон по типам и эффекты зелий, отменяемые анимации движения и поворота, AI-наблюдение, патруль с сохранением, поля NPC, операции с инвентарём, зачарования и CustomModelData.
    - Клиентские скрипты получили HUD-оверлеи без экрана, маркеры и фигуры в мире, локальные частицы/звуки, уведомления, камеру с FOV/позицией/анимациями, планировщик задач, ввод и динамические хоткеи, локальные состояния, интроспекцию сущностей, отменяемые события чата и взаимодействий, локальные HUD-сцены, прямые геттеры настроек.
    - В UI-билдере появились progress bar, slider, захват клавиши, image-компонент, перегрузки предметов, смена обработчика, возврат из layout, удаление/очистка компонентов; UI-контекст получил JS-данные, доступ по ID, сброс и закрытие.
    - Контент-API: типизированные кастомные блоки и предметы, рецепты (включая `campfire_cooking`), пользовательские команды с правами, кулдауном и новыми типами аргументов, права/OP, фракции, регионы, NPC-шаблоны, квесты, слоты сохранений, Forge-триггеры с полным контекстом события, мультидроп/опыт/шёлк и теги блоков/предметов.
- Изменения в API:
    - Полные описания методов и классов доступны во встроенной документации API.
    - Новые интерфейсы и классы (серверное API):
        - `IScriptBossBar`, `IScriptEntityConditionBlock`, `IScriptFactionConditionBlock`, `IScriptStateConditionBlock`, `IScriptPropertyConditionBlock`, `IScriptCommandArgument`, `IScriptCommandManager`, `IScriptCustomBlock`, `IScriptCustomCommand`, `IScriptCustomItem`, `IScriptDataSlots`, `IScriptFaction`, `IScriptFactions`, `IScriptNpcState`, `IScriptNpcTemplate`, `IScriptPermissions`, `IScriptQuest`, `IScriptQuestManager`, `IScriptRecipe`, `IScriptRecipeManager`, `IScriptRegionTileEntity`, `IScriptAttributeModifier`, `IScriptPotionEffect`, `IScriptExpression`, `IScriptScoreboard`, `IScriptClientScriptTriggerBlock`, `UIComponentRegistry`, `UIImageComponent`, `UIKeybindComponent`, `UIProgressBarComponent`, `UISliderComponent`.
    - Серверное API:
        - `IScriptConditionModel`: `getScriptChecker()`, `setScriptChecker()`.
        - `IScriptEvent`: `hasValue()`, `getValue()`, `removeValue()`, `copyValues()`.
        - `IScriptRayTrace`: `getBlockFace()`, `getBlockState()`, `getDistance()`.
        - `IScriptServer`: `getWorlds()`, `executeCommand()`, `isOp()`, `isPlayerOp()`, `setOp()`, `getPlayerByUuid()`, `getPlayerCount()`, `getMaxPlayers()`, `saveAll()`, `setDifficulty()`, `setDifficultyLocked()`, `isHardcore()`, `isDifficultyLocked()`, `scheduleScript()`, `getBossBar()`, `removeBossBar()`, `getBossBarIds()`, `getScoreboard()`, `getCustomCommands()`, `getCustomCommand()`, `createCustomCommand()`, `removeCustomCommand()`, `applyCustomCommands()`, `getCommands()`, `reloadCustomContent()`, `reloadCustomBlocks()`, `reloadCustomItems()`, `getRecipeIds()`, `getRecipe()`, `createRecipe()`, `removeRecipe()`, `getRecipes()`, `saveDataSlot()`, `loadDataSlot()`, `hasDataSlot()`, `getDataSlotIds()`, `deleteDataSlot()`, `getDataSlots()`.
        - `IScriptWorld`: `setBlock()`, `setBlockAndUpdate()`, `breakBlock()`, `getBlockEntity()`, `getBlockLight()`, `getSkyLight()`, `getTopY()`, `isBlockLoaded()`, `getSpawnPoint()`, `setSpawnPoint()`, `isDay()`, `isNight()`, `getPlayers()`, `getClosestPlayer()`, `getDimensionKey()`, `triggerCustomBlock()`, `getRegion()`, `getRegions()`, `isThundering()`, `setThundering()`, `setWeather()`, `getRainGradient()`, `getThunderGradient()`, `spawnParticles()`, `spawnDustParticles()`, `spawnBlockParticles()`, `spawnItemParticles()`, `playSound()`, `stopSound()`, `rayTrace()`, `fill()`, `executeCommand()`, `getEntities()`, `scheduleScript()`, `getScoreboard()`.
        - `IScriptTileEntity`: `getPosition()`, `getX()`, `getY()`, `getZ()`, `getWorld()`, `getBlockState()`, `markDirty()`, `remove()`.
        - `IScriptChecker`: `getDefaultValue()`, `setDefaultValue()`, `getScriptCondition()`, `setScriptCondition()`, `check()`, `toNBT()`, `fromNBT()`.
        - `IScriptCondition`: `getDefaultValue()`, `setDefaultValue()`, `size()`, `clear()`, `addAnd()`, `addOr()`, `copy()`, `test()`, `toNBT()`, `fromNBT()`.
        - `IScriptConditionConditionBlock`: `getScriptCondition()`, `setScriptCondition()`.
        - `IScriptConditionFactory`: `createStateConditionBlock()`, `createFactionConditionBlock()`, `createEntityConditionBlock()`.
        - `IScriptConditionBlock`: `isNot()`, `setNot()`, `isOr()`, `setOr()`.
        - `IScriptTargetConditionBlock`: `getSelector()`, `setSelector()`.
        - `ScriptBox`: `getCenter()`, `getSize()`, `expand()`, `getBlocksPositions()`.
        - `ScriptVector`: `set()`, `floor()`, `blockPos()`, `distanceSquaredTo()`, `horizontalDistanceTo()`, `hashCode()`.
        - `IScriptEntity`: `getFireTicks()`, `setFireTicks()`, `isInvulnerable()`, `setInvulnerable()`, `giveItemRemainder()`, `cancelRotateTo()`, `stopRotating()`, `damage()`, `getAttacker()`, `setAttacker()`, `setModifier()`, `setAttributeBase()`, `getAttributeBase()`, `getAttributeValue()`, `setBaseValue()`, `getBaseValue()`, `addAttributeModifier()`, `hasAttributeModifier()`, `removeAttributeModifier()`, `clearAttributeModifiers()`, `getAttributeModifiers()`, `applyPotion()`, `getPotionDuration()`, `getPotionAmplifier()`, `getActivePotions()`, `cancelMoveTo()`, `stopMoving()`, `getObservedEntity()`, `clearObservedEntity()`, `getEntityPatrolPoints()`, `removeEntityPatrolPoint()`, `getRepeatingCommands()`, `hasRepeatingCommand()`, `getDimensionKey()`, `teleport()`, `getEntities()`, `scheduleScript()`, `rayTrace()`, `playSound()`.
        - `IScriptNpc`: `setState()`, `setFaction()`, `isUnique()`, `setUnique()`, `getNpcMaxHealth()`, `setNpcMaxHealth()`, `getNpcHealth()`, `setNpcHealth()`, `getRegenDelay()`, `setRegenDelay()`, `getRegenFrequency()`, `setRegenFrequency()`, `canRanged()`, `setCanRanged()`, `hasPost()`, `setHasPost()`, `getPostPosition()`, `setPostPosition()`, `getPostRadius()`, `setPostRadius()`, `getFallback()`, `setFallback()`, `isPatrolCirculate()`, `setPatrolCirculate()`, `getSightRadius()`, `setSightRadius()`, `getFlee()`, `setFlee()`, `doesAlwaysWander()`, `setAlwaysWander()`, `canFly()`, `setCanFly()`, `setFlightHeight()`, `getFlightMinHeight()`, `getFlightMaxHeight()`, `hasNoGravity()`, `setHasNoGravity()`, `addDrop()`, `clearDrops()`, `doesRespawn()`, `setRespawn()`, `getRespawnDelay()`, `setRespawnDelay()`, `doesRespawnOnCoordinates()`, `setRespawnOnCoordinates()`, `getRespawnPosX()`, `setRespawnPosX()`, `getRespawnPosY()`, `setRespawnPosY()`, `getRespawnPosZ()`, `setRespawnPosZ()`, `getRespawnPosition()`, `setRespawnPosition()`, `clearRespawnPosition()`, `doesRespawnSaveUuid()`, `setRespawnSaveUuid()`, `getStateData()`, `setStateData()`.
        - `IScriptPlayer`: `setSpawnPoint()`, `getSpawnPointDimension()`, `getSpawnPointAngle()`, `getAir()`, `setAir()`, `getMaxAir()`, `getExhaustion()`, `setExhaustion()`, `setFlying()`, `isFlyingAllowed()`, `sendTitle()`, `sendTitleRaw()`, `clearTitle()`, `resetTitle()`, `sendActionBarRaw()`, `sendTabHeaderFooter()`, `sendTabHeader()`, `sendTabHeaderFooterRaw()`, `clearTabHeaderFooter()`, `loadResourcePack()`, `openInventory()`, `openBlockInventory()`, `closeInventory()`, `grantAdvancement()`, `revokeAdvancement()`, `hasAdvancement()`, `hasAdvancementCriterion()`, `unlockRecipe()`, `getEntities()`, `scheduleScript()`, `isOp()`, `getPermissionLevel()`, `hasPermissionLevel()`, `getFactionScore()`, `hasFaction()`, `setFactionScore()`, `addFactionScore()`, `joinFaction()`, `leaveFaction()`, `getFactionAttitude()`, `startQuest()`, `getQuestState()`, `setQuestState()`, `completeQuest()`, `failQuest()`, `getActiveQuests()`, `getObjective()`, `setObjective()`, `addObjective()`, `completeObjective()`, `isObjectiveComplete()`.
        - `IScriptFactory`: `fromJS()`, `listFromJS()`, `fromNBT()`, `createCompoundFromJson()`, `createListFromJson()`, `parseJson()`, `parseCompound()`, `parseList()`, `isValidNbt()`, `createExpression()`, `isPointInBounds()`, `vectorFromRotation()`, `getSchematicIds()`, `schematicExists()`, `deleteSchematic()`, `getScriptsDir()`, `getConfigDir()`, `getSchematicsDir()`, `getCustomBlockIds()`, `getCustomItemIds()`, `getCustomBlock()`, `getCustomItem()`, `createCustomItem()`, `createCustomBlockState()`, `reloadCustomContent()`, `reloadCustomBlocks()`, `reloadCustomItems()`, `triggerCustomBlock()`, `getCustomItemId()`, `getItemStates()`, `hasItemState()`, `resetItemState()`, `getRecipeIds()`, `getRecipe()`, `createRecipe()`, `removeRecipe()`, `getRecipes()`, `getCustomCommands()`, `getCustomCommand()`, `createCustomCommand()`, `removeCustomCommand()`, `applyCustomCommands()`, `getCommands()`, `getPermissions()`, `getFactionIds()`, `getFaction()`, `getFactions()`, `getRegion()`, `getRegions()`, `getNpcIds()`, `hasNpc()`, `getNpc()`, `createNpc()`, `getQuests()`, `getQuest()`, `getDataSlots()`, `saveDataSlot()`, `loadDataSlot()`, `hasDataSlot()`, `getDataSlotIds()`, `deleteDataSlot()`.
        - `IScriptInventory`: `insert()`, `addStack()`, `count()`, `getStackCount()`, `has()`, `contains()`, `hasItem()`, `find()`, `remove()`, `removeFromSlot()`, `removeItem()`, `swapSlots()`, `swap()`, `getStacks()`, `setStacks()`, `transferTo()`, `setSlot()`, `clearSlot()`, `getSize()`.
        - `IScriptItem`: `getCustomId()`, `isBlockItem()`, `getMaxCount()`, `getMaxDamage()`, `isDamageable()`, `createStack()`, `getTranslationKey()`, `getTags()`, `isInTag()`.
        - `IScriptItemStack`: `getOrCreateData()`, `clearData()`, `getDamage()`, `setDamage()`, `getMaxDamage()`, `isDamageable()`, `setLoreList()`, `hasLore()`, `getEnchantmentLevel()`, `hasEnchantment()`, `getEnchantments()`, `getEnchantmentIds()`, `addEnchantment()`, `setEnchantments()`, `removeEnchantment()`, `getCustomModelData()`, `setCustomModelData()`, `clearCustomModelData()`, `getCustomItemId()`, `getItemStates()`, `hasItemState()`, `resetItemState()`.
        - `IMappetLogger`: `error()`, `warning()`, `info()`, `debug()`, `log()`, `setLevel()`, `getLevel()`, `getFile()`, `getLogFile()`.
        - `IMappetSchematic`: `place()`, `isValid()`, `rotate()`, `mirror()`, `getWidth()`, `getHeight()`, `getLength()`, `getSize()`, `getBlockCount()`, `isEmpty()`, `clear()`, `exists()`.
        - `IMappetStates`: `setArr()`, `getArr()`, `isArray()`, `setObj()`, `getObj()`, `isObject()`, `setBoolean()`, `getBoolean()`, `isBoolean()`, `set()`, `get()`, `getType()`, `getOr()`, `setIfAbsent()`, `toggle()`, `arrLength()`, `push()`, `pop()`, `unshift()`, `shift()`, `removeAt()`, `insertAt()`, `arrContains()`, `arrIndexOf()`, `arrAddAll()`, `arrSet()`, `arrGet()`, `objHas()`, `objGet()`, `objSet()`, `objRemove()`, `objKeys()`, `objSize()`, `objMerge()`, `hasPath()`, `getPath()`, `setPath()`, `removePath()`, `getFactionScore()`, `setFactionScore()`, `addFactionScore()`, `hasFaction()`, `clearFactionScore()`, `getFactions()`, `clearAllFactionScores()`, `getFactionNames()`, `size()`, `isEmpty()`, `getAll()`, `setAll()`, `mergeAll()`, `copy()`, `rename()`, `keysMasked()`, `toNBT()`, `fromNBT()`, `toJson()`, `fromJson()`, `beginBatch()`, `endBatch()`, `runBatch()`.
        - `IMappetUIBuilder`: `progressBar()`, `slider()`, `keybind()`, `image()`, `handler()`, `end()`, `remove()`, `clear()`, `getChildren()`.
        - `IMappetUIContext`: `getDataJS()`, `getValue()`, `setValue()`, `has()`, `getIds()`, `resetData()`, `isOpen()`, `close()`.
        - `INBT`: `getType()`, `isNumber()`, `isString()`, `toJS()`, `toJson()`.
        - `INBTCompound`: `getType()`, `has()`, `getByteArray()`, `setByteArray()`, `getIntArray()`, `setIntArray()`, `getLongArray()`, `setLongArray()`, `getOrCreateCompound()`, `getOrCreateList()`, `clear()`, `merge()`, `mergeDeep()`, `removeIfPresent()`.
        - `INBTList`: `addAll()`, `clear()`, `insert()`, `contains()`, `indexOf()`, `get()`, `getValue()`, `addValue()`.
        - `IScriptTrigger`: `size()`, `clear()`, `copy()`, `toNBT()`, `fromNBT()`, `trigger()`.
        - `IScriptTriggerFactory`: `createClientScriptTriggerBlock()`.
        - `IScriptItemTriggerBlock`: `getItemStack()`, `setItemStack()`, `isIgnoreNBT()`, `setIgnoreNBT()`, `getSelector()`, `setSelector()`.
        - `IScriptStateTriggerBlock`: `getSelector()`, `setSelector()`.
        - `IScriptTriggerBlock`: `getFrequency()`, `setFrequency()`, `getType()`, `copy()`.
        - `IScriptFile`: `resolveSafe()`, `isInside()`, `exists()`, `getSize()`, `getLastModified()`, `getParent()`, `readOr()`, `readLines()`, `writeLines()`, `readBytes()`, `writeBytes()`, `list()`.
        - `IScriptMath`: `clamp()`, `lerp()`, `map()`, `mod()`, `round()`, `randomInt()`.
        - `IScriptVoiceChat`: `getTalkingPlayers()`, `getGroupByName()`.
        - `IScriptVoiceChatPlayer`: `isTalking()`, `isWhispering()`, `isDisconnected()`.
        - `UIGraphicsComponent`: `markGraphicsChanged()`.
    - Новые интерфейсы и классы (клиентское API):
        - `IClientCamera`, `IClientCameraShake`, `IClientHotkey`, `IScriptHud`, `IScriptHudBar`, `IScriptHudElement`, `IScriptHudIcon`, `IScriptHudImage`, `IScriptHudItem`, `IScriptHudText`, `IScriptSound`, `IScriptStatusEffect`, `IScriptTask`, `IScriptWorldOverlay`, `IScriptWorldShape`, `UIComponentRegistry`, `UIImageComponent`, `UIKeybindComponent`, `UIProgressBarComponent`, `UISliderComponent`.
    - Клиентское API:
        - `IScriptClient`: `getLocalStates()`, `getGlobalStates()`, `flushStates()`, `isStatesLoaded()`, `createHud()`, `getHud()`, `removeHud()`, `clearHuds()`, `getWorldOverlay()`, `playSound()`, `playSoundAt()`, `schedule()`, `scheduleRepeating()`, `isKeyDown()`, `isMouseButtonDown()`, `registerHotkey()`, `unregisterHotkey()`, `getHotkeys()`, `getHUDIds()`, `isHUDShown()`, `closeClientHUDs()`, `openUI()`.
        - `IScriptEntity`: `getMorph()`, `setMorph()`, `getSkin()`, `isUsingItem()`, `getUseItem()`, `getUseTicks()`, `getAbsorption()`, `getMaxAir()`, `getEffects()`.
        - `IScriptEvent`: `scheduleScript()`.
        - `IScriptFactory`: `getKeyCode()`, `getKeyName()`.
        - `IScriptPlayer`: `getCursorItem()`, `getCooldown()`, `getAttackCooldown()`, `isFallFlying()`, `isSwimming()`, `getXpProgress()`, `getTotalXp()`, `sendTitle()`, `sendActionBar()`, `clearTitle()`, `showToast()`, `getPerspectiveValue()`, `getClipboardValue()`, `getSettingValue()`, `setSettingValue()`, `getSettingKeys()`, `saveSettings()`, `getResolutionVector()`, `getMousePositionNow()`.
        - `IScriptWorld`: `spawnParticle()`, `spawnParticles()`, `spawnBlockParticles()`, `spawnItemParticles()`, `spawnDustParticles()`.
        - `ScriptBox`: `getCenter()`, `getSize()`, `expand()`, `getBlocksPositions()`.
        - `ScriptVector`: `set()`, `floor()`, `blockPos()`, `distanceSquaredTo()`, `horizontalDistanceTo()`, `hashCode()`.
        - `IScriptInventory`: `insert()`, `addStack()`, `count()`, `getStackCount()`, `has()`, `contains()`, `hasItem()`, `find()`, `remove()`, `removeFromSlot()`, `removeItem()`, `swapSlots()`, `swap()`, `getStacks()`, `setStacks()`, `transferTo()`, `setSlot()`, `clearSlot()`, `getSize()`.
        - `IScriptItem`: `getCustomId()`, `isBlockItem()`, `getMaxCount()`, `getMaxDamage()`, `isDamageable()`, `createStack()`, `getTranslationKey()`, `getTags()`, `isInTag()`.
        - `IScriptItemStack`: `getOrCreateData()`, `clearData()`, `getDamage()`, `setDamage()`, `getMaxDamage()`, `isDamageable()`, `setLoreList()`, `hasLore()`, `getEnchantmentLevel()`, `hasEnchantment()`, `getEnchantments()`, `getEnchantmentIds()`, `addEnchantment()`, `setEnchantments()`, `removeEnchantment()`, `getCustomModelData()`, `setCustomModelData()`, `clearCustomModelData()`, `getCustomItemId()`, `getItemStates()`, `hasItemState()`, `resetItemState()`.
        - `IMappetLogger`: `error()`, `warning()`, `info()`, `debug()`, `log()`, `setLevel()`, `getLevel()`, `getFile()`, `getLogFile()`.
        - `IMappetStates`: `setArr()`, `getArr()`, `isArray()`, `setObj()`, `getObj()`, `isObject()`, `setBoolean()`, `getBoolean()`, `isBoolean()`, `set()`, `get()`, `getType()`, `getOr()`, `setIfAbsent()`, `toggle()`, `arrLength()`, `push()`, `pop()`, `unshift()`, `shift()`, `removeAt()`, `insertAt()`, `arrContains()`, `arrIndexOf()`, `arrAddAll()`, `arrSet()`, `arrGet()`, `objHas()`, `objGet()`, `objSet()`, `objRemove()`, `objKeys()`, `objSize()`, `objMerge()`, `hasPath()`, `getPath()`, `setPath()`, `removePath()`, `getFactionScore()`, `setFactionScore()`, `addFactionScore()`, `hasFaction()`, `clearFactionScore()`, `getFactions()`, `clearAllFactionScores()`, `getFactionNames()`, `size()`, `isEmpty()`, `getAll()`, `setAll()`, `mergeAll()`, `copy()`, `rename()`, `keysMasked()`, `toNBT()`, `fromNBT()`, `toJson()`, `fromJson()`, `beginBatch()`, `endBatch()`, `runBatch()`.
        - `IMappetUIBuilder`: `progressBar()`, `slider()`, `keybind()`, `image()`, `handler()`, `end()`, `remove()`, `clear()`, `getChildren()`.
        - `IMappetUIContext`: `getDataJS()`, `getValue()`, `setValue()`, `has()`, `getIds()`, `resetData()`, `isOpen()`, `close()`.
        - `INBT`: `getType()`, `isNumber()`, `isString()`, `toJS()`, `toJson()`.
        - `INBTCompound`: `getType()`, `has()`, `getByteArray()`, `setByteArray()`, `getIntArray()`, `setIntArray()`, `getLongArray()`, `setLongArray()`, `getOrCreateCompound()`, `getOrCreateList()`, `clear()`, `merge()`, `mergeDeep()`, `removeIfPresent()`.
        - `INBTList`: `addAll()`, `clear()`, `insert()`, `contains()`, `indexOf()`, `get()`, `getValue()`, `addValue()`.
        - `IScriptFile`: `resolveSafe()`, `isInside()`, `exists()`, `getSize()`, `getLastModified()`, `getParent()`, `readOr()`, `readLines()`, `writeLines()`, `readBytes()`, `writeBytes()`, `list()`.
        - `IScriptMath`: `clamp()`, `lerp()`, `map()`, `mod()`, `round()`, `randomInt()`.
        - `UIGraphicsComponent`: `markGraphicsChanged()`.
    - Изменённые сигнатуры:
        - `IScriptEntity.executeCommand()` и `IScriptPlayer.executeCommand()` теперь возвращают `int` — количество выполненных команд.
        - `IScriptEntity.damage()`, `damageAs()` и `applyPotion()` теперь возвращают `boolean` — применилось ли действие.
        - `IScriptPlayer` и `IScriptEntity` получили перегрузки команд и планировщика с аргументами, а также методы рейкаста с параметрами сущностей и жидкостей.

- Исправления:
    - Состояния:
        - Прибавление значения к состоянию теперь передаёт в событие изменения новое значение.
        - Массивы и объекты состояний сохраняются после перезапуска; вложенные данные не изменяются при чтении из скрипта без сохранения.
        - Отмена состояний по маске работает со специальными символами и сообщает об удалении каждого состояния.
        - Список ключей состояний из скрипта больше не позволяет изменить состояния напрямую.
        - `setString(id, null)` сбрасывает состояние.
    - NBT:
        - Списки NBT объединяются корректно, включая пустые и числовые списки разных типов.
        - `dumpJSON()` возвращает корректный JSON с экранированием.
        - `createCompoundFromJS()` и `toNBT()` поддерживают вложенные NBT, Map/List и числа разных типов.
        - `toArray()` возвращает значения списка, а `setCompound()` принимает любую реализацию NBT-компаунда.
        - `INBTCompound.get()` теперь возвращает массивы байтов, целых и длинных чисел, а не `null`.
    - Условия и триггеры:
        - Блоки-выражения учитывают переменные текущего события, а смена выражения или режима из скрипта применяется сразу.
        - Значение по умолчанию условия сохраняется после перезапуска.
        - Триггер состояния применяет логические значения; копирование триггера с неизвестным блоком не падает.
    - Мир и сущности:
        - Установка блока из скрипта обновляет соседние блоки: песок падает, редстоун и поршни срабатывают.
        - `setRaining(true)` больше не включает грозу; звуки и частицы из мира слышат и видят только игроки этого мира; параметрические частицы не вызывают ошибку.
        - Координаты блоков, биомов и освещения из векторов округляются вниз.
        - Заполнение блоками с данными блок-сущностей, клонирование и копирование построек больше не падают и корректно работают при перекрытии областей.
        - NPC спавнится с состоянием `default`, если указанное состояние не найдено; изменение скорости, здоровья, дальности, поведения и урона NPC из скрипта сразу применяется к ИИ.
        - Включение и выключение ИИ больше не вызывает ошибку на игроках и других не-мобах.
        - Движение к точке доходит до цели и возвращает ИИ прежнее состояние; наблюдение и повторяющиеся команды не создают дубликаты и корректно очищаются.
        - Исправлены возврат `setLeashHolder()`, проверка `isDead()`, экипировка и чтение брони.
        - `getGameRule()` для неизвестного правила возвращает `null`; `setGameRule()` принимает целые числа из состояний.
    - Предметы и инвентарь:
        - `getData()`, `addLore()`, `setLore()`, `addCanPlaceOnBlock()`, `setUnbreakable()`, `isUnbreakable()` и очистка зачарований работают на предметах без NBT и с современным форматом зачарований.
        - Количество предметов не превышает максимальный размер стака; `setMeta()` не портит неповреждаемые предметы; состояния собственных предметов принимают числовые значения.
        - `getStack()` возвращает копию и не падает при неверном слоте; `setStack()` не связывает предмет со слотом.
        - `getFacing()` и `setFacing()` работают с блоками, у которых направление хранится в другом свойстве.
    - Игрок и клиент:
        - `isEat()` и `isDrink()` определяют еду и напитки, включая молоко, мёд и зелья; кулдауны не падают на пустом предмете или слоте.
        - `sendRaw()` формирует корректный текстовый компонент.
        - Контекст UI очищается после обработки, а колбэк контекстного меню срабатывает вместе с колбэком компонента.
        - Состояние камеры, тряски, HUD, рук и отложенных задач сбрасывается при выходе из мира и смене сервера; `reset()` полностью сбрасывает камеру, тряску и руку.
        - Запланированные анимации камеры, HUD и рук больше не теряют первый кадр; неизвестная интерполяция не вызывает ошибку.
        - `getRotations()` для камеры, HUD и рук теперь возвращает те же углы, что были заданы через `setRotations()`.
        - `Graphic.anchor(anchor)` применяет отступ по обеим осям; `getPlayers()` на клиенте возвращает игроков как игроков.
    - Скрипты и файлы:
        - Файловые пути из скрипта не могут выйти за пределы папки мира или игры; `list()` на файле возвращает пустой список; `getWorldDir()` на клиенте выдаёт понятную ошибку.
        - `factorial()`, `gcd()` и `lcm()` корректно обрабатывают краевые значения; нулевой вектор при нормализации и `getAngle()` не дают NaN без причины; `ScriptBox.getBlocksPositions()` корректно обходит дробные границы.
        - `isPointInBounds()` принимает `ScriptVector`; `getGlobalTrigger()` для неизвестного типа возвращает `null`; ошибка в селекторе сущностей пишется в лог.
        - `getValues()` возвращает копию, а `c.send()` не падает без сервера.
        - `loadFromFile()` для отсутствующей схемы не ломает последующие операции.

## Версия 1.4.2.2

Доработки текстурного блока, моделей собственных блоков и редактора скриптов после версии 1.4.2.1.

### Полный список изменений:

- Новые возможности:
    - В текстурном блоке вкладка хитбокса теперь как у собственного блока: список коробок, вычитание и расчёт по модели.
- Изменения в API:
    - Серверное API:
        - `IScriptBlockState.getFacing()` - направление блока или `null`, если его нет.
        - `IScriptBlockState.setFacing(String facing)` - копия состояния блока с указанным направлением.
    - Клиентское API:
        - `IScriptBlockState.getFacing()` - направление блока или `null`, если его нет.
        - `IScriptBlockState.setFacing(String facing)` - копия состояния блока с указанным направлением.
- Производительность:
    - Текстурные блоки с OBJ- и geo-моделями теперь отрисовываются быстрее при большом количестве.
- Исправления:
    - Модель текстурного блока теперь поворачивается при установке по выбранному режиму и вращается вокруг центра блока на всех формах.
    - Текстуры моделей из папок с заглавными буквами теперь отображаются правильно.
    - Команды WorldEdit больше не падают с ошибкой после изменения свойств собственного блока.
    - Модели из OBJ и geo теперь сохраняют свой размер и положение: большие модели не уменьшаются, не смещаются вбок и по высоте, а обычные блочные модели не сдвигаются на полблока.
    - Большие модели и модели, не заполняющие блок, больше не темнеют изнутри.
    - Блок с собственным хитбоксом или неполной моделью больше не превращает траву под собой в землю.
    - В скриптах `world.getBlock(...)` в событии «При установке блока» теперь возвращает состояние устанавливаемого блока.
    - В редакторе скриптов подсказки показывают метод под курсором и правильную перегрузку по числу аргументов, а автодополнение выделяет этот метод.

## Версия 1.4.2.1

Исправления и доработки после выхода версии 1.4.2.

### Полный список изменений:

- Новые возможности:
    - В редакторах собственных блоков, предметов, инструментов, брони и текстурного блока можно выбирать модели из Blockbuster и Chameleon, OBJ-модели и обычные JSON-модели.
- Исправления:
    - У собственных блоков из дёрна и других блоков Minecraft исправлены серые частицы и цвет предмета.

## Версия 1.4.2

Конструктор собственных блоков, предметов, инструментов, брони и рецептов, творческие вкладки и обновлённый редактор текстурного блока.

### Полный список изменений:

- Новые возможности:
    - В главной панели Mappet появились разделы «Блоки», «Предметы», «Творческие вкладки», «Рецепты», «Инструменты» и «Броня».
    - Контент хранится в `config/mappet` и применяется без перезапуска. Новые элементы появляются сразу, а изменения блоков обновляют поставленные блоки на месте и сохраняются автоматически.
    - В настройках Mappet («ID контента» → «ID для блоков и предметов») можно задать свой namespace. В одиночной игре он применяется сразу, сохранённые ID переводятся автоматически. На сервере значение должно совпадать у сервера и клиентов.
    - Творческая вкладка задаёт название и иконку из любого блока или предмета. Элементы можно добавлять в несколько вкладок, включая ванильные.
    - Выбор текстур и предметов открывается в отдельном окне с папками, превью и поиском.
    - Редактор блока: 3D-предпросмотр, текстуры и JSON-модели, выбор основы, свойства, состояния, хитбоксы, блоковая сущность с инвентарём и 15 событий. Основы работают по ванильным правилам, а хитбокс можно рассчитать по модели.
    - Редактор предмета: свойства, еда, состояния, события и расширенные свойства — инвентарь, пластинка, дальний бой, топливо, компост и раздатчик. Доступны модели «Обычный предмет», «Инструмент в руке» и JSON-модели.
    - Значения свойств блоков и предметов доступны в событиях как `state_<имя>`.
    - В разделе «Инструменты» — отдельный редактор с типами, свойствами, ремонтом, щитом, эффективными блоками и событиями. В разделе «Броня» один элемент создаёт комплект из четырёх частей; старые одиночные элементы работают.
    - В разделе «Рецепты» — верстак, плавка, обжиг, копчение, камнерез и кузнечное дело. Сетка и результат как в верстаке, для остальных типов компактная раскладка.
    - Текстурный блок получил полноэкранный редактор, хитбокс, коллизию и 5 событий и возвращён в творческую вкладку Mappet. Добавлены копирование блока целиком и режимы поворота.
    - Во всех редакторах кнопки событий подписаны «Редактировать действия» и показывают число действий и доступные переменные.
- Изменения в API:
    - Серверное API:
        - `IScriptEvent.isCanceled()` — проверка, отменено ли событие.
        - `IScriptEvent.getCancelReason()` — причина отмены, переданная в `cancel(String reason)`, или `null`.
        - `IScriptEvent.getBlockPos()` — целые координаты блока события.
        - `IScriptEvent.getBlockState()` — состояние блока в позиции события.
        - `IScriptEvent.getEntity()` — сущность события: игрок, моб, снаряд или источник взрыва.
        - `IScriptEvent.getProjectile()` — снаряд в событии попадания снаряда.
        - `IScriptEvent.getNeighborBlockPos()` — позиция изменившегося соседнего блока.
        - `IScriptEvent.getNeighborBlock()` — ID изменившегося соседнего блока.
        - `IScriptBlockState.withState()` — копия состояния блока с изменённым свойством по имени.
        - `IScriptBlockState.withStates()` — копия состояния блока с несколькими изменёнными свойствами.
        - `IScriptBlockState.getState()` — значение свойства состояния блока по имени.
        - `IScriptBlockState.getStates()` — все свойства состояния блока.
        - `IScriptBlockState.hasState()` — проверка значения свойства состояния блока.
        - `IScriptBlockState.isSameState()` — сравнение блоков по выбранным свойствам, а не по индексу состояния.
        - `IScriptBlockState.getCustomId()` — ID кастомного блока из редактора или `null` для обычных блоков.
        - `IScriptBlockState.getForm()` — форма блока (`full`, `stairs`, `slab`, `door` и т.д.).
        - `IScriptFactory.createBlockState(String)` — свойства можно указать в скобках после ID блока.
        - `IScriptWorld.setBlock(String, ...)` — установка блока по ID, в том числе со свойствами в скобках.
        - `IScriptTileEntity.hasInventory()` — есть ли у блоковой сущности инвентарь.
        - `IScriptTileEntity.getInventory()` — инвентарь блоковой сущности, включая кастомные блоки с инвентарём.
        - `IScriptItemStack.getItemState()` — значение пользовательского свойства состояния предмета.
        - `IScriptItemStack.setItemState()` — установка значения пользовательского свойства состояния предмета.
    - Клиентское API:
        - `IScriptBlockState.withState()` — копия состояния блока с изменённым свойством по имени.
        - `IScriptBlockState.withStates()` — копия состояния блока с несколькими изменёнными свойствами.
        - `IScriptBlockState.getState()` — значение свойства состояния блока по имени.
        - `IScriptBlockState.getStates()` — все свойства состояния блока.
        - `IScriptBlockState.hasState()` — проверка значения свойства состояния блока.
        - `IScriptBlockState.isSameState()` — сравнение блоков по выбранным свойствам.
        - `IScriptBlockState.getCustomId()` — ID кастомного блока из редактора или `null` для обычных блоков.
        - `IScriptBlockState.getForm()` — форма блока (`full`, `stairs`, `slab`, `door` и т.д.).
        - `IScriptWorld.createBlockState(String)` — создание состояния блока по ID со свойствами в скобках.
        - `IScriptWorld.setBlock(String, ...)` — установка блока по ID, в том числе со свойствами в скобках.
        - `IScriptEvent.isCanceled()` — проверка, отменено ли событие.
        - `IScriptEvent.getCancelReason()` — причина отмены, переданная в `cancel(String reason)`, или `null`.
        - `MappetClientIntegration.runClientTriggerResult()` — запуск клиентского триггера с возвратом отмены и её причины.
        - `ClientTriggerResult.isCanceled()` — был ли клиентский триггер отменён.
        - `ClientTriggerResult.getCancelReason()` — причина отмены клиентского триггера или `null`.
- Производительность:
    - Постройки из текстурных блоков и блоки со сложными хитбоксами меньше нагружают клиент.
- Исправления:
    - Причина отмены `cancel(String reason)` сохраняется при запуске скрипта и возвращается клиентским триггерам.
    - Отредактированный клиентский скрипт при ручном запуске сразу выполняется с новым кодом.
    - Отключённые элементы ванильного HUD теперь полностью скрываются.
    - Своя текстура текстурного блока освещается и стыкуется с соседними блоками. Исправлены частицы и лишний звук при разрушении в креативе, обновление после смены ресурспака и сохранение текстуры после перезахода.
    - Значок двери текстурного блока в хотбаре отцентрирован.
- Документация:
    - В документации уточнён `IScriptBlockState.getMeta()` и перечислены доступные имена HUD для `getMinecraftHUD()`.
- Прочее:
    - Инструмент НПС и главная панель Mappet теперь доступны только операторам; настройки доступа для оператора и креатива удалены.

## Версия 1.4.1

Формы и текстуры текстурного блока, интеграция с Simple Voice Chat, точки расширения для других модов и обязательный Indium на клиенте.

### Полный список изменений:

- Новые возможности:
    - У текстурного блока появились формы: блок, плита, ступени, забор, калитка, ограда, цепь, железные прутья, люк, нажимная плита, кнопка и дверь. Дверь занимает два блока и текстурируется по половинам; значок в хотбаре отображается ровно.
    - В редакторе можно выбрать текстуру из ресурсов, Blockbuster или Chameleon, звук блока, запрет открывания и поворот по взгляду. При открытии инструментом сразу выбирается нажатая грань.
    - Редактор текстурного блока оформлен в общем стиле: 3D-предпросмотр с сеткой, выбор формы и граней, кнопки «Текстура...», «Очистить», «Применить» и «Ко всем граням». Предпросмотр масштабируется колесом мыши.
    - Грань можно очистить, а частицы неполных форм появляются в пределах формы и используют текстуру грани.
- Новые глобальные события:
    - Серверные события:
        - Игрок: подключился к голосовому чату
        - Игрок: отключился от голосового чата
        - Игрок: включил/выключил голосовой чат
        - Игрок: начал говорить
        - Игрок: закончил говорить
        - Игрок: во время разговора
        - Группа: создана
        - Группа: игрок вошёл в группу
        - Группа: игрок вышел из группы
        - Группа: удалена
    - Клиентские события:
        - Клиент: подключение к голосовому чату
        - Клиент: вкл/выкл голосового чата
        - Клиент: вкл/выкл микрофона
        - Игрок: начал говорить
        - Игрок: закончил говорить
        - Игрок: во время разговора
- Изменения в API:
    - Серверное API:
        - `IScriptEvent.cancel(String reason)` — отмена события с причиной; причина сохраняется в контексте события.
        - `DataContext.getCancelReason()` — причина отмены, переданная в `cancel(String reason)`, или `null`, если причина не указана.
        - `IScriptServer.getVoiceChat()` — менеджер Simple Voice Chat на сервере.
        - `IScriptPlayer.getVoiceChat()` — состояние и управление голосовым чатом игрока.
        - `IScriptVoiceChat.isAvailable()` — проверка доступности Simple Voice Chat на сервере.
        - `IScriptVoiceChat.getPlayer()` — управление голосовым чатом указанного игрока.
        - `IScriptVoiceChat.getPlayers()` — управление голосовым чатом всех игроков онлайн.
        - `IScriptVoiceChat.getGroups()` — список существующих голосовых групп.
        - `IScriptVoiceChat.getGroup()` — голосовая группа по её UUID.
        - `IScriptVoiceChat.createGroup()` — создание временной или постоянной голосовой группы.
        - `IScriptVoiceChat.removeGroup()` — удаление постоянной голосовой группы без игроков.
        - `IScriptVoiceChatPlayer.getPlayer()` — игрок, к которому относится это управление голосовым чатом.
        - `IScriptVoiceChatPlayer.isAvailable()` — проверка доступности Simple Voice Chat на сервере.
        - `IScriptVoiceChatPlayer.isConnected()` — подключён ли игрок к голосовому чату.
        - `IScriptVoiceChatPlayer.isInstalled()` — установлен ли у игрока совместимый клиент Simple Voice Chat.
        - `IScriptVoiceChatPlayer.isDisabled()` — выключен ли голосовой чат в настройках игрока.
        - `IScriptVoiceChatPlayer.isMuted()` — заглушен ли микрофон игрока на сервере.
        - `IScriptVoiceChatPlayer.setMute()` — включение и выключение серверного мьюта микрофона игрока.
        - `IScriptVoiceChatPlayer.isInGroup()` — находится ли игрок в голосовой группе.
        - `IScriptVoiceChatPlayer.getGroup()` — текущая голосовая группа игрока.
        - `IScriptVoiceChatPlayer.joinGroup()` — вход игрока в голосовую группу.
        - `IScriptVoiceChatPlayer.leaveGroup()` — выход игрока из голосовой группы.
        - `IScriptVoiceChatPlayer.getVoiceDistance()` — текущая дальность слышимости игрока.
        - `IScriptVoiceChatPlayer.setVoiceDistance()` — установка дальности слышимости игрока.
        - `IScriptVoiceChatPlayer.resetVoiceDistance()` — сброс дальности слышимости к значению Simple Voice Chat.
        - `IScriptVoiceChatGroup.getId()` — UUID группы строкой.
        - `IScriptVoiceChatGroup.getName()` — название группы.
        - `IScriptVoiceChatGroup.getType()` — тип группы: `normal`, `open` или `isolated`.
        - `IScriptVoiceChatGroup.hasPassword()` — наличие пароля у группы.
        - `IScriptVoiceChatGroup.isPersistent()` — является ли группа постоянной.
        - `IScriptVoiceChatGroup.isHidden()` — скрыта ли группа из списка групп.
        - `IScriptVoiceChatGroup.getPlayers()` — игроки, находящиеся в группе.
        - `IScriptVoiceChatGroup.join()` — вход указанного игрока в группу.
        - `IScriptVoiceChatGroup.leave()` — выход указанного игрока из группы.
        - `IScriptVoiceChatGroup.remove()` — удаление группы.
    - Клиентское API:
        - `IScriptEvent.cancel(String reason)` — отмена события с причиной.
        - `IScriptClient.getVoiceChat()` — состояние голосового чата Simple Voice Chat на клиенте.
        - `IScriptPlayer.getVoiceChat()` — состояние голосового чата локального игрока.
        - `IScriptClientVoiceChat.isAvailable()` — проверка доступности Simple Voice Chat на клиенте.
        - `IScriptClientVoiceChat.isConnected()` — подключён ли клиент к голосовому серверу.
        - `IScriptClientVoiceChat.isDisabled()` — выключен ли голосовой чат у локального или указанного игрока.
        - `IScriptClientVoiceChat.isMuted()` — выключен ли микрофон локального игрока.
        - `IScriptClientVoiceChat.isTalking()` — говорит ли локальный или указанный игрок в данный момент.
        - `IScriptClientVoiceChat.isWhispering()` — шепчет ли локальный или указанный игрок в данный момент.
        - `IScriptClientVoiceChat.isPushToTalkKeyPressed()` — зажата ли клавиша push-to-talk.
        - `IScriptClientVoiceChat.isWhisperKeyPressed()` — зажата ли клавиша шёпота.
        - `IScriptClientVoiceChat.isInGroup()` — находится ли локальный игрок в голосовой группе.
        - `IScriptClientVoiceChat.getGroup()` — текущая голосовая группа локального игрока.
        - `IScriptClientVoiceChat.isDisconnected()` — отключён ли указанный игрок от голосового чата.
        - `IScriptClientVoiceChatGroup.getId()` — UUID группы строкой.
        - `IScriptClientVoiceChatGroup.getName()` — название группы.
        - `IScriptClientVoiceChatGroup.getType()` — тип группы: `normal`, `open` или `isolated`.
        - `IScriptClientVoiceChatGroup.hasPassword()` — наличие пароля у группы.
        - `IScriptClientVoiceChatGroup.isPersistent()` — является ли группа постоянной.
        - `IScriptClientVoiceChatGroup.isHidden()` — скрыта ли группа из списка групп.
- Производительность:
    - Миры с большим количеством текстурных блоков меньше нагружают клиент: снижены просадки FPS и фризы.
- Исправления:
    - Грани текстурного блока с цветом биома или состояния теперь отображаются в правильном цвете, а не серыми.
    - Звук шагов по текстурному блоку соответствует верхней грани и имеет ванильную громкость.
- Прочее:
    - Добавлены точки расширения для других модов: глобальные и клиентские события, действия, панели редактора и методы скриптового API.
    - Интеграция с Simple Voice Chat необязательна: без мода события и API скрыты, а `getVoiceChat()` возвращает `null`.
    - Indium (вместе с Sodium) обязателен на клиенте. На выделенном сервере они не нужны.

## Версия 1.4.0

Прозрачные текстуры текстурного блока, улучшения редактора скриптов и HUD, ускорение входа на сервер.

### Полный список изменений:

- Новые возможности:
    - В редакторе скриптов появились вкладки открытых скриптов, складывание блоков, форматирование, поиск и замена по `Ctrl+F`, а также 68 новых тем.
    - Редактор запоминает позицию, выделение и прокрутку каждого скрипта, показывает все ошибки разбора и подсказки при наведении. Выделенный текст можно обернуть кавычками, скобками или бэктиками.
    - В редакторе HUD появились «Глобальные параметры», «Следовать размеру GUI» и «Истекает» с глобальным переключением. Панели скрываются во время ввода, а блок настроек морфа переезжает на свободную сторону.
    - Разделы свойств NPC сворачиваются; панель файлов можно перенести слева направо.
    - Добавлены команды `/mp script server exec` и `/mp script client exec` и уведомление о новой версии мода в чате.
- Изменения в API:
    - Клиентское API:
        - Клиентским скриптам доступны публичные API Fabric, JOML, fastutil, Guava, Gson и безопасные классы JDK.
        - HUD-сцены из клиентской библиотеки показываются локально, без запросов к серверу.
        - HUD, UI, камера и ванильный HUD доступны через `c.getClient()`.
        - `IScriptClient.getCamera()` — настройка поворота камеры, тряски и привязки к сущности.
        - `IScriptClient.getMinecraftHUD()` — настройка отображения, положения и масштаба элементов HUD.
        - `IScriptClient.getArmRender()` — настройка отображения, положения и поворота руки.
        - `IScriptClient.resetAllMinecraftHUDs()` — сброс преобразований ванильного HUD.
        - `IScriptClient.setupHUD()` — отображение HUD-сцены из клиентской библиотеки.
        - `IScriptClient.changeHUDMorph()` — изменение морфа в локальной HUD-сцене.
        - `IScriptClient.closeHUD()` — закрытие локальной HUD-сцены.
        - `IScriptClient.closeAllHUD()` — закрытие всех локальных HUD-сцен.
        - `IScriptClient.openUI()` — открытие UI на клиенте.
        - `IScriptClient.closeUI()` — закрытие UI на клиенте.
        - `IScriptClient.getUIContext()` — получение контекста открытого UI на клиенте.
- Производительность:
    - Вход на сервер стал быстрее: клиентские скрипты компилируются в фоне. Изменения клиентских скриптов применяются без заметных фризов.
- Исправления:
    - Текстурный блок теперь корректно отображает текстуры с прозрачными участками и не оставляет дыр в соседних блоках.
    - События «Клиент: вход в мир», «Клиент: тик» и хоткеи больше не срабатывают до готовности скриптов.
    - Скрипты сохраняют черновики с незакрытыми кавычками и скобками; скрипты из папок дублируются в ту же папку, а «Дублировать» доступно у любого скрипта.
    - Свёрнутые блоки кода не разворачиваются при вводе; выделение на русской раскладке корректно оборачивается в скобки.
    - Ошибки во встроенных скриптах и вызов `c.send(null)` больше не крашат игру, а несовпадение версий показывает понятное сообщение.
    - Команды из клиентских хоткеев работают на прокси-серверах; хоткеи без «Переключения» срабатывают только при нажатии.
    - Кнопка запуска и F6 запускают выбранный серверный скрипт; ошибки клиентских скриптов в чате окрашиваются как серверные.
    - HUD'ы сохраняют расположение при изменении окна, полноэкранном режиме и на разных мониторах. Исправлено отображение редактора серверных скриптов и панели NPC.
    - Событие «Блок: сломан игроком» передаёт NBT блока в `c.getValue("nbt")`.
- Документация:
    - Открытая страница и прокрутка документации сохраняются; серверная и клиентская документация разделены.
- Прочее:
    - Режим «Не уникальный» удалён: все скрипты работают как уникальные.
    - Серверные скрипты хранятся в `mappet/scripts_server`, клиентские — в `mappet/scripts_client`. Скрипты хранятся только в `.js`, старые форматы больше не мигрируются.
    - Встроенная REPL-консоль удалена; у HUD-морфов остался только 3D-режим.
    - Blockbuster обновлён до 2.7.3-1.20.1.

### Требования

- Minecraft 1.20.1
- Fabric Loader 0.16.14+
- Fabric API 0.92.6+
- Blockbuster 2.7.3-1.20.1+

## Версия 1.3.1

Переработанный редактор текстурного блока, совместимость с Sodium без Indium, безопасная работа со скриптами и исправления синхронизации.

### Полный список изменений:

- Новые возможности:
    - Редактор текстурного блока переработан: 2D-развёртка всех шести граней, компактный выбор блока и стороны и кнопка «Применить».
    - Редактор скриптов применяет изменения после выхода из поля, не сохраняет некомпилируемый код и не теряет автодополнение. Повторяющиеся сообщения лога объединяются со счётчиком.
- Исправления:
    - Применённые текстуры текстурного блока синхронизируются с другими игроками и работают на клиентах с Sodium без Indium.
    - Частицы текстурного блока используют текстуру граней, а ошибки скриптов больше не отключают клиентов.

## Версия 1.3.0

Обновление скриптового движка, глобальных событий и API.

### Полный список изменений:

- Новые возможности:
    - Скриптовый движок обновлён до Nashorn 15.7 с поддержкой ES6-синтаксиса.
    - Импорты можно указывать по несколько в одной строке, включая минифицированные скрипты. Циклические импорты работают корректно.
- Новые глобальные события:
    - Серверные события игрока:
        - Игрок: при тике
        - Игрок: при смене измерения
        - Игрок: при сне
        - Игрок: при пробуждении
        - Игрок: начинает использовать предмет
        - Игрок: прекращает использовать предмет
        - Игрок: заканчивает использовать предмет
        - Игрок: убивает сущность
        - Игрок: при смене уровня опыта
        - Игрок: при изменении еды
        - Игрок: при открытии GUI
        - Игрок: при закрытии GUI
        - Игрок: при изменении здоровья
        - Игрок: при изменении опыта
        - Игрок: смена слота хотбара
        - Игрок: смена предмета в руках
        - Игрок: состояние приседания
        - Игрок: состояние бега
        - Игрок: полёт на элитрах
        - Игрок: состояние плавания
        - Игрок: посадка или слезание с сущности
        - Игрок: поломка предмета
        - Игрок: попадание снаряда
        - Игрок: получение достижения
        - Игрок: крафт предмета
        - Игрок: получение предмета из печи
        - Игрок: зачарование предмета
        - Игрок: использование наковальни
        - Игрок: рыбалка
        - Игрок: приручение сущности
        - Игрок: разведение сущностей
        - Игрок: стрижка сущности
        - Игрок: при выполнении команды
    - Серверные события мира:
        - Мир: при загрузке
        - Мир: при выгрузке
    - Серверные события блоков:
        - Блок: разрушен взрывом
        - Блок: сгорел
        - Блок: рост
        - Блок: движение поршня
        - Блок: изменение редстоуна
        - Блок: изменение инвентаря
    - Серверные события сущностей и сервера:
        - Сущность: при смене измерения
        - Сущность: села на другую
        - Сущность: слезла
        - Сервер: при остановке
    - Клиентские события:
        - Клиент: при открытии GUI
        - Клиент: при закрытии GUI
        - Игрок: получает урон
        - Игрок: состояние приседания
        - Игрок: состояние бега
        - Игрок: смена слота хотбара
        - Игрок: садится или слезает с сущности
        - Игрок: состояние сна
        - Игрок: использование предмета
        - Игрок: изменение здоровья
        - Игрок: изменение голода
        - Игрок: изменение опыта
        - Игрок: полёт на элитрах
        - Игрок: состояние плавания
        - Игрок: посадка или слезание с сущности
        - Клиент: при открытии контейнера
        - Клиент: при закрытии контейнера
        - Клиент: удар по блоку
        - Клиент: подбор предмета
- Изменения в API:
    - Серверное API:
        - В событиях сущностей убраны дублирующие переменные `entity`, `entity_name` и `entity_type` — используйте `getSubject()` для субъекта и `getObject()` для объекта.
    - Клиентское API:
        - `IScriptPlayer` теперь наследует `IScriptEntity` и получает все локальные методы сущности.
        - `IScriptWorld.getBlock()` теперь возвращает `IScriptBlockState`.
        - `IScriptPlayer.getInventory()` возвращает `IScriptInventory`.
        - `IScriptBlockState.getMinecraftBlockState()` — исходное состояние блока Minecraft.
        - `IScriptBlockState.getBlockId()` — ID блока, например `minecraft:stone`.
        - `IScriptBlockState.getMeta()` — индекс состояния блока.
        - `IScriptBlockState.isSame(state)` — точное совпадение двух состояний блока.
        - `IScriptBlockState.isSameBlock(state)` — совпадение блока без учёта состояния.
        - `IScriptBlockState.isOpaque()` — является ли блок непрозрачным.
        - `IScriptBlockState.hasCollision(world, x, y, z)` — есть ли у блока коллизия в мире.
        - `IScriptBlockState.isAir()` — является ли блок воздухом.
        - `IScriptClient.getServerAddress()` — адрес сервера или пустая строка в одиночной игре.
        - `IScriptClient.isSingleplayer()` — признак одиночной игры.
        - `IScriptClient.getPlayerCount()` — число игроков в списке Tab.
        - `IScriptEntity.getMinecraftEntity()` — исходная сущность Minecraft.
        - `IScriptEntity.getWorld()` — мир, в котором находится сущность.
        - `IScriptEntity.getUniqueId()` — UUID сущности строкой.
        - `IScriptEntity.getName()` — отображаемое имя сущности.
        - `IScriptEntity.getEntityId()` — ID типа сущности, например `minecraft:zombie`.
        - `IScriptEntity.getPosition()` — позиция сущности.
        - `IScriptEntity.setPosition(x, y, z)` — локально перемещает сущность.
        - `IScriptEntity.getMotion()` — скорость сущности.
        - `IScriptEntity.setMotion(x, y, z)` — локально меняет скорость сущности.
        - `IScriptEntity.getRotations()` — наклон, поворот и поворот головы.
        - `IScriptEntity.setRotations(pitch, yaw, yawHead)` — локально меняет поворот сущности.
        - `IScriptEntity.getPitch()` — наклон сущности.
        - `IScriptEntity.getYaw()` — поворот сущности.
        - `IScriptEntity.getYawHead()` — поворот головы сущности.
        - `IScriptEntity.getLook()` — направление взгляда сущности.
        - `IScriptEntity.getEyeHeight()` — высота глаз сущности.
        - `IScriptEntity.getWidth()` — ширина хитбокса сущности.
        - `IScriptEntity.getHeight()` — высота хитбокса сущности.
        - `IScriptEntity.getHp()` — здоровье живой сущности.
        - `IScriptEntity.getMaxHp()` — максимальное здоровье живой сущности.
        - `IScriptEntity.isAlive()` — жива ли сущность.
        - `IScriptEntity.isDead()` — мертва ли сущность.
        - `IScriptEntity.isLivingBase()` — является ли сущность живой.
        - `IScriptEntity.isPlayer()` — является ли сущность игроком.
        - `IScriptEntity.isItem()` — является ли сущность предметом.
        - `IScriptEntity.isSneaking()` — приседает ли сущность.
        - `IScriptEntity.isSprinting()` — бежит ли сущность.
        - `IScriptEntity.isOnGround()` — стоит ли сущность на земле.
        - `IScriptEntity.isInWater()` — находится ли сущность в воде.
        - `IScriptEntity.isInLava()` — находится ли сущность в лаве.
        - `IScriptEntity.isBurning()` — горит ли сущность.
        - `IScriptEntity.isChild()` — является ли сущность детёнышем.
        - `IScriptEntity.isGlowing()` — светится ли сущность.
        - `IScriptEntity.isSilent()` — издаёт ли сущность звуки.
        - `IScriptEntity.getAge()` — возраст сущности в тиках.
        - `IScriptEntity.getDimension()` — ID измерения сущности.
        - `IScriptEntity.getBoundingBox()` — хитбокс сущности.
        - `IScriptEntity.rayTrace(maxDistance)` — трассировка с учётом сущностей.
        - `IScriptEntity.rayTraceBlock(maxDistance)` — трассировка только по блокам.
        - `IScriptEntity.getTarget()` — текущая цель атаки или `null`.
        - `IScriptEntity.setTarget(entity)` — локально задаёт цель атаки.
        - `IScriptEntity.mount(entity)` — локально садит сущность на другую.
        - `IScriptEntity.dismount()` — локально слезает с транспорта.
        - `IScriptEntity.getCombinedLight()` — общий уровень света на уровне глаз.
        - `IScriptEntity.getFallDistance()` — высота падения сущности.
        - `IScriptEntity.setFallDistance(distance)` — локально задаёт высоту падения.
        - `IScriptEntity.isAttackable()` — можно ли атаковать сущность.
        - `IScriptEntity.isUndead()` — является ли сущность нежитью.
        - `IScriptEntity.isWalking()` — идёт ли сущность.
        - `IScriptEntity.getFacing()` — направление сущности по горизонтали.
        - `IScriptEntity.isAIEnabled()` — включён ли AI сущности.
        - `IScriptEntity.setAIEnabled(enabled)` — локально включает или выключает AI.
        - `IScriptEntity.getAIMoveSpeed()` — скорость движения AI.
        - `IScriptEntity.setAIMoveSpeed(speed)` — локально задаёт скорость движения AI.
        - `IScriptEntity.getNoClip()` — включён ли режим noclip.
        - `IScriptEntity.setNoClip(clip)` — локально меняет режим noclip.
        - `IScriptEntity.swingArm(arm)` — взмахивает рукой.
        - `IScriptEntity.setMainItem(stack)` — локально задаёт предмет в основной руке.
        - `IScriptEntity.setOffItem(stack)` — локально задаёт предмет во второй руке.
        - `IScriptEntity.getMainItem()` — предмет в основной руке.
        - `IScriptEntity.getOffItem()` — предмет во второй руке.
        - `IScriptEntity.getHelmet()` — шлем сущности.
        - `IScriptEntity.getChestplate()` — нагрудник сущности.
        - `IScriptEntity.getLeggings()` — штаны сущности.
        - `IScriptEntity.getBoots()` — ботинки сущности.
        - `IScriptEntity.getMount()` — транспорт сущности или `null`.
        - `IScriptEntity.getPassengers()` — пассажиры сущности.
        - `IScriptEntity.distanceTo(entity)` — расстояние до другой сущности.
        - `IScriptEntity.isInArea(x1, y1, z1, x2, y2, z2)` — пересекает ли сущность заданную область.
        - `IScriptEntity.setSneaking(sneaking)` — локально меняет состояние приседания.
        - `IScriptEntity.setSprinting(sprinting)` — локально меняет состояние бега.
        - `IScriptEntity.setInvisible(invisible)` — локально меняет невидимость.
        - `IScriptEntity.setGlowing(glowing)` — локально меняет свечение.
        - `IScriptEntity.setSilent(silent)` — локально меняет беззвучность.
        - `IScriptEntity.setBurning(seconds)` — локально поджигает сущность.
        - `IScriptEvent.getSubject()` — локальная сущность-субъект события.
        - `IScriptEvent.getObject()` — локальная сущность-объект события.
        - `IScriptEvent.cancel()` — отменяет событие, если отмена поддерживается.
        - «Клиент: удар по блоку» — отмена предотвращает удар по блоку.
        - `IScriptInventory.getMinecraftInventory()` — исходный инвентарь Minecraft.
        - `IScriptInventory.isEmpty()` — пуст ли инвентарь.
        - `IScriptInventory.size()` — число слотов инвентаря.
        - `IScriptInventory.getStack(index)` — предмет в слоте.
        - `IScriptInventory.removeStack(index)` — удаляет предмет из слота.
        - `IScriptInventory.setStack(index, stack)` — заменяет предмет в слоте.
        - `IScriptInventory.clear()` — очищает инвентарь.
        - `IScriptInventory.getName()` — название инвентаря.
        - `IScriptItemStack.getItemId()` переименован в `getItem()`.
        - `IScriptItemStack.getName()` переименован в `getDisplayName()`.
        - `IScriptItemStack.getDamage()` переименован в `getMeta()`.
        - `IScriptItemStack.getNBT()` переименован в `getData()`.
        - `IScriptItemStack.getMinecraftItemStack()` — исходный предмет Minecraft.
        - `IScriptItemStack.getItem()` — предмет стопки.
        - `IScriptItemStack.getDisplayName()` — отображаемое имя предмета.
        - `IScriptItemStack.getCount()` — количество предметов в стопке.
        - `IScriptItemStack.getMaxCount()` — максимальный размер стопки.
        - `IScriptItemStack.getMeta()` — метаданные предмета.
        - `IScriptItemStack.getMaxDamage()` — максимальная прочность предмета.
        - `IScriptItemStack.isEmpty()` — пуста ли стопка.
        - `IScriptItemStack.isDamageable()` — имеет ли предмет прочность.
        - `IScriptItemStack.isUnbreakable()` — является ли предмет неразрушаемым.
        - `IScriptItemStack.getRepairCost()` — стоимость ремонта предмета.
        - `IScriptItemStack.getData()` — NBT предмета.
        - `IScriptPlayer.getMinecraftPlayer()` — локальный игрок Minecraft.
        - `IScriptPlayer.getUniqueId()` — UUID игрока строкой.
        - `IScriptPlayer.getMount()` — транспорт игрока или `null`.
        - `IScriptPlayer.getHp()` — здоровье игрока.
        - `IScriptPlayer.getMaxHp()` — максимальное здоровье игрока.
        - `IScriptPlayer.getFoodLevel()` — уровень голода игрока.
        - `IScriptPlayer.getSaturation()` — насыщение игрока.
        - `IScriptPlayer.getXpLevel()` — уровень опыта игрока.
        - `IScriptPlayer.getXpPoints()` — общий опыт игрока.
        - `IScriptPlayer.getArmor()` — значение брони игрока.
        - `IScriptPlayer.getAir()` — оставшийся запас воздуха.
        - `IScriptPlayer.getHotbarIndex()` — выбранный слот хотбара от 0 до 8.
        - `IScriptPlayer.getInventory()` — инвентарь игрока.
        - `IScriptPlayer.getMainItem()` — предмет в основной руке.
        - `IScriptPlayer.getOffItem()` — предмет во второй руке.
        - `IScriptRayTrace.getMinecraftRayTraceResult()` — исходный результат трассировки.
        - `IScriptRayTrace.isMissed()` — промахнулась ли трассировка.
        - `IScriptRayTrace.isBlock()` — попала ли трассировка в блок.
        - `IScriptRayTrace.isEntity()` — попала ли трассировка в сущность.
        - `IScriptRayTrace.getEntity()` — сущность, в которую попала трассировка.
        - `IScriptRayTrace.getBlock()` — позиция блока, в который попала трассировка.
        - `IScriptRayTrace.getHitPosition()` — точка попадания трассировки.
        - `IScriptTileEntity.getMinecraftBlockEntity()` — исходная блок-сущность Minecraft.
        - `IScriptTileEntity.getId()` — ID типа блок-сущности.
        - `IScriptTileEntity.isInvalid()` — удалена ли блок-сущность.
        - `IScriptTileEntity.getData()` — NBT блок-сущности.
        - `IScriptTileEntity.setData(data)` — локально заменяет NBT блок-сущности.
        - `IScriptWorld.getMinecraftWorld()` — исходный клиентский мир.
        - `IScriptWorld.getBlock(x, y, z)` — состояние блока по координатам.
        - `IScriptWorld.getBlock(pos)` — состояние блока по вектору.
        - `IScriptWorld.setBlock(state, x, y, z)` — локально ставит блок по состоянию.
        - `IScriptWorld.setBlock(blockId, x, y, z)` — локально ставит блок по ID.
        - `IScriptWorld.removeBlock(x, y, z)` — локально удаляет блок.
        - `IScriptWorld.createBlockState(blockId)` — создаёт состояние блока по ID.
        - `IScriptWorld.createBlockState(blockId, meta)` — создаёт состояние блока по ID и мета.
        - `IScriptWorld.hasBlockEntity(x, y, z)` — есть ли блок-сущность по координатам.
        - `IScriptWorld.getBlockEntity(x, y, z)` — блок-сущность по координатам.
        - `IScriptWorld.getBiome(x, y, z)` — ID биома по координатам.
        - `IScriptWorld.getLight(x, y, z)` — общий уровень света по координатам.
        - `IScriptWorld.getDimensionKey()` — ключ измерения, например `minecraft:overworld`.
        - `IScriptWorld.isAir(x, y, z)` — является ли блок воздухом.
        - `IScriptWorld.getBlockLight(x, y, z)` — уровень блочного света.
        - `IScriptWorld.getSkyLight(x, y, z)` — уровень небесного света.
        - `IScriptWorld.getEntity(uuid)` — сущность по UUID или `null`.
        - `IScriptWorld.getEntityById(id)` — сущность по сетевому ID.
        - `IScriptWorld.getEntities()` — все сущности, известные клиенту.
        - `IScriptWorld.getPlayers()` — все известные клиенту игроки.
        - `IScriptWorld.getEntitiesInRadius(x, y, z, radius)` — сущности в заданном радиусе.
- Производительность:
    - Серверные скрипты вызываются быстрее, а сохранение и синхронизация с редактором больше не вызывают фризов.
    - Сцены HUD и синхронизация контента работают плавнее.
- Исправления:
    - Частые ошибки одного скрипта больше не засоряют лог.
    - «Блок: поставлен игроком» — отмена события синхронизирует инвентарь, предмет не пропадает.
    - «Игрок: при сообщении в чате» — отмена не отправляет сообщение.
    - «Игрок: при выбрасывании предмета» — отмена возвращает предмет.
    - «Игрок: смена слота хотбара» — отмена синхронизирует слот.
    - «Игрок: при смерти» — отмена оставляет 1 HP.
    - Клиентские скрипты больше не уходят в бесконечную рекурсию при отправке сообщения в чате.
    - Ошибки скриптов сохраняют строку и колонку; `/mp script exec` показывает причину ошибки. Большие серверные скрипты снова синхронизируются в редактор.
- Прочее:
    - Клиент и сервер должны быть обновлены вместе.

## Версия 1.2.0

Глобальное обновление: клиентские настройки и состояния, новые клиентские события, улучшенный редактор скриптов и обновлённый scripting API.

### Полный список изменений:

- Новые возможности:
    - Добавлена вкладка «Настройки клиента» с клиентскими событиями, горячими клавишами и состояниями. Настройки и состояния хранятся в мире и синхронизируются между операторами и клиентом.
    - Добавлены иконки MappetExtras и клиентские события для игрока, блоков, сущностей, мира и клиента.
    - Библиотеки скриптов заменены импортами `import "player/script.js"`. В контекстном меню можно вставить путь скрипта и перейти к ошибке в импорте.
    - В редакторе скриптов появилось автодополнение с подсказками, подсветкой ошибок и парных скобок, прокруткой списка колесом и `Shift+Tab`.
- Новые глобальные события:
    - Клиентские события:
        - Игрок: ЛКМ
        - Игрок: ПКМ
        - Игрок: прыжок
        - Игрок: смерть
        - Игрок: возрождение
        - Блок: сломан
        - Блок: поставлен
        - Блок: взаимодействие
        - Сущность: атака
        - Сущность: взаимодействие
        - Мир: смена измерения
- Изменения в API:
    - `sendToServer()` и `sendToClient()` теперь принимают канал; поля объекта доступны в принимающем событии через `c.getValue("...")`.
    - Расширены API мира, сущностей, сервера и игрока: биомы, свет, чанки, движение, урон, сервер, измерения, сон, пинг, ресурспак и другое.
    - Добавлены API триггеров, условий, NPC, триггерных и модельных блоков, UI-колбэки и анимации Chameleon-морфов.
    - Серверное API:
        - `IScriptServer.sendToAllClients()` — отправка данных всем игрокам онлайн.
        - `IScriptPlayer.setLocalMorph()` — установка морфа только для выбранного клиента.
        - `IScriptPlayer.getLocalMorph()` — получение локального морфа.
        - `IScriptPlayer.setMorphVisibleTo()` — показ морфа только указанным игрокам; `setMorph()` сбрасывает локальный морф.
        - `IScriptPlayer` — управление клиентом игрока: перспектива, буфер обмена, ссылки, мышь, настройки и разрешение.
        - Персональный морф сохраняется в мире и возвращается при перезаходе, смене измерения, появлении в зоне видимости и перезапуске сервера.
        - `IScriptNpc.setMorphVisibleTo()` — показ морфа NPC только указанным игрокам; привязка к UUID NPC, морфы сохраняются в мире и сбрасываются при смене обычного морфа NPC.
    - Клиентское API:
        - `IScriptMath` — математические функции.
        - `IScriptFile` — работа с файлами и путями.
        - `ScriptVector` — векторные операции: скалярное и векторное произведение, поворот, интерполяция, расстояние, копирование и другие.
        - `IMinecraftHUD` — управление элементами HUD.
        - `IMinecraftArmRender` — управление отображением рук.
        - Камера и тряска камеры доступны через `getCamera()`.
        - `IScriptClient.openUI()` — открытие UI на клиенте.
        - `IScriptClient.closeUI()` — закрытие UI на клиенте.
        - `IScriptClient.getUIContext()` — контекст открытого UI на клиенте.
        - `IScriptClient.getPlayer()` удалён — используйте `c.getPlayer()`.
        - `IScriptClient.sendToServer()` удалён — используйте `c.getServer().sendToServer()`.
        - `IScriptEvent.getPlayer()` — локальный игрок.
        - `IScriptEvent.getWorld()` — локальный мир.
        - `IScriptEvent.getClient()` — локальный клиент.
        - У клиентского `IScriptEvent` удалены прямые методы состояний, отправки данных, лога и клиента Minecraft: используйте `c.getClient()` и `c.getServer()`, а для лога — `mappet.getLogger()`.
        - `IScriptPlayer.getLanguage()` — язык клиента.
        - `IScriptPlayer.soundUpdate()` — обновление звуков клиента.
        - `IScriptPlayer.textureUpdate()` — обновление текстур клиента.
        - `IScriptEntity.playAnimation()` — воспроизведение анимации морфа Chameleon.
        - Управление UI перенесено из `IScriptPlayer` в `IScriptClient`.
        - Константы настроек используют строковые ключи 1.20.1.
        - `setRenderWithEntity()` двигает камеру за сущностью; тряска камеры влияет на FOV.
        - UI-колбэки срабатывают автоматически без отдельной функции-обработчика.
        - Клиентский `mappet.get/set` хранит объекты локально; серверные методы `mappet` в клиентских скриптах недоступны.
        - `mappet.getIcons()` — список ID зарегистрированных клиентских иконок.
        - В клиентских скриптах `Java.type`, `Packages` и `JavaImporter` разрешают классы `mchorse.*`.
- Исправления:
    - В выборе скрипта скрыты пустые папки; файлы и выбранный скрипт отображаются с расширением `.js`.
    - Исправлено повреждение кода при отмене комментария, добавленного через `Ctrl+/`.
    - Папки с вложенными файлами удаляются целиком, список контента обновляется сразу.
    - Открытый контент закрывается, если его папку удалили или переименовали.
- Документация:
    - `IScriptEvent.getValue` описывает канал и прямой доступ к полям данных.
- Прочее:
    - Клиент и сервер должны быть обновлены вместе.
    - Клиентские события перенесены в «Настройки клиента»; на неофициальных серверах предупреждение о проверке чата больше не показывается.
    - Подсветка строк в списках и документации растянута на всю ширину.

## Версия 1.1.0

Улучшено редактирование глобальных событий, клиентские события получили действия «Command», «Состояние» и «Морф», а настройки сохраняются и синхронизируются сразу.

### Полный список изменений:

- Новые возможности:
    - Изменения в Server Settings сохраняются сразу и рассылаются другим операторам и клиентам; панель событий обновляется без перезахода.
    - Папки событий сворачиваются по клику и показывают число действий; при открытии они свёрнуты.
    - Глобальные триггеры переименованы в «Глобальные события», триггер-блоки — в «Действия», Forge-триггеры — в «Forge события», а действие «Скрипт» — в «Серверный скрипт».
    - В панелях контента верхние кнопки заменены контекстным меню по ПКМ; ЛКМ открывает файлы и папки.
    - Оверлеи можно перетаскивать за верхнюю панель. В редакторе скриптов появились плавная прокрутка, линии парных скобок и подсветка строки; в конфиг добавлен раздел «Плавность».
    - Добавлены команды `mp script_server` и `mp script_client` с подкомандами `exec` и `eval`; в логах есть переключатель «Клиентские логи».
    - В клиентских событиях остались только клиентские действия, а в серверных скрыто действие «Client script».
- Новые действия:
    - В клиентских событиях выполняются «Command», «Состояние» и «Морф». В одиночной игре команды работают с правами сервера, в мультиплеере — от имени игрока; морф применяется только к локальному игроку.
- Изменения в API:
    - Поля отправленного объекта доступны в принимающем событии напрямую через `c.getValue("...")`; `c.getValue("nbt")` возвращает NBT-данные, а `c.getValue("obj")` — те же данные как JS-объект.
    - Серверное API:
        - `IScriptPlayer.sendToClient()` теперь принимает обычные JS-объекты и автоматически конвертирует их в NBT; вариант с готовым NBT тоже работает.
    - Клиентское API:
        - `IScriptEvent.sendToServer()` теперь принимает обычные JS-объекты и автоматически конвертирует их в NBT; вариант с готовым NBT тоже работает.
        - У клиентских событий удалён `c.getData()` — для чтения данных используйте `c.getValue("nbt")` или `c.getValue("obj")`.
        - `IScriptClient.getStates()` — клиентские состояния.
        - У клиентского `IScriptPlayer` удалён `getStates()` — используйте `c.getClient().getStates()`.
        - В клиентских скриптах `mappet.getLogger()` теперь пишет в клиентский лог.
- Исправления:
    - Скрипты больше не дублируются из-за расширения `.js`; старые файлы метаданных переносятся автоматически.
    - Переименование, удаление и блокировки редактирования контента работают корректно. Удалённый контент закрывается у других игроков и не появляется снова.
    - Одновременное редактирование разных триггеров не затирает изменения. Серверные действия в клиентском событии не выполняются и не вставляются через буфер обмена.
    - Изменения папок и событий сразу видны остальным операторам; пустые папки не вызывают ошибок, ошибки клиентских скриптов выводятся в чат.
    - Кнопки в шапке оверлеев снова нажимаются, кнопка журнала в инвентаре снова отображается.
- Документация:
    - В список документации добавлен эффект наведения на строки, а `IMappetStates` описывает клиентские состояния.

## Версия 1.0.0

Первое обновление Mappet Enhanced: клиентские скрипты и триггеры, переработанные глобальные триггеры, возвращённые формы регионов, исправления NPC, состояний и локализации.

Сборка для Minecraft 1.20.1.

### Полный список изменений:

- Новые возможности:
    - Добавлена вкладка «Client scripts»: клиентские скрипты хранятся на сервере в `<мир>/mappet/client_scripts`, синхронизируются игрокам и выполняются только на клиенте. В них разрешены классы `net.minecraft.*` и `com.mojang.*`.
    - Клиентские состояния хранятся локально в `config/mappet/client_states.json`. Клиентский UI работает без запросов к серверу.
    - Клиентские триггеры работают автоматически и поддерживают действия «Client script», «Скрипт» и «Звук»; остальные действия на клиенте игнорируются.
    - Глобальные триггеры разложены по папкам. Добавлены подсветка строк списков при наведении и новая иконка мода.
    - В регионах возвращены формы Sphere и Cylinder с ключами `Horizontal`/`Vertical`, добавлен переключатель Box / Sphere / Cylinder и контурный предпросмотр.
- Новые глобальные события:
    - Клиент: тик.
    - Клиент: вход в мир.
    - Клиент: выход из мира.
    - Клиент: сообщение в чате.
    - Клиент: при получении данных от сервера.
    - Сервер: при получении данных от клиента.
- Изменения в API:
    - Клиентское API:
        - Добавлены клиентские интерфейсы `IScriptEvent`, `IScriptClient`, `IScriptServer`, `IScriptPlayer` и `IScriptWorld`.
        - `IScriptClient.getPlayer()` — локальный игрок.
        - `IScriptClient.getWorld()` — локальный мир.
        - `IScriptClient.getMinecraft()` — клиент Minecraft.
        - `IScriptClient.getPing()` — задержка соединения.
        - `IScriptClient.sendToServer(data)` — отправка данных на сервер.
        - `IScriptServer.getAddress()` — адрес сервера.
        - `IScriptServer.getName()` — имя сервера.
        - `IScriptServer.getVersion()` — версия сервера.
        - `IScriptServer.getPlayerCount()` — число игроков онлайн.
        - `IScriptServer.getMaxPlayers()` — максимальное число игроков.
        - `IScriptServer.isSingleplayer()` — признак одиночной игры.
        - `IScriptServer.sendToServer(data)` — отправка данных на сервер.
        - `IScriptEvent.getScript()` — ID выполняемого скрипта.
        - `IScriptEvent.getFunction()` — имя выполняемой функции.
        - `IScriptEvent.getClient()` — локальный клиент.
        - `IScriptEvent.getServer()` — сервер, к которому подключён клиент.
        - `IScriptEvent.getPlayer()` — локальный игрок.
        - `IScriptEvent.getWorld()` — локальный мир.
        - `IScriptEvent.getMinecraft()` — клиент Minecraft.
        - `IScriptEvent.send(String)` — сообщение в чат.
        - `IScriptEvent.executeCommand(String)` — выполнение команды.
        - `IScriptEvent.log(String)` — запись сообщения в лог.
        - `IScriptEvent.getStates()` — клиентские состояния.
        - `IScriptEvent.getData()` — данные события.
        - `IScriptEvent.sendToServer(data)` — отправка данных на сервер.
        - `IScriptPlayer.getName()` — имя игрока.
        - `IScriptPlayer.getUUID()` — UUID игрока строкой.
        - `IScriptPlayer.getPosition()` — позиция игрока.
        - `IScriptPlayer.getYaw()` — поворот игрока.
        - `IScriptPlayer.getPitch()` — наклон игрока.
        - `IScriptPlayer.getWorld()` — мир, в котором находится игрок.
        - `IScriptPlayer.send(String)` — сообщение в чат игроку.
        - `IScriptPlayer.getGameMode()` — ID режима игры.
        - `IScriptPlayer.getUIContext()` — контекст открытого UI.
        - `IScriptPlayer.openUI()` — открытие UI на клиенте.
        - `IScriptPlayer.closeUI()` — закрытие UI.
        - `IScriptPlayer.getStates()` — клиентские состояния.
        - `IScriptWorld.getDimensionId()` — ID измерения.
        - `IScriptWorld.getTime()` — время суток в тиках.
        - `IScriptWorld.isRaining()` — идёт ли дождь.
        - `IScriptWorld.getBlock(x, y, z)` — ID блока по координатам.
- Исправления:
    - Исправлен выбор случайного игрока для `@r` у NPC и переносы строк в локализации.
- Документация:
    - Документация разделена на серверную и клиентскую; серверные схемы убраны из клиентской.
- Прочее:
    - Клиент и сервер должны быть обновлены вместе: при несовпадении версии показывается понятное сообщение.
    - Добавлена русская локализация.

### Требования

- Minecraft 1.20.1
- Fabric Loader 0.16.14+
- Fabric API 0.92.6+
- Blockbuster 2.7.2+
