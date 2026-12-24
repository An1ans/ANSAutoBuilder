> **Згода автора:** редагування та збірка дозволені автором **An1ans** для проєкту **pfp-project.com** та тестування. Деталі в `PERMISSION_TO_BUILD.md`, ліцензія в `LICENSE.txt`.

# ANS AutoBuilder + ANS AI Studio

Minecraft 1.7.10 · GTNH 2.9–2.9.3 · байткод Java 8

## Збірка

Потрібні JDK 25 (запускає Gradle), 17 (декомпіляція) і 8 (компіляція мода). Залежності Gradle завантажує сам.

```bash
./gradlew buildAnsJars
```

У `dist/` з'являються три JAR і `ANSAutoBuilder-<версія>-ready.zip` з папками `client/`, `server/`, `universal/`: скопіюйте `mods/` і `config/` з потрібної.

Кожна збірка створює новий ключ і токен. Токен підходить лише до JAR з тієї самої збірки, тому після оновлення замініть на сервері і JAR, і `config/ans_license.token`.

## Перевірки

```bash
./gradlew check
```

Запускає програми з `tests/`.

## Обов'язкові моди

Applied Energistics 2 (GTNH). Schematica і LunatriusCore потрібні клієнту.

## Документи

`docs/AUDIT.md`: знахідки аудиту, що виправлено і що ще треба перевірити в грі.
