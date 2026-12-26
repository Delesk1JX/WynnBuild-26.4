# WynnBuild
_A simple mod that lets you generate [WynnBuilder](https://wynnbuilder.github.io/builder/) links directly in-game._

## How to Use
You can quickly create a WynnBuilder link for your build in two ways:
- Press the **BUILD** button at the bottom-right of your character info screen (you can turn this button off in settings if you want).
- Or, more reliably, just run the **/build** command.

![Generated Build](https://cdn.modrinth.com/data/cached_images/2892fe44a9165f3c25324985ea6b0d55c58e8ce8.png)

### Precision Settings
You can control how detailed your build stats are through the Precision option in **/build config**:
- **OFF** - Items are treated as average (default rolls)
- **ON** - Items use your exact rolls for maximum accuracy.

### Tomes & Aspects
Tomes and aspects are supported. You can choose whether to include them in your builds via the config menu.

## Crafted Items
Crafted items are automatically detected and included in your build. However, since WynnBuilder doesn’t support crafted items with custom rolls, they’ll show up as a **Normal rarity custom item**.

## Standalone Items
To share just one item with its exact rolls use the /build buildcustomitem command to generate a [WynnCustom](https://wynnbuilder.github.io/custom/) link.

![Generated Custom Item](https://cdn.modrinth.com/data/1RCjAAcr/images/1d2a338548f582b52d5cb35edae1468430de1544.png)

## Config Options
Open the config with /build config. From here, you can:
- Enable/disable buttons
- Access your encoded ability tree value
- Toggle tomes and aspects
- Set default powder level

![Config Screen](https://cdn.modrinth.com/data/1RCjAAcr/images/1656e55ed72c6ea2104f88da2fc69df903c2d42d.png)

#### _All item, tome, and aspect encoding logic comes from the [wynnbuilder](https://github.com/wynnbuilder/wynnbuilder.github.io) repo_
#### _In-game info gathering is done by [Wynntils](https://github.com/Wynntils/Wynntils)_

## Minecraft 26.4 / 26.4.1 Port
This is the unofficial Fabric port of WynnBuild **3.1.5** to **Minecraft 26.4 and 26.4.1** (one jar for both versions).

Requirements:
- Minecraft 26.4 or 26.4.1
- Fabric Loader 0.20.1+ and Java 25
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Wynntils](https://modrinth.com/mod/wynntils) 5.0.0-beta.5+
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu) for opening the config from the mod list

### Building
```bash
./gradlew build
```
The mod jar is written to `build/libs/WynnBuild-3.1.5+26.4.jar`.