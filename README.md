# ⚔️ OmniCore+ (OmniCore Plus)

[![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen.svg)](https://minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-47.2.20+-orange.svg)](https://files.minecraftforge.net/)
[![Release](https://img.shields.io/github/v/release/kankrittapon/OmniCore-?label=OmniCore%2B%20Release&color=blue)](https://github.com/kankrittapon/OmniCore-/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**OmniCore+** is a dedicated RPG combat and modpack expansion mod for Minecraft 1.20.1 (Forge). Designed as the high-impact combat companion to [OmniCore](https://github.com/kankrittapon/OmniCore), OmniCore+ adds **target-bound 3D billboard floating combat text**, **air-swing wave slashes**, **13 immersive RPG status effects**, and **5 weapon archetype enchantments** tailored specifically for *Simply Swords* and *Apotheosis*.

---

## 🌟 Key Features

### 💥 1. Target-Bound 3D Floating Combat Text
- **Dynamic 3D Billboards:** Visual combat feedback (`CRITICAL!`, `BACK ATTACK!`, `EXPOSED!`, `SLASH!`, `COLOSSAL TREMOR!`) appears directly above the attacked entity's head.
- **Camera-Facing:** Billboards dynamically rotate in 3D world-space to face the player's camera at all angles.
- **Client-Side Scalability:** Full configuration toggle (ON/OFF) and scale adjustment slider ($0.5\times$ to $2.0\times$) in the in-game settings.
- **Zero Server Overhead:** Server sends lightweight coordinate packets; all rendering is handled locally by the client via Forge's `RenderLevelStageEvent`.

### 🌊 2. Multislash & Air-Swing Wave Slashes
- **Ranged Melee Slashes:** Left-clicking in the air or attacking targets unleashes a piercing fan-shaped wave of $2$ to $5$ slashes (up to 8 blocks reach).
- **Sweep Area Damage:** Deals scalable weapon damage to multiple enemies in front of the player.
- **Attack Cooldown Integration:** Automatically respects weapon attack speed and charge meters to prevent spamming.

### 🗡️ 3. Simply Swords Archetype Enchantments
Dedicated combat mechanics tailored for *Simply Swords* weapon classes:

| Enchantment | Compatible Weapons | Description | Max Level |
| :--- | :--- | :--- | :---: |
| **Iaido Step** | Katana, Rapier, Swords | Sprinting + Crouching (Shift) teleports 1.8 blocks directly behind your target for an instant Back Attack. | III |
| **Soul Harvest** | Scythe, Swords | Slaying enemies harvests souls to restore health (1–2 hearts) and grants +35% damage on your next hit. | III |
| **Flurry Dance** | Twinblade, Sai, Fast Blades | Consecutive rapid strikes build up attack speed (+8% per hit, up to +40% Haste). | III |
| **Colossal Tremor** | Claymore, Greathammer, Heavy | Ground smash / jump attacks emit a 4-block shockwave that knocks enemies upward and stuns them. | III |
| **Piercing Thrust** | Spear, Glaive, Halberds | Extends weapon reach by +2.0 blocks and ignores 30% of target armor. | III |

### 🛡️ 4. 8 Core RPG Enchantments
| Enchantment | Item Type | Mechanics | Max Level |
| :--- | :--- | :--- | :---: |
| **Multislash** | Swords, Axes | Fires 2–5 piercing wave slashes in a spread arc across 5–8 blocks. | III |
| **Shadow Edge** | Swords, Daggers | Increases Back Attack multiplier (up to $2.5\times$) and shortens stealth Exposed cooldown. | III |
| **Bastion Spikes** | Shields, Armor | Boosts damage reflection while blocking and reduces hunger exhaustion rate. | III |
| **Aerial Grace** | Boots, Leggings | Reduces airborne knockback and powers up mid-air double jumps. | III |
| **Pyretic Core** | Chestplate, Armor | Grants bonus health regeneration in lava and reduces steam damage in water. | III |
| **Eagle's Eye** | Helmets, Bows | Enhances sniper zoom focus and reduces peripheral vision darkening. | III |
| **Tesla Coil** | Weapons, Armor | Accumulates kinetic charge while moving to discharge chain lightning upon hitting foes. | III |
| **Bloodletter's Pact** | Weapons, Chestplate | Enhances Berserk lifesteal by +3% per level when HP is below 50%. | III |

### ⚙️ 5. Native Minecraft Options Integration & Auto-Save
- **In-Game Options Screen:** An `§6⚔️ OmniCore+...` button is injected directly into Minecraft's native `Options...` menu header.
- **Mods Menu Config:** Fully registered with Forge's `ConfigScreenHandler`, allowing access via `Mods` ➔ `OmniCore+` ➔ `Config`.
- **Instant Auto-Save:** Any toggles or scale changes immediately persist to `omnicore-plus.toml` without requiring a game restart.
- **Chat Command Alternative:** Type `/rpgsettings` or `/omnicoreplus settings` to open the configuration menu at any time.

### 🔮 6. Apotheosis Synergy
- All 13 enchantments feature custom `getMinCost()` and `getMaxCost()` formulas.
- Seamlessly integrates with Apotheosis enchanting tables, allowing high-tier enchanting (Eterna, Quanta, Arcana) to balance drop rates and enchantment levels properly.

---

## 💻 Commands

| Command | Permission | Description |
| :--- | :---: | :--- |
| `/rpgsettings` | Everyone | Opens the client-side RPG settings GUI (Floating text, scale, passives). |
| `/omnicoreplus settings` | Everyone | Alias for the RPG settings GUI. |

---

## 📥 Installation

1. Install **Minecraft Forge 1.20.1** (v47.2.20 or newer).
2. Download [`omnicore-plus-0.0.2-beta.jar`](https://github.com/kankrittapon/OmniCore-/releases/latest).
3. Place the `.jar` inside your Minecraft `.minecraft/mods` folder.
4. *(Optional but Recommended)* Install [OmniCore](https://github.com/kankrittapon/OmniCore) for server management, PvP duel toggles (`Alt+C`), and World Boss announcements.
5. *(Optional)* Install **Simply Swords** and **Apotheosis** for maximum weapon and enchanting synergy.

---

## 📄 License

OmniCore+ is distributed under the **MIT License**. Feel free to include this mod in any CurseForge, Modrinth, or custom modpack!
