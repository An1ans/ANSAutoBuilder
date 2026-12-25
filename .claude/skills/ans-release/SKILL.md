---
name: ans-release
description: Release checklist for ANSAutoBuilder. Use after ANY change to mod code or resources that will reach the user (fix, feature, "rebuild"), and when asked for a release, JARs, an archive or a version bump.
---
# ANSAutoBuilder release (do all steps, without being asked)

1. Bump the version (patch for fixes, minor for features). Replace every copy, then verify none is left:
   `git grep -nI '<old>'` - gradle.properties, README.md, ANSAutoBuilderMod.java, aistudio/Reference.java (no -beta suffix),
   GuiAnsStudio, GuiSettings, GuiStyledControl ("X.Y.Z BETA"), mcmod.info.
   Add a `## <ver>-beta` section on top of CHANGELOG.md (simple Ukrainian, for players): the release-notes workflow
   copies it into a GitHub release published with an empty description.
2. Build: `JAVA_HOME=<JDK 25> ./gradlew --no-daemon clean check buildAnsJars` - must exit 0.
3. Commit, push the working branch.
4. Source archive, no mod JARs, no keys:
   `git archive --prefix=ANSAutoBuilder-<ver>/ -o ANSAutoBuilder-<ver>-gradle-source.zip HEAD -- . ':!.claude' ':!HANDOFF.md'`
   List it: the only .jar allowed is gradle/wrapper/gradle-wrapper.jar; no *.pem, *.token.
5. Send the user only the source archive. Never make or send ready-made archives of JARs or mods/config folders:
   everything is produced by their own Gradle build (dist/).
6. GitHub release is created by the user (tag v<ver>, attach only the archive, leave the description empty).
