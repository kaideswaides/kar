# The Stalker (Minecraft 1.20.1, Forge 47)

## Build
1. Install JDK 17.
2. Download the Forge 1.20.1 MDK from files.minecraftforge.net and unzip it.
3. Delete its `src` folder, then copy this `src`, `build.gradle` and `settings.gradle` over it (keep its gradlew and gradle folder).
4. Run `gradlew build` (Mac/Linux: `./gradlew build`).
5. Put `build/libs/stalker-1.0.0.jar` AND Simple Voice Chat (Forge 1.20.1) in your mods folder.

## Play
- Summon: spawn egg, or `/summon stalker:stalker`. It also spawns behind players in the dark.
- It creeps up while you look away and freezes when seen. Stare for 3 seconds and it vanishes.
- `/stalker voice on` lets it record short clips of you and replay them. `off` erases them.
  Ask everyone on your server before they turn it on. Clips are never written to disk.
- In singleplayer it can only mimic your own voice.
