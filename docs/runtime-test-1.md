# Runtime test 1 — Better Mob Particles multiversion rig run (IN PROGRESS)

Status as of 2026-09-23 20:40. **Paused for resource contention** (user started a heavy game on the
test PC) — no rig runs in progress, safe to resume any time via `E:\Prochee\Coding\MINECRAFT -
TestRig\rig.ps1`. Resume by reading this file + `E:\Prochee\Coding\MINECRAFT -
TestRig\results\index.csv` and continuing the matrix below. No Minecraft process was killed; the last
run finished normally before pausing.

## Scenario files (in `E:\Prochee\Coding\MINECRAFT - TestRig\scenarios\`, not a git repo)

- `bettermobparticles.json` — the main scenario, must run unchanged on every version 1.21-26.2. Covers
  all 8 required checks: melee kill = one burst (12), absorption-soaked hit still bleeds, non-lethal
  pig hit bleeds, arrow hit bleeds, 5 special-mob substitutes (blaze, iron_golem, skeleton, snow_golem,
  slime) + 2 does_not_bleed checks (armor_stand, enderman), a shield-blocked hit, and the Cloth Config
  screen via Mod Menu's `invoke_static`. 139 steps (prelude + `assert_no_errors` included).
- `bettermobparticles-happyghast.json` — bonus check (review-1.md finding 6): happy_ghast exists from
  1.21.6. Run only on the `1.21.6-1.21.8` jar (1.21.6/1.21.7/1.21.8).
- `bettermobparticles-newmobs.json` — bonus: happy_ghast + copper_golem (copper_golem exists from
  1.21.9). Run on the `1.21.9-1.21.10` jar, the `1.21.11` jar and the `26.2` jar.

## Scenario bugs found and fixed while validating on MC 1.21 (NOT mod bugs — read the run history in
`results\index.csv` for the exact FAIL text of each)

1. **`kill @e[type=!minecraft:player]` with zero matches throws "No entity was found" (success=false)**,
   which happened on the very first "clear arena" step (nothing spawned yet) and after any test whose
   target already died (e.g. after the lethal kill in test 1). Tried `execute if entity ... run kill
   ...` next — that made the callback never fire at all ("no result callback (parse error or unknown
   command)"), apparently because this rig's server-side command executor's `withCallback` doesn't see
   a result when a fork/redirect's condition is false (or possibly for `run` redirects in general).
   **Fix**: keep one persistent `minecraft:marker` entity tagged `keepalive`, planted once at the start
   and replanted immediately after every `kill @e[type=!minecraft:player]`, so that selector always has
   at least one guaranteed match and `kill` always succeeds. Cheap (marker has no AI/collision/render
   cost) and avoids relying on Brigadier fork/redirect callback semantics inside this rig entirely.
2. **`tp RigBot ~ ~ ~ facing entity @e[tag=...] eyes` produced badly upward-tilted screenshots** on
   every mob (zombie, pig, blaze — confirmed via the actual screenshot PNGs, not just a hunch): the
   target ended up cropped at the very bottom edge of frame, ~90% sky. Root cause not fully isolated
   (possibly an eye-height/anchor quirk specific to this rig's fake player, since even the rig's own
   pre-test `spawn.png` prelude screenshot shows the same upward tilt with zero custom commands
   issued) — not investigated further since a robust workaround exists and this is a rig/scenario
   concern, not the mod's. **Fix**: since every mob is always spawned at RigBot's own position + 3 on
   the world Z axis and RigBot never otherwise moves, replaced every aim command with the fixed
   `tp RigBot ~ ~ ~ 0 0` (yaw 0 = world +Z, pitch 0 = level) — no per-entity anchor involved. Confirmed
   by screenshot: `kill-zombie.png` now clearly shows the zombie corpse with red blood droplets
   scattered around it, well framed.
3. **Shield-block test false failure**: the `t6` zombie has real AI (needed so it can actually swing at
   RigBot) and was given a 20-tick "let it notice/close in" wait *before* the shield was raised — long
   enough for it to land a free, unblocked hit before blocking even started, producing leftover blood
   that made the very next "blocked ⇒ 0 particles" probe see `actual=5` instead of 0 (confirmed FAIL:
   `results\1.21\bettermobparticles\20260923-203132-361`). **Fix**: removed that wait; the shield is now
   raised (`press_key key.use holdTicks:100`) immediately after summon+face, before the zombie's AI has
   any window to land a hit.

All three were confirmed fixed by three successive re-runs on MC 1.21 (the previously "unproven local
layout" per review-1.md), ending in a clean PASS with the exact expected values (see table below).

## Matrix — jar × version × mode (from the task table)

| Jar | Versions (join) | Server (lowest) |
|---|---|---|
| `bettermobparticles-1.0+1.21-1.21.1.jar` | 1.21 ✅, 1.21.1 ⬜ | 1.21 ⬜ |
| `…+1.21.2-1.21.3.jar` | 1.21.2 ⬜, 1.21.3 ⬜ | 1.21.2 ⬜ |
| `…+1.21.4.jar` | 1.21.4 ⬜ | 1.21.4 ⬜ |
| `…+1.21.5.jar` | 1.21.5 ⬜ | 1.21.5 ⬜ |
| `…+1.21.6-1.21.8.jar` | 1.21.6 ⬜, 1.21.7 ⬜, 1.21.8 ⬜ | 1.21.6 ⬜ |
| `…+1.21.9-1.21.10.jar` | 1.21.9 ⬜ (critical, `AbstractMethodError` check), 1.21.10 ⬜ | 1.21.9 ⬜ |
| `…+1.21.11.jar` | 1.21.11 ⬜ | 1.21.11 ⬜ |
| `…+26.2.jar` | 26.2 ⬜ | 26.2 ⬜ |

Bonus scenarios (not yet run): `bettermobparticles-happyghast.json` on 1.21.6; `bettermobparticles-newmobs.json`
on 1.21.9, 1.21.11, 26.2.

✅ = done, PASS. ⬜ = not yet run. 21 main-scenario runs + 4 bonus runs = 25 total; 1 done so far.

## Result so far

| Jar | MC | Mode | Verdict | Result folder |
|---|---|---|---|---|
| `1.21-1.21.1` | 1.21 | join | **PASS** (40/40 checks, 139/139 steps) | `results\1.21\bettermobparticles\20260923-203336-933` |

Probe values on 1.21 (all matched the formulas derived from `WoundParticles.java` / review-1.md's
table exactly, no mod bug found):

| Check | Expected | Actual |
|---|---|---|
| t1 killing blow = one burst | 12 | 12 |
| t1 log_absent AbstractMethodError/NoSuchMethodError/NoClassDefFoundError | 0 | 0 |
| t1 zombie removed after death | 0 | 0 |
| t2 absorption-soaked hit still bleeds | 12 | 12 |
| t3 non-lethal pig hit bleeds | 12 | 12 |
| t4 arrow hit bleeds | 12 | 12 |
| t5a blaze lava embers | >=1 | 2 |
| t5a blaze flame | 4 | 4 |
| t5b iron golem block crumb | >=1 | 12 |
| t5b iron golem crit spark | >=1 | 5 |
| t5c skeleton bone crumb | >=1 | 12 (11 on the very first 1.21 PASS run — harmless cross-test `minecraft:block` residue from t5b, both are `>=1` threshold checks, not exact) |
| t5d snow golem snowflake | 12 | 12 |
| t5e slime item_slime | 12 | 12 |
| t5f armor_stand does_not_bleed | 0 | 0 |
| t5g enderman does_not_bleed | 0 | 0 |
| t6 shield-blocked hit | 0 | 0 |
| t6 unblocked control hit | >=1 | 5 (10 on the pre-fix run) |
| config screen class | contains clothconfig2 | `me.shedaniel.clothconfig2.gui.ClothConfigScreen` |

Screenshot sanity-checked by eye: `kill-zombie.png` (zombie corpse + scattered red droplets, well
framed), `blaze-hit.png` (flame + lava embers clearly visible), `config-screen.png` (Cloth Config
"Better Mob Particles" screen, Melee tab, sliders visible). All good.

No mod bugs found so far. The 1.21 node (the one node review-1.md flagged as unproven and carrying the
custom mixin) passed clean, including the double-wound regression check (12, not 24) and the
absorption-soak check that the mixin rewrite specifically targeted.

## Next steps on resume

1. Run `1.21.1` (same jar, join) — cheap, same node, confirms Fabric API 0.116.17 path too.
2. Run `1.21` server mode (lowest version for this jar).
3. Continue down the matrix table above in order; `-TimeoutSec 600` on every call (the full scenario
   took ~60-80s of scenario time but the run so far took up to ~295s wall-clock once when free commit
   memory was briefly low — the rig's own memory-wait logic handled that correctly, just costs time).
4. Pay special attention to 1.21.9 (`log_absent AbstractMethodError...` probe — the unproven
   `ParticleProvider.createParticle(..., RandomSource)` boundary) and to the 1.21.4/1.21.5 single-version
   nodes.
5. Run the two bonus scenarios where noted above.
6. If a run FAILs: check `verdict.json` + `client/report.json` first to tell scenario-bug vs mod-bug
   apart (see the 3 scenario bugs already found/fixed above for the pattern), fix scenario bugs and
   re-run, and for real mod bugs collect exact evidence (log lines, probe values, screenshot path) and
   continue with the rest of the matrix.
7. Finish by writing the full final version of this report (table + probe values per version +
   screenshots worth a human look + any suspected mod bugs with evidence) and give the final PASS/FAIL
   summary.
