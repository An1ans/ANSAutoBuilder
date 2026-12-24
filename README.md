> **Згода автора:** редагування та збірка дозволені автором **An1ans** для проєкту **pfp-project.com** та тестування. Деталі в `PERMISSION_TO_BUILD.md`, ліцензія в `LICENSE.txt`.

# ANS AutoBuilder + ANS AI Studio

Minecraft 1.7.10 · GTNH 2.9–2.9.3 · байткод Java 8

## Збірка

Потрібні JDK 25 (запускає Gradle), 17 (декомпіляція) і 8 (компіляція мода). Залежності Gradle завантажує сам.

```bash
./gradlew buildAnsJars
```

У `dist/`: `ansautobuilder-client.jar`, `ansautobuilder-server.jar`, `ansautobuilder-1.2.1-beta-universal.jar`, серверний конфіг і токен у `server-config/`.

`dist/keys/ans_license_private.pem` створюється один раз і далі не перезаписується. Збережіть його: з новим ключем раніше видані токени перестають діяти. Якщо ключ уже є, покладіть його туди перед першою збіркою.

## Перевірки

```bash
./gradlew check
```

Запускає програми з `tests/`.

## Обов'язкові моди

Applied Energistics 2 (GTNH). Schematica і LunatriusCore потрібні клієнту.

## Документи

`docs/AUDIT.md`: знахідки аудиту, що виправлено і що ще треба перевірити в грі.
