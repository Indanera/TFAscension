# Twilight Forest: Ascension

An add-on for **The Twilight Forest** (Minecraft 26.1.2, NeoForge) that finishes the empty Final Castle on the
Final Plateau. The castle gets its master, two mini-bosses, a garrison, lore and an endgame gear set. Ascension
builds on the castle Twilight Forest already generates and does not replace it.

![The Twilight Regent](src/main/resources/tfascension_logo.png)

## Requirements
- Minecraft **26.1.2**, NeoForge **26.1.2.130+**, Java 25
- The Twilight Forest **4.9+** for 26.1.2

## What it adds
**The Final Castle comes alive**
- *Keep*: the Trophy Hall with the **Pedestal of Ascension**, the yellow rune anchor and its guard, side rooms,
  Chronicle lecterns.
- *Bell tower* (TF's own "mini-boss 1" spot): the **Bellwarden**, the **Great Bell**, the blue rune anchor.
- *Dungeon*: a cell in every room with an **Imprisoned Soul**. Freeing souls grants the stacking **Blessing of Dawn**.
- *Forge* (TF's "mini-boss 2, gives talisman" spot): the **Gloamsmith**, who drops the **Regent's Talisman**,
  and the pink rune anchor.
- *Gazebo* on the keep roof: the violet dome the Talisman opens, and the **Regent's Throne**.
- A garrison spawning through the castle's own spawn zones: Rune Sentinels, Fieldweavers, Gloam Wisps,
  Hollow Courtiers.
- Seven pages of the **Regent's Chronicle**, zone loot, and an *Ascension* advancement branch in the TF tab.

**The Twilight Regent**, the final boss, fights in three phases:
- *Phase 1*: a scepter duel, with rune walls and summoned sentinels.
- *Phase 2*: he rises under the dome and borrows the powers of every rune anchor you left standing:
  lightning, a frost wave, and a mending ward crystal.
- *Phase 3*: an eclipse, with echoes of the forest's bosses. Each trophy on the Pedestal silences one of them.
  Last comes the Crown Fall: find cover.
- When he dies, dawn breaks: the dome opens for good and he drops his crown and trophy.

**Gear**
- **Dawn Regalia**: an upgrade of knightmetal armour at the smithing table. Every piece has its own effect,
  and the full set adds frost immunity and protection from the castle's masters.
- **Crown of the Regent**: night vision, plus one heart for every TF trophy you carry.
- **Eclipse Blade**, **Regent's Scepter** (rune barrier), **Bell Hammer** (area ring) and **Rune Bow**
  (lightning, frost or healing arrows).
- **Regent's Key**: a harder rematch for servers.

**The Gravewood** (Twilight Forest's Spooky Forest)
- *Lost Souls* drift between the trees. Lead them to a gravestone that still waits (pale soul light) to lay them
  to rest, for the Blessing of Dawn, experience and now and then a Soul Spark.
- *Carrion Crows* scatter when you blunder in; feed them, or bring them a bone, and they bring you a trinket.
- *Scarecrows* hang on their posts in the pumpkin patches. Once woken they only move while you aren't looking.
- Scattered graves, open graves with a chest, gibbets, candle stumps, spider egg sacs that hatch, and Ghostcap
  mushrooms. Falling ash and the occasional distant caw or creak, with thicker fog.
- *Forsaken Mausoleum*: a stone tomb over a crypt.
- *Sexton's Chapel*: a ruined chapel and bell tower above a churchyard, where **the Sexton** sleeps in the grave he dug.
  He throws grave earth, burrows to come up under you, and raises the dead, who shield him; put them down first.
  At half health the lights go out and he spreads rings of soulfire. He drops the **Sexton's Spade** and the
  **Grave Lantern**, which lets you lead three souls at once and shows nearby graves that still wait.

## Fixes to Twilight Forest
TF (4.8 and 4.9) places the Final Castle's second dungeon level and forge room at the wrong x coordinate, often
thousands of blocks away from the castle. Ascension corrects the coordinate. In castles that already generated
the wrong way, or that have no forge room, it places a fallback forge so the Talisman can always be obtained.

## Configuration
`config/tfascension-common.toml`:
- `regentHealth` (default 600);
- `hardModeMultiplier` (default 1.5).

## Building from source
```sh
./gradlew build             # jar in build/libs
./gradlew runData           # regenerate models, lang, loot, recipes, tags
```

## License
- **Code**: GNU LGPL v3.0 only. See `LICENSE` and `COPYING`.
- **Assets** (textures, skins, structure templates, lore texts): All Rights Reserved. See `LICENSE-ASSETS.md`.
- Files under `data/twilightforest/` and `assets/twilightforest/` only override Twilight Forest paths and contain no Twilight Forest content. See `NOTICE.md`.

## Credits
Made by Indanera. Twilight Forest is by the Twilight Forest team. This add-on is unofficial and not endorsed by them.
