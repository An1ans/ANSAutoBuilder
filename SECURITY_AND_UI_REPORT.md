# ANSAutoBuilder 5.3.0-ui21 — Звіт аудиту безпеки, UI та пакет фіксів

Цей пакет підготовлено за двома наданими стандартами:
- `mc-1710-security-anti-dupe` (безпека пакетів, права доступу, захист від дюпів та крашів)
- `mc-1710-ui-design` (архітектура інтерфейсу, стани кнопок, тултипи, кирилиця, `GL11`-гігієна)

> **Важливо про збірку JAR:** у середовищі аудиту були лише скомпільовані `.class` у JAR (без вихідних `.java` файлів, Gradle/Forge залежностей та `javac`). Тому замість підробленої або неробочої перезбірки тут зібрано **готові Java 8 патчі**, **оновлений серверний конфіг** і **інструкцію збірки** `client` / `server` / `universal` JAR у твоєму проєкті.

---

## 1. Перевірка 4 початково заявлених вразливостей

1. **«Предмети з нічого через підроблену схему» — ЗАКРИТО (є дрібні ризики).**
   - `ModTileCompat.validatedBuildTile` працює через жорсткий allowlist лише для 3 типів блоків:
     - `appeng.*` `BlockCableBus` (`def:0..def:6`, кількість примусово `1`, NBT скидається)
     - `gregtech:gt.blockmachines` (лише `mID` 1..32767, `mFacing` 0..5, `mColor` 0..16, `mConnections` 0..63)
     - `BlockSign` (лише `Text1..Text4`, обрізані до 15 символів)
   - `ModTileCompat.applyValidatedBuildTile` примусово перезаписує `id`, `x`, `y`, `z` з реального встановленого `TileEntity`.
   - У survival-режимі `ServerAutoBuilder.processSingleBlock` пропускає блок, якщо `resolveItemStacks` порожній.

2. **«Забирати предмети з чужої ME-мережі за ключем» — ЧАСТКОВО ЗАКРИТО.**
   - `AE2Helper.extractOneFromME`, `simulateExtract`, `beginAutocraftJob`, `submitAutocraftJob` перевіряють `AE2Helper.canAccess(..., SecurityPermissions.EXTRACT / CRAFT)`.
   - `ServerAutoBuilder.handleMaterialsStatusRequest` також викликає `canAccess` перед опитуванням AE2.
   - Але прив'язати чужий ключ і дізнатися його через `ItemMECard` **можна** (див. знахідку №1 нижче).

3. **«Підкинути файл у `mods` через публічну бібліотеку» — ЗАКРИТО.**
   - `PacketPublicDownloadChunk$Handler` викликає `SchematicGuard.validateFilename` (блокує `/`, `\`, `:`, початкову `.`, кінцеві `.` і пробіл, `§`, керівні символи, `<>|"?*`, зарезервовані імена Windows; дозволяє лише `.schematic`, `.schem`, `.schemplus`, `.litematic`, `.nbt`).
   - `SchematicGuard.validate` перевіряє GZIP-ліміт (24 МБ розпакований / 4 МБ файл), кореневий NBT `COMPOUND`, відсутність зайвих байтів, ліміти розмірів `512` і об'єму `2 097 152`.
   - Запис відбувається строго в `schematics/` через `StandardOpenOption.CREATE_NEW` (без перезапису).

4. **«Краш-луп і обхід привату під час офлайн-будівництва» — ЗАКРИТО.**
   - У `ServerAutoBuilder.onServerTick` завдання пропускається, якщо `player == null`, гравець мертвий або в іншому вимірі (`"Очікування гравця/виміру"`).
   - У `ServerAutoBuilder.processSingleBlock` є додаткова перевірка `if (player == null) return 2;`.
   - У `ansautobuilder.cfg` виставлено `B:schedulerAllowOffline=false`.

---

## 2. Знайдені реальні проблеми (`mc-1710-security-anti-dupe`)

### `[HIGH]` Витік та неавторизована прив'язка ключа ME-термінала
- **Де:** `ItemMECard.onItemUseFirst`, `PacketBindCard$Handler.process`.
- **Суть:** ПКМ картою по будь-якому `ILocatable` з `"security"` у назві класу одразу записує та виводить у чат `locatableSerial` без перевірки прав `ISecurityGrid` чи привату (`ClaimProtectionHelper`). `PacketBindCard$Handler` записує `encryptionKey` з NBT карти у профіль гравця без перевірки доступу в `ISecurityGrid`.
- **Фікс:** дивись `patches/com/ans/autobuilder/item/ItemMECard_Patch.java` та `patches/com/ans/autobuilder/network/PacketBindCard_Handler_Patch.java`.

### `[MED]` `AE2Helper.getAvailableInME` / `isCraftableInME` без вбудованої перевірки прав + невикористовуване `SHARED_SOURCE`
- **Де:** `AE2Helper`.
- **Суть:** методи покладаються лише на зовнішню перевірку викликача. Якщо додати виклик в іншому місці без `canAccess`, з'явиться витік вмісту чужої ME-мережі.
- **Фікс:** дивись `patches/com/ans/autobuilder/compat/AE2Helper_Patch.java`.

### `[MED]` Неточна рефлексія та fail-open у `ClaimProtectionHelper.checkServerUtilitiesClaim`
- **Де:** `ClaimProtectionHelper.checkServerUtilitiesClaim`.
- **Суть:** шукає перший метод `canPlayerInteract` з `length >= 3`, але викликає строго з 4 аргументами `(player, world, x, z)`. Якщо клас або метод не знайдено — повертає `true` (fail-open).
- **Фікс:** дивись `patches/com/ans/autobuilder/compat/ClaimProtectionHelper_Patch.java`.

### `[LOW]` Дрібні неузгодженості у `ModTileCompat`
- **Де:** `ModTileCompat.validatedBuildTile`, `ModTileCompat.resolveItemStacks`.
- **Суть:** для `BlockCableBus` перевіряється лише `startsWith("appeng.")` замість інтерфейсів `IPartItem` / `IFacadeItem`; для `gregtech:gt.blockmachines` у `resolveItemStacks` залишився fallback на `short` тег `"m"`, тоді як `validatedBuildTile` пропускає лише `"mID"`.
- **Фікс:** дивись `patches/com/ans/autobuilder/compat/ModTileCompat_Patch.java`.

### `[LOW]` Додаткові нотатки по `LiveCollaboration` та `PublicSchematicManager`
- `LiveCollaboration` вже має лімітування частоти (`admit`, `inbound`, `controls`, `snapshotAt`, `activityAt`), `EMPTY_TTL` та перевірки `member`/`editor`.
- `PublicSchematicManager` вже має ліміти `MAX_ENTRIES`, `MAX_OWNER_ENTRIES`, `MAX_LIBRARY_BYTES`, `MAX_OWNER_BYTES`, `MAX_UPLOADS`, `UPLOAD_TTL` та rate limiting.

---

## 3. UI/UX зміна в AI Studio (`mc-1710-ui-design`)

- **Кнопка в `GuiAnsStudio.class`:** `id = 8891`, поточні підписи `"Зануритись у схему"` / `"F7 · Огляд"`.
- **Клавіатурний вхід:** `F7` (LWJGL keycode `65`), що вмикає `overlay = 65`.
- **Вимога:** залишити кнопку видимою, не видаляти, але зробити неактивною з підписом **«В розробці»** і закрити доступ.
- **Рішення:** дивись `patches/com/ans/aistudio/gui/GuiAnsStudio_DiveButton_Patch.java`.
  - Висота/сітка відповідають макету `GuiAnsStudio` (`height = 17`, відступ `4px` / `8px`).
  - Встановлено `enabled = false`, без hover-реакції.
  - Показано компактний бейдж/підпис `В розробці` (короткий варіант для вузького екрана: `В розробці`), щоб текст не обрізався на малих `GUI Scale`.
  - Тултип із заголовком, коротким описом та перевіркою меж екрана (`ScaledResolution`).
  - В обох обробниках (`actionPerformed` для `id == 8891` і клавіша `F7`) вхід заблоковано, з коротким повідомленням у стилі префікса `[ANS Studio]`.
  - Усі `GL11` операції обгорнуто у `glPushMatrix()`/`glPopMatrix()` із відновленням `glColor4f(1,1,1,1)`, `GL_BLEND`, `GL_TEXTURE_2D`.

---

## 4. Чеклист тестування після перезбірки

1. **Чужа ME-мережа:** спробувати ПКМ `ANS ME Карта` по чужому Security Terminal у приваті й поза ним — ключ НЕ має записуватись і не має друкуватися в чат.
2. **Підроблена карта:** спробувати надіслати `PacketBindCard` із NBT чужого ключа — сервер має відхилити прив'язку та не оновлювати `setPersistedMeKey`.
3. **ServerUtilities:** перевірити будівництво у своєму приваті, у приваті союзника та у чужому приваті — перевірити лог на відсутність помилок рефлексії.
4. **Офлайн / розрив з'єднання:** запустити задачу, вийти з гри / перезапустити сервер без матеріалів — задача має стояти в `"Очікування гравця/виміру"` без крашів.
5. **Публічна бібліотека:** спробувати завантажити/скачати схему — перевірити, що файл потрапляє лише у `schematics/` з дозволеним розширенням.
6. **AI Studio UI (`GUI Scale` 1/2/3/Auto):**
   - Кнопка `id = 8891` видима, неактивна, підпис `В розробці` не обрізається й не накладається на сусідні елементи.
   - При наведенні немає hover-підсвітки, показується тултип у межах екрана.
   - Клік і натискання `F7` не відкривають режим `overlay = 65`.
   - Кирилиця чітка, кольори сусідніх елементів не ламаються.

## Додаткові виправлення безпеки та черга будівництва (v2)

1. **Глобальна черга будівництва (`ModConfig.java`, `config/ansautobuilder.cfg`, `ServerAutoBuilder.java`)**:
   - Додано параметр `I:maxConcurrentBuilds=2` у категорії `limits` (діапазон `1..100`).
   - У `ServerAutoBuilder.onServerTick` одночасно виконуються не більше `ModConfig.maxConcurrentBuilds` активних завдань (із збереженням round-robin `jobCursor`). Решта завдань очікують зі статусом `Очікування черги (2/2)`.
2. **Захист пакета старту будівництва (`PacketStartAutoBuild.java`)**:
   - Додано rate limit на гравця (`500 мс` кулдаун на `isFirst` та ліміт `40` чанків/сек).
   - Прибрано fallback на числовий `Block.func_149729_e(id)`: порожнє ім'я блоку тепер відхиляється (`IllegalArgumentException`).
3. **Команда `/ansab` (`CommandAnsab.java`)**:
   - Для підкоманди `highlight` додано перевірку меж координат (`X/Z` у `[-30000000, 30000000]`, `Y` у `[0, 255]`).
   - Tab-доповнення адмін-підкоманд (`status`, `emergency`, `lock`, `unlock`, `stop` і список ніків) тепер показується лише гравцям із правом `ansab` (OP рівень 2+).
