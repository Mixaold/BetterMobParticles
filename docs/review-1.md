# Review 1 — Better Mob Particles multiversion port (1.21 … 1.21.11 + 26.2)

Reviewed: branch `multiversion`, `cef64da..d5eb9fd` (the port), against
`MINECRAFT - TestRig\docs\porting-playbook.md` and `docs\parity\bettermobparticles.md`.
Nothing was launched. Everything below comes from reading the code and from `javap` on the jars
Loom/Gradle had already downloaded, plus a Fabric Loader version-predicate test and a scratch
reference checker. The fixes are in the commit that adds this file.

**Verdict: ship-ready once the rig runs pass.** No crash or lost feature was found in the port. One
bug (double particles on every kill on 1.21/1.21.1) and three smaller problems were fixed. Two
things can only be proven in-game: the 1.21.1 mixin on MC **1.21** proper, and blood rendering on a
**1.21.9** client.

Severity scale: **Critical** = crash / won't load on a supported setup. **High** = visibly wrong
behaviour on a common action. **Medium** = wrong only in specific situations, or a crash that needs a
player mistake first. **Low** = metadata, docs or cosmetic.

## Findings

| # | Sev | Finding | Status |
|---|---|---|---|
| 1 | High | 1.21.1 mixin spawns a second wound on every killing blow | fixed |
| 2 | Medium | 1.21.1 mixin: "health lost" instead of Fabric's `damageTaken` (absorption/Resistance hits drew nothing) + per-entity field state | fixed |
| 3 | Medium | `~1.21.4` / `~1.21.5` let Fabric Loader load those jars on 1.21.5–1.21.11 (crash on 1.21.9+) | fixed |
| 4 | Low | Port notes and code comments said Fabric API never had AFTER_DAMAGE for 1.21.1. That is false. | fixed (docs) |
| 5 | Low | 26.2 jar differed from the baseline: `fabric-api >=0.161.0` (baseline `"*"`) and an extra empty mixin config | fixed |
| 6 | Info | The parity doc is wrong about which tagged mobs exist in 1.21.x, and about the particle-count slider range | noted for the rig / parity owner |

### 1 (High) — double wound on the killing blow, 1.21.1 node
**Evidence.** The old mixin used `@Inject(method="hurt", at=@At("RETURN"))` and fired whenever `hurt`
returned `true`. `javap -c` of the 1.21.1 `LivingEntity.hurt` shows `die(source)` is called inside
`hurt` (offset 685). The method still returns `bl3 == true` afterwards (offset 868). So on a lethal
hit `AFTER_DEATH` (registered on every node) spawned one wound, and the mixin then spawned a second
one. Fabric's real AFTER_DAMAGE skips dead entities (`if (!isDead())` in
`fabric-entity-events-v1` 1.8.0 `LivingEntityMixin#afterDamage`). On 1.21/1.21.1 every kill therefore
drew two bursts: 24 blood droplets instead of 12, and two barehand rolls.
**Fix.** The mixin was rewritten as a copy of Fabric API's own 1.21.1 AFTER_DAMAGE implementation.
It injects at `TAIL` with `CAPTURE_FAILHARD`, has the handler descriptor
`(class_1282;F;CallbackInfoReturnable;F;Z)V` (the same as Fabric's), skips `isDeadOrDying()`, and
calls `spawnWound(self, source, damageTaken, blocked)`. The full comparison table is in
`docs/port-notes.md` → "The one mixin".

### 2 (Medium) — wrong `damageTaken` / `blocked` source, 1.21.1 node
**Evidence.** The old mixin set `damageTaken = healthBefore - healthAfter`. Fabric passes the `amount`
parameter as vanilla left it at TAIL: after shield, freeze and helmet, but before armor, Resistance
and absorption (bytecode: `fload_2` → `AfterDamage.afterDamage(entity, source, dealt, amount,
blocked)`). The mod only tests `damageTaken <= 0`, so a hit fully soaked by absorption hearts, by
Resistance V or by armor spawned particles on every other node but not on 1.21.1. The same applied
to a totem save from 1 HP. `blocked` was taken from `isDamageSourceBlocked()` at HEAD, not from
vanilla's own local, and both values sat in `@Unique` entity fields, which a nested `hurt` on the
same entity would overwrite.
**Fix.** Same rewrite as finding 1: `damageTaken`, `baseDamageTaken` and `blocked` are the exact slots
Fabric captures (slot 2 param, slot 3 float, slot 4 boolean, checked with `javap -c`). No fields.

**Why a mixin at all.** The playbook floor for this node is `0.102.0+1.21` (the only Fabric API for MC
1.21), and it has no AFTER_DAMAGE. The 0.116.x+1.21.1 builds do have it and also run on 1.21, but
requiring them would raise the node's Fabric API floor, which the playbook forbids doing silently.
The mixin keeps the floor. Target check: `method_5643(class_1282, float)` exists in the 1.21.1
intermediary jar, has 6 `ireturn`s with TAIL at the last one, and Loom remapped `"hurt"` →
`method_5643` in the built jar. Other checks: the mixin config ships only in the 1.21.1 jar
(`required: true`, `JAVA_21`, `defaultRequire: 1`); AFTER_DAMAGE registration is compiled out only on
that node; if Fabric API 0.116.x is installed on 1.21.1, its own AFTER_DAMAGE fires too, but this mod
doesn't listen to it there, so nothing fires twice.

### 3 (Medium) — tilde ranges too wide
**Evidence.** I ran fabric-loader 0.19.3's own `VersionPredicate.parse(...)`. It reads `~1.21.4` as
matching 1.21.4, 1.21.5, 1.21.6, 1.21.8, 1.21.9, 1.21.10 and 1.21.11, and `~1.21.5` the same way from
1.21.5. `~1.21.11` and `~26.2` match only their own version. I also resolved the 1.21.4 jar against MC
1.21.10. It is missing `TextureSheetParticle` (`class_4003`), `Entity.level()` (`method_37908`) and
`position()` (`method_19538`). A player who put the 1.21.4 or 1.21.5 jar on 1.21.9+ would get a client
crash at init, and a server-side `NoSuchMethodError` on the first hit. That is an `Error`, so the mod's
`catch (Exception)` doesn't stop it. (On 1.21.5 through 1.21.8 those two jars happen to link cleanly.
That is useful evidence for a later node merge, but it is not a reason to claim those versions now.)
**Fix.** `mod.mc_compat = "1.21.4"` and `"1.21.5"` (exact).

### 4 (Low) — false justification in the notes
**Evidence.** `fabric-api-0.116.12+1.21.1` and `0.116.17+1.21.1` both contain
`ServerLivingEntityEvents.AFTER_DAMAGE` (`javap -p`) and declare `minecraft >=1.21- <1.21.2-`. The
port notes and code comments said the opposite. The mixin is still correct, for the reason given
under finding 2.
**Fix.** Rewrote the comments in `BetterMobParticlesMod`, `LivingEntityDamageMixin` and
`build.gradle.kts`, and rewrote port-notes rows #8/#10, "The one mixin" and version gap #3.

### 5 (Low) — 26.2 not identical to the baseline
**Evidence.** The baseline `fabric.mod.json` has `"fabric-api": "*"` and was built against
`0.158.0+26.2`. The port declared `>=0.161.0`, so 26.2 players on Fabric API 0.158–0.160 would have
been refused. Every jar also carried an empty `bettermobparticles.mixins.json` plus a `"mixins"` key.
That was harmless (Mixin 0.17.3 knows `JAVA_25`), but it was avoidable surface area.
**Fix.** The 26.2 node now compiles against `0.158.0+26.2` and declares `>=0.158.0`, the loosest floor
the playbook allows. The mixin config and the `"mixins"` key are generated only for the 1.21.1 node
(`build.gradle.kts` `hasMixins`). After the rebuild, the 26.2 jar compared with
`baseline\26.2\bettermobparticles-1.0.jar`:
- **Entries:** the baseline plus `compat/Compat.class` and `client/compat/ClientCompat.class`.
- **`fabric.mod.json`:** differs only in the `fabric-api` line.
- **Bytecode (`javap -p -c` on every class):** three changes, none of which changes behaviour:
  - `Compat.id` wraps `Identifier.fromNamespaceAndPath`;
  - `Compat.isType` wraps `LivingEntity.is(TagKey)`;
  - `ClientCompat.registerBloodParticle` wraps the same `ParticleProviderRegistry` call.
  `spawnWound` also changed from `private` to `public`. `BloodParticle`, the config and the screen are
  byte-identical.

### 6 (Info) — parity doc inaccuracies (not code bugs)
- The parity doc says copper_golem, happy_ghast and creaking don't exist in 1.21.x. The node mappings
  show otherwise:
  - `CREAKING` exists from the 1.21.3 node (experimental in 1.21.2 and 1.21.3);
  - `HAPPY_GHAST` exists from the 1.21.8 node (1.21.6+);
  - `COPPER_GOLEM` exists from the 1.21.10 node (1.21.9+).

  Only `sulfur_cube` is 26.2-only. The tags are `required: false`, so these mobs just start
  resolving. The rig should test them where they exist.
- F15 says the UI range is 0–64. The Cloth slider is 0–32 (the clamp on load is 0–64). This is
  unchanged from the original; it is not a port regression.

### Checked and OK (no change needed)
- **Parity F1–F27 / G1–G3.** Outside the compat delegations, the only logic diffs are the two
  gap stand-ins, and neither is reachable through vanilla content:
  - `SULFUR` → `YELLOW_CONCRETE_POWDER` below 26.2 (approved);
  - `WOOD` → `DARK_OAK_LOG` on the 1.21.1 node only (approved).

  Details:
  - Constants and tag JSONs are unchanged. `git diff cef64da` shows no change to any file under
    `data/`, `assets/`, `config/` or the screen / Mod Menu classes. The 14+14 lang keys are unchanged.
  - The count-0 one-packet-per-droplet `emit()` (G1) is untouched on every node.
  - `snapOntoSurface` (G2) and the barehand 0.4x / `barehandChance` logic (G3) are identical.
  - I read each node's `build/generated/stonecutter` sources. Every branch compiled as intended.
- **Client classes and common code.** Common code references no client class. Loom's split source
  sets enforce this at compile time. `ClientCompat` lives in `src/client`.
- **Per-hit cost.** The new mixin adds one `isDeadOrDying()` call plus `spawnWound`'s early returns
  per server-side hit. Nothing runs per tick. NaN is still guarded: `isFinite` checks the spray and
  position, `lengthSqr` guards the normalize.
- **Fabric API floors in the built jars:**
  - 1.21.1 `>=0.102.0`
  - 1.21.3 `>=0.106.1`
  - 1.21.4 `>=0.119.4`
  - 1.21.5 `>=0.128.2`
  - 1.21.8 `>=0.128.2` (from `0.128.2+1.21.6`)
  - 1.21.10 `>=0.134.1`
  - 1.21.11 `>=0.141.6`
  - 26.2 `>=0.158.0`

  Every node is compiled against the Fabric API of the lowest MC version in its range. All jars
  declare `java >=21` (26.2: `>=25`) and `cloth-config *`.
- **Version boundaries.** A scratch checker resolved every `net/minecraft` and Fabric API member each
  remapped jar references, including inherited abstract methods, against neighbouring versions'
  intermediary jars. Full list in port-notes → "Boundary check inside node ranges". In short:
  - Every jar resolves 100% against its own MC version plus its Fabric API floor.
  - The 1.21.8 jar resolves fully against **1.21.5**, so 1.21.6 and 1.21.7 are bracketed.
  - The 1.21.3 jar is missing only `CREAKING_HEART` against 1.21.1. It is in the Winter Drop id block,
    below the ids Fabric API 0.106.1+1.21.2 references, so it is present in 1.21.2.
  - The 1.21.10 jar against 1.21.8 is missing only the particle rework plus the re-issued
    `level()`/`position()`. Fabric API 0.134.1+1.21.9 uses `method_73183`/`method_73189`, the
    `SingleQuadParticle(ClientLevel,DDD,TextureAtlasSprite)` ctor and the reworked sprite manager, so
    the 1.21.8/1.21.9 split is right.
  - Not provable offline: that `ParticleProvider.createParticle` already takes `RandomSource` in
    **1.21.9**. Rig item below.
  - Name-only renames (Identifier) can't move a boundary on obfuscated nodes.

## What the rig must test

Conventions: `particleCount` = 12 (default); `RigBot` holds a sword via
`item replace entity RigBot weapon.mainhand with minecraft:iron_sword`. Spawn targets 3 blocks in
front of RigBot, e.g. `summon zombie ~ ~ ~3 {NoAI:1b,Tags:["v"]}`, with a fresh target per step.
Before each counted hit, `wait_ticks 90` so earlier droplets have died.

Blood lifetime is 55–67 ticks, so probe `particles {type:"bettermobparticles:blood"}` 2–3 ticks after
the hit. Expected droplet counts per hit:

| Hit | Particle | Count |
|---|---|---|
| sharp / projectile | blood | 12 |
| barehand (with `barehandChance` 1.0) | blood | 5 |
| blaze | flame | 4 |
| blaze | lava | 2 |
| iron golem | block (crumbs) | 12 |
| iron golem | crit | 5 |
| skeleton | block | 10 |
| breeze | small_gust | 7 |
| snow golem | snowflake | 12 |
| slime | item_slime | 12 |
| ghast / happy ghast | white_ash | 12 |
| copper golem | block | 8 |
| creaking | block | 10 |

Short-lived types (lava, crit, block, small_gust) should be probed with `>= 1` one tick after the hit.
Melee = `damage @e[tag=v,limit=1] 2 minecraft:player_attack by RigBot`. `by <entity>` makes that
entity the direct attacker, so the wound direction comes from RigBot's position.

Projectile:
1. `summon arrow ~2 ~3 ~3 {NoGravity:1b,Motion:[0d,0d,0.01d],Tags:["a"]}` (too slow to reach the
   target by itself, so it can't cause an extra real hit);
2. `damage @e[tag=v,limit=1] 2 minecraft:arrow by @e[tag=a,limit=1]`.

### A. Node 1.21.1 — run on MC **1.21** (Fabric API 0.102.0+1.21) AND MC **1.21.1** (0.116.17+1.21.1)
This is the only node that uses the mixin, and 1.21 is the unproven local layout.
1. **Boot.** Run `server` mode, then `join`. Mixin audit must be clean.
   `log_absent "InvalidInjectionException|LocalCapture|LivingEntityDamageMixin.*(fail|error)"`.
2. **Non-lethal sword hit** on a 20-HP zombie → blood == 12, not 24. On 1.21.1 this also proves
   there is no double firing alongside Fabric's own AFTER_DAMAGE.
3. **Killing blow (regression test for finding 1).**
   - `damage @e[tag=v] 19 minecraft:generic`, which has no attacker, so it must spawn no particles.
     Probe blood == 0.
   - `wait_ticks 90`, then a 5-damage `player_attack by RigBot` → the zombie dies, blood == **12**
     (the old build gave 24).
   - After `wait_ticks 30` (the death animation), `entity_count zombie` == 0.
4. **Absorption soak (finding 2).** `effect give @e[tag=v] minecraft:absorption 60 4`, then a
   2-damage sword hit → blood == 12. Health unchanged is fine; particles are expected, as on every
   other node.
5. **Resistance V.** `effect give @e[tag=v] minecraft:resistance 60 4`, then a sword hit →
   blood == 12.
6. **Invulnerability frames.**
   - Hit for 5 → 12.
   - After `wait_ticks 3`, hit for 3 (weaker, inside i-frames) → still 12 (no new burst).
   - After `wait_ticks 2`, hit for 8 (stronger) → 24.
7. **Invulnerable target.** Run `gamemode survival RigBot` first: a creative attacker bypasses
   `Invulnerable`. Then `summon zombie ... {Invulnerable:1b}` → sword hit → blood == 0. Switch back
   with `gamemode creative RigBot`.
   A `damage ... minecraft:in_fire` hit with no attacker → blood == 0.
8. **Arrow path (F3)** on a zombie → blood == 12.
9. **Barehand.**
   - With `barehandChance` 1.0 (config file, or `static_field` write if the rig supports it):
     empty hand → blood == 5.
   - With `barehandChance` 0 → 0.
10. **Enderman** (`does_not_bleed`) sword hit → 0 particles of any mod type.
11. **Optional, if the rig can hold `key.use`:** RigBot blocks with a shield while a zombie
    `damage ... by <zombie>` hits RigBot from the front → blood == 0. From behind → 12.

### B. Node 1.21.3 — MC 1.21.2 and 1.21.3 (first node on Fabric's AFTER_DAMAGE, `hurtServer` era)
1. Boot (`server`, `join`). Run A2, A3 and A8: 12 / 12 / 12.
2. On **1.21.2** with the Winter Drop experiment on (world created with `--dataPack` or the
   experiment toggle), summon a `creaking` and hit it → `particles minecraft:block >= 1`
   (creaking-heart crumbs). This proves `Blocks.CREAKING_HEART` exists on 1.21.2. Skip if the rig
   can't enable experiments; the ids argue it's safe.

### C. Nodes 1.21.4 and 1.21.5 (single version each)
1. Boot, then A2, A3 and A8.
2. Creaking hit → block particles ≥ 1.
3. **Negative test (finding 3):** launch the 1.21.4 jar on MC 1.21.5 → Fabric Loader must refuse with
   an "incompatible mod / requires minecraft 1.21.4" error. There must be no crash report from the
   game itself. The expected verdict is a clean dependency failure.

### D. Node 1.21.8 — MC 1.21.6, 1.21.7 (at least 1.21.6) and 1.21.8
1. Boot, then A2 and A3. On a **1.21.6 client**, a blood screenshot must show droplets (the
   `TextureSheetParticle` path on the low end of the range).
2. Summon a `happy_ghast` and hit it → `particles minecraft:white_ash` == 12, blood == 0.

### E. Node 1.21.10 — MC **1.21.9** (critical) and 1.21.10
1. On a **1.21.9 client** in `join` mode: sword hit on a zombie → blood == 12, and
   `log_absent "AbstractMethodError|NoSuchMethodError|NoClassDefFoundError"`. Take a screenshot 5
   ticks after the hit: red droplets visible and falling. This is the unproven
   `createParticle(..., RandomSource)` / `SingleQuadParticle.Layer` boundary.
2. Summon a `copper_golem` and hit it → `particles minecraft:block >= 1`, blood == 0.
3. Happy ghast → white_ash == 12.

### F. Node 1.21.11
Boot, then A2, A3, A8, plus the copper golem and happy ghast hits.

### G. 26.2 (baseline parity)
Run the full scenario with Fabric API **0.158.0+26.2** (the new floor) and with 0.161.0+26.2.
Summon a `sulfur_cube` and hit it → block particles ≥ 1.

### Every group — feature sweep (one run per group is enough)
- **F8** blaze → flame 4 and lava ≥ 1 in the same tick.
- **F9** iron golem → block ≥ 1 and crit ≥ 1.
- **F10** hit a breeze from the side → `small_gust` ≥ 1. To check it rises, give the rig a probe of
  particle velocity if it can.
- **F6** skeleton → block. Slime → item_slime. Snow golem → snowflake.
- **F11/F12** hit a zombie standing on a single snow layer (`setblock ~ ~ ~3 snow[layers=1]`), then
  `wait_ticks 40` and take a screenshot. Droplets must sit on the snow surface, not inside it.
- **F13** melee from the west vs. from the east: droplets must fly away from the attacker
  (screenshot pair).
- **F14** `enabled=false` in the config → 0.
- **F15** `particleCount=0` → 0.
- **F18** `melee.enabled=false` → a sword hit gives 0, an arrow gives 12.
- **F20** a corrupt config file boots with defaults, and the file is rewritten.
- **F22** `invoke_static BetterMobParticlesConfigScreen.create(null)` → `screen_class` is Cloth's
  screen.
- **F24** boot without Mod Menu.
- **Dedicated server** boot in `server` mode on every node. This proves common code never touches
  client classes.
