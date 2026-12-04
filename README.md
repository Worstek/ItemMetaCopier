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
- **No external Fabric API required** — required modules are bundled inside the JAR.

## Downloads
Ready-to-use JARs are in [`versions/`](versions):

| Minecraft | Fabric | Forge |
| --- | --- | --- |
| 1.16.5 | ✅ | ✅ |
| 1.17.1 | ✅ | ✅ |
| 1.18.2 | ✅ | ✅ |
| 1.19.2 | ✅ | ✅ |
| 1.20 / 1.20.1 / 1.20.4 | ✅ | ✅ |
| 1.21 / 1.21.4 | ✅ | ✅ |
| 1.21.8 / 1.21.11 | ✅ | ✅ |
| 26.1 / 26.2 / 26.3 | ✅ | ✅ |
