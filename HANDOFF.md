# Передача роботи: ANSAutoBuilder

Нова сесія: прочитай цей файл, `README.md` і `CHANGELOG.md`, `docs/PLAN_1.9.md`, `docs/AUDIT_1.9.md`, потім чекай завдання.

## Стан
- Мод для Minecraft 1.7.10 / GTNH 2.9–2.9.3, версія **1.9.0-beta**, усе запушено.
- Робоча гілка: `claude/confident-faraday-h73jjg`. PR не створювати без прохання. PR і релізи власник робить сам.
- Репозиторій публічний: без токенів, ключів і особистих даних.

## Як спілкуватися і що просить власник
- Мова: українська, простими словами.
- Після зміни коду - скіл `ans-release`. `ready.zip` і архіви JARів НЕ робити: лише zip з вихідним кодом (важливіше за скіл).
- Працювати самому, без агентів, якщо не просять. Режим ponytail full.
- README оновлювати завжди.
- Ключі AI лишаються в локальному клієнтському конфігу, не в git і не в логах, у UI замасковані.

## Збірка і перевірка
- JDK 25 запускає Gradle, Java 8 - ціль. `./gradlew --no-daemon clean check buildAnsJars`.
- Кожна збірка створює новий ключ і токен: JAR і `config/ans_license.token` мають бути з однієї збірки.
- У хмарному контейнері Gradle потребував init-скрипт з дзеркалом Maven (`-I`), його в репозиторії немає.

## Відкрите після 1.9.0
- Пропажа граней у грі власника (збірка з Angelica) не відтворена. Голограму в світі (Schematica) не чіпали.
- У клієнті не дивилися після змін: дорога (подвійний клік), заміна, «Лінія», камера, верстак ArchitectureCraft, гізмо на скріншоті.
- Аудит 1.9 - лише перегляд коду: не перевірені парсери схем, `PublicSchematicManager` повністю, `ModTileCompat`, `LicenseGuard`, залежності.
  Повний багатоагентний аудит `security-audit` чекає згоди власника.
- sparkNH 1.0.5 власник кладе в `mods/` сам; у dev-клієнті він падає (jar обфускований).
- gtnh-dave власник вирішив не ставити.

## Наскрізний тест сервера (пройдений на 1.2.2-beta)
Forge 1.7.10-10.13.4.1614 server + UniMixins, GTNHLib >= 0.12.12, CodeChickenCore, NEI, AE2 rv3-beta-1095, ServerUtilities 2.4.22.
Тимчасовий тестовий мод (без `dependencies`, інакше цикл з `after:*`) створював гравця й будував: без Deluxe лише в радіусі 8,
після `/ansdeluxe add` - на 100 блоків, без токена або з чужим - нічого.

## Не перевірено
- Клієнт у грі: меню, режим Deluxe на екрані, «Зануритись», GT-пресети, схеми, GUI Scale.
- Будівництво з матеріалів МЄ та автокрафт AE2.
- Збірка на Windows.

## Відомі слабкі місця
- Ліцензію можна обійти: код публічний.
- `enablePlayerLimits=false` дозволяє до 10 млн блоків від гравця (пам'ять сервера).
- 197 схем StructPro без ліцензії в публічному репозиторії.
- Редактор команди не може видаляти свої версії, що рахуються в квоту.

## Скіли
У репозиторії (`.claude/skills`, підхоплюються самі): `ans-release`, `mc-1710-security-anti-dupe`, `mc-1710-ui-design`.
Були встановлені лише в старому контейнері, за потреби поставити знову (`npx skills add <джерело>`):
`vercel-labs/skills` (find-skills), `cloudflare/security-audit-skill` (security-audit),
`jahrome907/minecraft-agent-skills` (minecraft-modding; про 1.7.10 там нічого немає).

Graphify (граф коду, в репозиторій не входить): `uv tool install graphifyy && graphify install`, потім `graphify update .`
(лише локальний розбір коду, без AI-ключів). Результат у `graphify-out/`, питати: `graphify explain "ServerAutoBuilder"`.

Для тестування (ставилися в контейнер): `obra/superpowers@systematic-debugging`, `decebals/claude-code-java@java-code-review`,
`trailofbits/skills@sharp-edges`, `trailofbits/skills@differential-review`, `github/awesome-copilot@java-junit`.
SpotBugs 4.9.3 по dev JAR (1.2.3): справжніх багів не підтверджено. Серверний тест 1.2.3 з нехваткою матеріалів, повторним
запуском і 200 000 зіпсованих пакетів пройдений.

## Плагіни
Прив'язані до акаунта claude.ai, переносяться самі: `ponytail` (власник то вмикав, то вимикав його; хук вмикає `full` на старті),
`asn3dmd-gtnh-models`. Для цього мода потрібен лише ponytail, і то за бажанням.

## Згода автора
Редагування та збірка дозволені автором An1ans для pfp-project.com і локального тестування: див. `PERMISSION_TO_BUILD.md`, `LICENSE.txt`.
