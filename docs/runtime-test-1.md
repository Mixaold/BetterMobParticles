# Runtime test 1 — Better Mob Particles multiversion rig run

Status: **COMPLETE**. All 25 planned rig runs (21 main-scenario + 4 bonus) finished, all PASS, no mod
bugs found. Scenario: `E:\Prochee\Coding\MINECRAFT - TestRig\scenarios\bettermobparticles.json` (+ two
bonus scenarios), not a git repo — kept there per the task, only this report is committed here.

## Result matrix

| Jar | MC | Mode | Verdict | Result folder (under `MINECRAFT - TestRig\results\`) |
|---|---|---|---|---|
| `1.21-1.21.1` | 1.21 | join | PASS | `1.21\bettermobparticles\20260924-015008-853` |
| `1.21-1.21.1` | 1.21.1 | join | PASS | `1.21.1\bettermobparticles\20260924-015127-866` |
| `1.21-1.21.1` | 1.21 | server | PASS | `1.21\bettermobparticles\20260924-013332-426` |
| `1.21.2-1.21.3` | 1.21.2 | join | PASS | `1.21.2\bettermobparticles\20260924-015246-073` |
| `1.21.2-1.21.3` | 1.21.3 | join | PASS | `1.21.3\bettermobparticles\20260924-015405-380` |
| `1.21.2-1.21.3` | 1.21.2 | server | PASS | `1.21.2\bettermobparticles\20260924-014126-724` |
| `1.21.4` | 1.21.4 | join | PASS | `1.21.4\bettermobparticles\20260924-015524-037` |
| `1.21.4` | 1.21.4 | server | PASS | `1.21.4\bettermobparticles\20260924-014319-674` |
| `1.21.5` | 1.21.5 | join | PASS | `1.21.5\bettermobparticles\20260924-014827-462` |
| `1.21.5` | 1.21.5 | server | PASS | `1.21.5\bettermobparticles\20260924-015643-382` |
| `1.21.6-1.21.8` | 1.21.6 | join | PASS | `1.21.6\bettermobparticles\20260924-015710-619` |
| `1.21.6-1.21.8` | 1.21.7 | join | PASS | `1.21.7\bettermobparticles\20260924-015833-564` |
| `1.21.6-1.21.8` | 1.21.8 | join | PASS | `1.21.8\bettermobparticles\20260924-015953-814` |
| `1.21.6-1.21.8` | 1.21.6 | server | PASS | `1.21.6\bettermobparticles\20260924-020117-943` |
| `1.21.9-1.21.10` | **1.21.9** (critical) | join | PASS | `1.21.9\bettermobparticles\20260924-161359-259` |
| `1.21.9-1.21.10` | 1.21.10 | join | PASS | `1.21.10\bettermobparticles\20260924-161538-426` |
| `1.21.9-1.21.10` | 1.21.9 | server | PASS | `1.21.9\bettermobparticles\20260924-161703-978` |
| `1.21.11` | 1.21.11 | join | PASS | `1.21.11\bettermobparticles\20260924-161733-306` |
| `1.21.11` | 1.21.11 | server | PASS | `1.21.11\bettermobparticles\20260924-161900-999` |
| `26.2` | 26.2 | join | PASS | `26.2\bettermobparticles\20260924-162202-508` |
| `26.2` | 26.2 | server | PASS | `26.2\bettermobparticles\20260924-162338-367` |
| bonus: `bettermobparticles-happyghast.json` | 1.21.6 (`1.21.6-1.21.8` jar) | join | PASS | `1.21.6\bettermobparticles-happyghast\20260924-162406-057` |
| bonus: `bettermobparticles-newmobs.json` | 1.21.9 (`1.21.9-1.21.10` jar) | join | PASS | `1.21.9\bettermobparticles-newmobs\20260924-162457-968` |
| bonus: `bettermobparticles-newmobs.json` | 1.21.11 | join | PASS | `1.21.11\bettermobparticles-newmobs\20260924-162549-669` |
| bonus: `bettermobparticles-newmobs.json` | 26.2 | join | PASS | `26.2\bettermobparticles-newmobs\20260924-162645-681` |

Every main-scenario join run passed all 40 checks (139/137 scenario steps incl. prelude/`assert_no_errors`);
every server run passed all 12 boot-only checks; every bonus run passed 27-28 checks. Full history of
every attempt (including the ones that failed on scenario bugs, listed below, before the fix) is in
`results\index.csv`.

## Scenario bugs found and fixed (NOT mod bugs)

1. **`kill @e[type=!minecraft:player]` with zero matches throws "No entity was found"** (success=false) —
   hit on the very first "clear arena" (nothing spawned yet) and after any test whose target already
   died. Tried `execute if entity ... run kill ...` next — the callback never fired at all ("no result
   callback"), apparently because this rig's server-side command executor's result callback isn't
   invoked for a `run` redirect whose `if` condition is false (possibly for any `run` redirect).
   **Fix**: keep one persistent `minecraft:marker` entity tagged `keepalive`, planted once at the start
   and replanted immediately after every `kill @e[type=!minecraft:player]`, so the selector always has
   at least one guaranteed match.
2. **`tp RigBot ~ ~ ~ facing entity @e[tag=...] eyes` produced badly upward-tilted screenshots** on every
   mob — confirmed via the actual PNGs (target cropped at the very bottom edge, ~90% sky). Even the
   rig's own pre-test `spawn.png` prelude screenshot (zero custom commands issued) showed the same
   tilt, so this looks like a rig/fake-player quirk, not something in the mod. **Fix**: since every mob
   is always spawned at RigBot's own position + 3 on the world Z axis and RigBot never otherwise moves,
   replaced every aim command with a fixed `tp RigBot ~ ~ ~ 0 0` (yaw 0 = world +Z, pitch 0 = level).
3. **Shield-block test unreliable with a live AI zombie**: a real hostile zombie placed adjacent to
   RigBot never landed a single hit even over 100+ ticks standing right next to RigBot (confirmed by
   full, undamaged health bar in the `shield-before`/`shield-after` screenshots of the failing runs) —
   whatever the reason (AI target-acquisition/sensor cadence in this harness), relying on it made both
   the "blocked" and "control" checks vacuous or flaky (one run showed a real hit landing, others showed
   none at all). **Fix**: replaced the live attacker entirely with two independent, physics-driven
   `minecraft:arrow` entities fired from the front on a fixed trajectory (`Motion:[0,0,-0.5]`, no `/damage`
   command involved) timed to arrive ~12-15 ticks into the shield hold — genuinely autonomous collisions,
   not scripted hits, so blocking is tested for real. `minecraft:resistance` (amplitude 4 = 100% damage
   reduction) is applied to RigBot beforehand so the unblocked control arrow can never threaten its
   survival; per review-1.md finding 2 this does not affect the mod's own pre-resistance `damageTaken`,
   confirmed by the "Not Today, Thank You" (block-with-shield) advancement and a full, undamaged health
   bar appearing together in the `shield-after` screenshots.
4. **1-HP (`Health:1.0f`) zombie in the "one kill = one burst" test died before the scripted killing blow**
   on MC 1.21.2 and MC 26.2 specifically (command failed: "No entity was found" when trying to damage it
   5-9 ticks after spawn) — most likely daylight/sunlight burning (undead mobs standing in direct noon
   sun with no helmet); a `leather_helmet` was added to the summon NBT as a first fix but the failure
   still reproduced on 26.2, suggesting that version's newer item/NBT format may not have equipped it the
   same way. **Fix**: dropped the fragile `Health:1.0f` pre-set entirely — the zombie now keeps its
   default 20 HP and the killing blow uses 25 damage (`> ` any plausible default health), which is lethal
   regardless of a tick or two of incidental environmental damage first. Since `AFTER_DEATH` always calls
   `spawnWound(entity, source, 1.0F, false)` regardless of the exact damage amount, this doesn't change
   what the check is actually proving (still an exact `== 12` check).

All four were found and fixed while iterating on MC 1.21 (and, for #4, additionally on 1.21.2 and 26.2)
before trusting the rest of the matrix; every fix was re-verified with a subsequent PASS before moving on
(see `results\index.csv` for the fail→fix→pass sequence, e.g. 1.21 was run 5 times total as fixes landed).

## Probe values (identical across every one of the 13 jar×version combinations — spot-checked directly, not assumed)

| Check | Expected | Actual (all 13 combos) |
|---|---|---|
| t1 killing blow = one burst (finding-1 regression) | `== 12` | **12** everywhere |
| t1 `log_absent` AbstractMethodError/NoSuchMethodError/NoClassDefFoundError | `== 0` | 0 |
| t1 zombie removed after death | `== 0` | 0 |
| t2 absorption-soaked hit still bleeds | `== 12` | 12 |
| t3 non-lethal pig hit bleeds | `== 12` | 12 |
| t4 arrow hit bleeds | `== 12` | 12 |
| t5a blaze lava embers | `>= 1` | 2 |
| t5a blaze flame | `== 4` | 4 |
| t5b iron golem block crumb | `>= 1` | 12 |
| t5b iron golem crit spark | `>= 1` | 5 |
| t5c skeleton bone crumb | `>= 1` | 10-13 (harmless — same `minecraft:block` registry id as t5b's iron-golem crumbs; both are `>=1` threshold checks specifically because this type is short-lived and can carry over a few leftover particles, not an exact check, so this is not a bug) |
| t5d snow golem snowflake | `== 12` | 12 |
| t5e slime item_slime | `== 12` | 12 |
| t5f armor_stand does_not_bleed | `== 0` | 0 |
| t5g enderman does_not_bleed | `== 0` | 0 |
| t6 shield-blocked arrow hit | `== 0` | **0 everywhere** (real physics-driven arrow, shield genuinely raised) |
| t6 unblocked control arrow hit | `>= 1` | **12 everywhere** (deterministic since arrows are always "sharp", unlike melee's `barehandChance`) |
| config screen opens (Cloth Config) | contains `clothconfig2` | `me.shedaniel.clothconfig2.gui.ClothConfigScreen` |
| bonus: happy_ghast white_ash (1.21.6, 1.21.9, 1.21.11, 26.2) | `== 12` | 12 |
| bonus: copper_golem block crumb (1.21.9, 1.21.11, 26.2) | `>= 1` | matched |

**No mod bugs found.** The 1.21/1.21.1 node (the one review-1.md flagged as unproven, carrying the custom
`LivingEntityDamageMixin`) passed clean on both real versions, including the double-wound regression
check (12, not 24) and the absorption-soak check the mixin rewrite specifically targeted. The 1.21.9
boundary (`ParticleProvider.createParticle(..., RandomSource)`, the other item review-1.md flagged as
unprovable offline) rendered blood correctly with zero `AbstractMethodError`/`NoSuchMethodError`/
`NoClassDefFoundError` anywhere in the log.

## Screenshots worth a human-quality look

| Path (under `MINECRAFT - TestRig\results\`) | What it shows |
|---|---|
| `1.21\bettermobparticles\20260924-015008-853\client\screenshots\kill-zombie.png` | Dead zombie with red blood droplets scattered around it, well framed, on the previously-unproven 1.21 mixin node — this is the fixed one-burst-of-12 evidence. |
| `1.21.9\bettermobparticles\20260924-161359-259\client\screenshots\kill-zombie.png` | Same check on the critical 1.21.9 boundary — blood renders correctly (droplets + XP orb visible), confirming the `RandomSource` particle-provider change didn't break rendering. |
| `1.21\bettermobparticles\20260924-015524-037\client\screenshots\blaze-hit.png` *(also present in every version's own run folder)* | Blaze dual-effect hit: flame + lava embers both clearly visible together. |
| `1.21\bettermobparticles\20260924-015008-853\client\screenshots\shield-after.png` | RigBot at full, undamaged health with the **"Not Today, Thank You"** (blocked an attack with a shield) advancement toast on screen, spent arrows on the ground from the physics-driven shield test — direct evidence the blocking mechanic engaged for real. |
| `1.21\bettermobparticles\20260924-015008-853\client\screenshots\config-screen.png` *(also in every run)* | Cloth Config "Better Mob Particles" screen opened via `invoke_static`, Melee tab, sliders/toggles visible and readable. |

## Conclusion

25/25 rig runs PASS. No suspected mod bugs. All scenario issues encountered were rig/scenario-side
(command selector edge cases, a camera-aim quirk, AI-timing unreliability in this harness, and one
version-specific NBT/environmental interaction) and are documented and fixed above.
