# Totem Tools (Fabric, Minecraft 1.21.11)

Client-side mod: AutoTotem, Storage Finder, Fullbright, with a custom GUI.
Press Right Shift in-game to open the GUI (rebindable in Controls).

## Build
Needs JDK 21 and Gradle 9.x:

    gradle wrapper --gradle-version 9.2.1
    ./gradlew build

The jar ends up in build/libs/. Drop it (plus Fabric API) in your mods folder.
Or import the folder in IntelliJ and run the `runClient` task.

Note: only use AutoTotem-style helpers on servers that allow them.
