# Item Meta Copier

A lightweight client-side Minecraft mod for copying item names, lore (with full RGB & formatting support), and item IDs directly from any inventory or container.

## Features
- **CTRL + C** while hovering over any item opens a sleek popup menu:
  - **Copy Name**: Copies the item's display name with RGB colors.
  - **Copy Lore**: Pick a specific lore line or **Copy All Lore**.
  - **Copy ID**: Copies the registry ID (e.g. `minecraft:netherite_sword`).
  - **Copy Everything**: Saves full item info (name, lore, ID) to `.minecraft/ItemMetaCopier/<server>-<date>-<time>.txt` with a clickable chat link.
- **Settings (`K` by default, configurable in Controls)**:
  - **RGB Type**: `&#rrggbb`, `§x (Section)`, `&x&r&r&g&g&b&b`, `MiniMessage`
  - **Formatting**: Toggle bold/italic/obfuscated/etc. (`ON` / `OFF`)
  - **Chat Feedback**: Toggle copy confirmation messages (`ON` / `OFF`)
- **No external Fabric API required** - required modules are bundled inside the JAR.

## Downloads
Ready-to-use JARs are in [`versions/`](versions):

Supported loaders: **Fabric**, **Forge**, **NeoForge**.

**Minecraft 1.21.1 is available for all three loaders**, and **NeoForge** builds are provided for Minecraft **1.20.1, 1.20.4, 1.21, 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.1, 26.2, 26.3** (NeoForge has no versions older than 1.20.1).

| Minecraft | Fabric | Forge | NeoForge |
| --- | --- | --- | --- |
| 1.16.5 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.16.5.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.16.5.jar) | - |
| 1.17.1 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.17.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.17.1.jar) | - |
| 1.18.2 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.18.2.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.18.2.jar) | - |
| 1.19.2 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.19.2.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.19.2.jar) | - |
| 1.20 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.20.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.20.jar) | - |
| 1.20.1 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.20.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.20.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.20.1.jar) |
| 1.20.4 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.20.4.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.20.4.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.20.4.jar) |
| 1.21 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.21.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.21.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.21.jar) |
| 1.21.1 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.21.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.21.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.21.1.jar) |
| 1.21.4 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.21.4.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.21.4.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.21.4.jar) |
| 1.21.8 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.21.8.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.21.8.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.21.8.jar) |
| 1.21.11 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-1.21.11.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-1.21.11.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-1.21.11.jar) |
| 26.1 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-26.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-26.1.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-26.1.jar) |
| 26.2 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-26.2.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-26.2.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-26.2.jar) |
| 26.3 | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-fabric-26.3.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-forge-26.3.jar) | [JAR](https://github.com/Worstek/ItemMetaCopier/releases/download/v1.0.0/ItemMetaCopier-neoforge-26.3.jar) |
