# Fivefold (Fabric, Minecraft 1.21.1)

## Build the JAR
Requires Java 21 and internet access.

    ./gradlew build        (Windows: gradlew.bat build)

The finished mod is `build/libs/fivefold-1.0.0.jar` (ignore the `-sources` jar).
Put it in `.minecraft/mods` together with Fabric Loader and Fabric API 1.21.1.

No local setup? Push this folder to a GitHub repo - the included workflow builds the JAR.

## Features
1. Keys & Locks - craft a Padlock, right-click a chest/barrel/shulker/door/trapdoor/fence gate: it locks
   and you get a matching Key. Key right-click = lock/unlock, Sneak + Key = remove lock.
2. Log Peeler - machine with GUI + hopper support; strips logs automatically.
3. Chest carrying - break a filled chest/barrel with a Silk Touch axe: contents stay inside the item.
4. Stack size - /fivefold stacksize <1-1000000> or config/fivefold.json (any number up to 1,000,000).
5. Rope Ladder - unrolls completely down to the ground / up to the ceiling.

## Toggle features (OP or singleplayer)
    /fivefold status
    /fivefold <locks|peeler|chestcarry|stacks|rope> <true|false>
    /fivefold stacksize <1-1000000>
    /fivefold ropelength <1-256>
Everything is also stored in config/fivefold.json.
