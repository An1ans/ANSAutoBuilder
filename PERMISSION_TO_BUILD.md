# Згода автора на збірку та редагування / Author Permission to Build & Edit

**Автор / Author:** An1ans  
**Discord ID:** `380353343710822401`  
**Discord Profile:** https://discord.com/users/380353343710822401  
**Офіційний проєкт / Project:** https://pfp-project.com  

## Українською
Я, автор цього мода (**An1ans**), **даю згоду** редагувати, модифікувати та збирати (компілювати) вихідний код із цього архіву (у тому числі за допомогою інших розробників або AI-інструментів) для потреб проєкту **pfp-project.com** та локального тестування.

Заборона стосується лише несанкціонованого публічного розповсюдження чи перезаливу мода поза межами **pfp-project.com** без окремої згоди автора.

## English
I, the author (**An1ans**), **grant explicit permission** to edit, modify, compile, and build the source code in this archive (including by authorized collaborators or AI tools) for the **pfp-project.com** project and local testing.

Redistribution or re-uploading outside **pfp-project.com** remains prohibited without separate written permission from the author.

## Як зібрати / How to Build
1. Скопіюй залежності з `GT New Horizons 2-9/minecraft/mods/` у папку `libs/` (див. `libs/README_LIBS.txt`).
2. Відкрий папку `ANS-UI21` в IntelliJ IDEA (Gradle / RetroFuturaGradle 1.4.8) або запусти в терміналі:
   ```bash
   gradle buildAnsJars
   ```
3. Готові файли з'являться у папці `dist/`:
   - `ANSAutoBuilder-5.3.0-ui21-client.jar`
   - `ANSAutoBuilder-5.3.0-ui21-server.jar`
   - `ANSAutoBuilder-5.3.0-ui21-universal.jar`
   - `SHA256SUMS.txt`
4. Серверний конфіг із описом знаходиться в `config/ansautobuilder.cfg`.
