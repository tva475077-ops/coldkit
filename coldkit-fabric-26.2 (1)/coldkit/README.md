# ColdKit (Fabric, Minecraft 26.2, client-side)

Unofficial fan-made PvP HUD inspired by the competitive style of the PvPer Coldified
(Pot / Crystal / UHC / Sword / Mace / Axe). NOT affiliated with or endorsed by him, and it does not
copy his actual HUD or settings. No skins, logos or art of his are used.

Features
- FPS / ping / CPS (left|right) / combo counter
- Target health bar (5s after you hit something)
- Armor + held item durability (right side)
- Potion effect timers
- Bottom-left kit counters: totems, splash potions, end crystals, obsidian, golden apples, ender pearls
  (totem count turns yellow at 1, red at 0)
- Attack cooldown bar under the crosshair (for sword/axe/mace timing)
- Press H to toggle (rebind in Controls)

Requirements: JDK 25, Gradle 9.3+, Fabric Loader 0.19.1+, Fabric API 0.154.0+26.2

Build
1. Copy gradlew, gradlew.bat and gradle/ from the Fabric template for 26.2
   (https://fabricmc.net/develop/template/) into this folder, or run `gradle wrapper --gradle-version 9.3.0`.
2. ./gradlew build   (Windows: gradlew.bat build)
3. Use build/libs/coldkit-1.0.0.jar (not -sources) in .minecraft/mods

## Build without installing anything (GitHub)
1. Create a free GitHub account and a new repository.
2. Upload ALL files from this folder (including the hidden .github folder) to the repo.
3. Open the repo's "Actions" tab and wait for "Build mod" to finish (a few minutes).
4. Click the finished run, download the "coldkit-jar" artifact, unzip it, and put the .jar in your mods folder.
