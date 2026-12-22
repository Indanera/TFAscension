# Notice

Twilight Forest: Ascension
Copyright (c) 2026 Indanera

- Code: GNU Lesser General Public License v3.0 only (`LICENSE`, together with the GNU GPL v3.0 in `COPYING`).
- Assets: All Rights Reserved (`LICENSE-ASSETS.md`).

## Twilight Forest

This add-on depends on **The Twilight Forest** by the Twilight Forest team (https://github.com/TeamTwilight/twilightforest).
It does not bundle Twilight Forest code, textures, sounds or structure templates. Ascension is unofficial and not
endorsed by the Twilight Forest team.

Twilight Forest licenses its code under the GNU LGPL v2.1, its non-code assets under Creative Commons
Attribution-NonCommercial-ShareAlike 4.0 International, and keeps its sounds and structure templates All Rights Reserved.

Ascension does not ship a copy of Twilight Forest's Final Castle structure file. Its garrison spawn lists and hint
book are set at runtime by Ascension's own code (`CastleSpawns` and two mixins).

The following files sit at Twilight Forest resource paths, so they override Twilight Forest's files. They contain no
Twilight Forest content:

- `src/main/resources/data/twilightforest/twilight/template_definition/final_castle/temp/bell_tower.json`,
  `gazebo.json` and `large_tower.json` are emptied, so Twilight Forest's placeholder templates are not used.
  Ascension's own templates take their place.
- `src/main/resources/assets/twilightforest/lang/en_us.json`, `ru_ru.json`, `uk_ua.json` and `pl_pl.json` replace the title and description of
  Twilight Forest's `progression_end` advancement. The replacement text is Ascension's own.
- `src/main/resources/assets/twilightforest/textures/map/decorations/final_castle.png` replaces the Final Castle icon
  on Twilight Forest's magic maps. The image is Ascension's own drawing.

Ascension's structure templates include the jigsaw connector settings (connector name and target, such as `twilightforest:final_castle/bridge`) of Twilight Forest's
placeholder templates, so that Twilight Forest places them where its placeholders were. These templates contain no
other Twilight Forest content.
