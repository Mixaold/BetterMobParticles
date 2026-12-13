# Runtime test 2 — Better Mob Particles (1.21–26.3, 6 consolidated jars)

Status: **COMPLETE** (2026-12-07 / verified 2026-12-14). Branch `multiversion`.

## Final jars (6 jars covering all 17 MC versions)

| Jar | `depends.minecraft` | `depends.fabric-api` | Java | Linkcheck |
|---|---|---|---|---|
| `bettermobparticles-1.0+1.21-1.21.1.jar` | `>=1.21 <=1.21.1` | `>=0.102.0` | 21 | 2/2 PASS (0 errors) |
| `bettermobparticles-1.0+1.21.2-1.21.3.jar` | `>=1.21.2 <=1.21.3` | `>=0.106.1` | 21 | 2/2 PASS (0 errors) |
| `bettermobparticles-1.0+1.21.4-1.21.8.jar` | `>=1.21.4 <=1.21.8` | `>=0.119.4` | 21 | 5/5 PASS (0 errors) |
| `bettermobparticles-1.0+1.21.9-1.21.11.jar` | `>=1.21.9 <=1.21.11` | `>=0.134.1` | 21 | 3/3 PASS (0 errors) |
| `bettermobparticles-1.0+26.1-26.1.2.jar` | `>=26.1 <=26.1.2` | `>=0.144.4` | 25 | 3/3 PASS (0 errors) |
| `bettermobparticles-1.0+26.2-26.3.jar` | `>=26.2 <=26.3` | `>=0.158.0` | 25 | 2/2 PASS (0 errors) |

Notes:
- Merged `1.21.4` + `1.21.5` + `1.21.6-1.21.8` into `1.21.4-1.21.8` (zero `//? if` boundaries inside range).
- Merged `1.21.9-1.21.10` + `1.21.11` into `1.21.9-1.21.11` (also replaced the old `~1.21.11` wildcard with an exact range).
- Extended to `26.1-26.1.2` and `26.2-26.3` (`Blocks.SULFUR` remains gated on `>=26.2`, `YELLOW_CONCRETE_POWDER` on `26.1-26.1.2`; Cloth Config moved to Modrinth maven).

## Rig test matrix (27/27 PASS, `MINECRAFT - TestRig\results\index.csv`)

- **Main scenario (`bettermobparticles.json`, join)**: **17/17 PASS** (40/40 checks each) across `1.21` through `1.21.11`, `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`.
- **Dedicated server boot (`server` mode, lowest version per jar)**: **6/6 PASS** (12/12 checks each) on `1.21`, `1.21.2`, `1.21.4`, `1.21.9`, `26.1`, `26.2`.
- **New mobs (`bettermobparticles-newmobs.json`, join)**: **3/3 PASS** (28/28 checks each) on `26.1`, `26.2`, `26.3`.
- **Happy ghast on merged jar (`bettermobparticles-happyghast.json`, join)**: **1/1 PASS** (27/27 checks) on `1.21.6` with `bettermobparticles-1.0+1.21.4-1.21.8.jar` (`results\1.21.6\bmp-happyghast-1.21.6\20261214-021011-447`).
- **Screenshots visually verified**: `kill-zombie.png` on `1.21.11` (merged `1.21.9-1.21.11` jar) and `26.3` (merged `26.2-26.3` jar) — blood particles render cleanly with no artifacts.
