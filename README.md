> **Згода автора:** Редагування та збірка цього архіву дозволені автором **An1ans** (`380353343710822401`, https://discord.com/users/380353343710822401) для проєкту **pfp-project.com** та тестування. Деталі — у `PERMISSION_TO_BUILD.md`.

# ANS AutoBuilder + ANS AI Studio 5.3.0 UI21

Minecraft 1.7.10 · GTNH 2.9 · Java 8

У src/main/java зібрано робочий код UI21 і відновлений через Vineflower код базової UI15. Оригінального Gradle-проєкту немає. Частина назв змінних і коментарів втрачена при декомпіляції. Повну компіляцію відновленого дерева не передбачено.

## Повторне складання
1. Потрібні Python 3.10+, JDK 8 та ANSAutoBuilder-5.3.0-beta-ui15-universal.jar. SHA-256 базового JAR — 204ac64d66a218dd4972e9f160f71c386d5189ce852867756929b5b32797c84c.
2. Вкажіть у JAVAC шлях до javac, а в ANS_CP — classpath залежностей через системний роздільник. Потрібні SRG-сигнатури Minecraft 1.7.10 та Forge 10.13.4.1614, Schematica 1.12.6, LunatriusCore 1.2.1, NotEnoughItems 2.8.171, appliedenergistics2 rv3-beta-1095 з GTNH, ASM, LWJGL 2, Netty 4, Guava 17, Gson, Authlib, commons-lang3, log4j-api. Сторонні бібліотеки та базовий JAR не включені. tools/MapJar.java створює srg.jar із файлу відповідностей SRG та вхідних JAR для компіляції.
3. Запустіть з кореня архіву `python build.py "шлях/ANSAutoBuilder-5.3.0-beta-ui15-universal.jar"`.
4. Три збірки з’являться в dist. Конфіг сервера у config. У tests є окремі перевірки Java.

Скрипт компілює файли з patches.txt. Решта класів, зокрема Viewport3DRenderer, береться з базового JAR. Для редагування інших класів слід додати відповідні шляхи в patches.txt та виправити можливі помилки декомпіляції. Ресурси у src/main/resources. У ans-library.zip є схеми та перелік джерел. Збережено оригінальну ліцензію.
