# Передача роботи: ANSAutoBuilder

Нова сесія: прочитай цей файл, `README.md` і `docs/AUDIT.md`, потім чекай завдання.

## Стан
- Мод для Minecraft 1.7.10 / GTNH 2.9–2.9.3, версія **1.2.3-beta**.
- Робоча гілка: `claude/confident-faraday-h73jjg`. PR не створювати без прохання. `main` власник оновлює сам (там була 1.2.0).
- На GitHub є релізи 1.1.5-beta і 1.2.0-beta. Реліз новішої версії ще не видно. Релізи створює власник: з хмарної сесії GitHub це забороняє.
- Репозиторій публічний.

## Як спілкуватися і що просить власник
- Мова: українська, простими словами.
- Після кожної зміни коду - скіл `ans-release`: нова версія, збірка, пуш, архіви без нагадувань.
- `gradlew build` має давати клієнтський, серверний і універсальний JAR, конфіг і токен (у `dist/`, не в `build/libs`).
- Додаток не дає скачати `.jar`: надсилати в zip.
- Режим «Зануритись у схему» доступний лише в universal JAR.
- Ключі AI лишаються в клієнтському конфігу (варіант зі змінними середовища відхилено).

## Збірка і перевірка
- JDK 25 запускає Gradle, 17 декомпілює, 8 компілює. `./gradlew check build`.
- Кожна збірка створює новий ключ і токен: JAR і `config/ans_license.token` мають бути з однієї збірки.
- Виділеному серверу потрібні AE2 і ServerUtilities (`requireServerUtilities=true`).
- Заміна версії через sed: не зачепи залежність `LunatriusCore:1.2.1-GTNH` у `build.gradle`.
- У хмарному контейнері Gradle потребував init-скрипт з дзеркалом Maven (`-I`), його в репозиторії немає.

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
