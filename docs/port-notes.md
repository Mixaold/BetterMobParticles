# Port notes — Better Mob Particles, 1.21 … 1.21.11 + 26.2

Stonecutter multiversion port from the single-version 26.2 codebase. All 8 nodes build clean,
individually and together. This document is the record required by
`MINECRAFT - TestRig\docs\porting-playbook.md` step 5: node → range, every version condition
(file:line, what differs, verified how), version gaps, and open questions.

## Nodes → Minecraft range

| Stonecutter node | Minecraft range | Fabric API (compiled against, lowest of range) | Cloth Config | Mod Menu | Java |
|---|---|---|---|---|---|
| `1.21.1` | `>=1.21 <=1.21.1` | `0.102.0+1.21` | `15.0.140` | `11.0.4` | 21 |
| `1.21.3` | `>=1.21.2 <=1.21.3` | `0.106.1+1.21.2` | `16.0.143` | `12.0.1` | 21 |
| `1.21.4` | `~1.21.4` | `0.119.4+1.21.4` | `17.0.144` | `13.0.4` | 21 |
| `1.21.5` | `~1.21.5` | `0.128.2+1.21.5` | `18.0.145` | `14.0.2` | 21 |
| `1.21.8` | `>=1.21.6 <=1.21.8` | `0.128.2+1.21.6` | `19.0.147` | `15.0.2` | 21 |
| `1.21.10` | `>=1.21.9 <=1.21.10` | `0.134.1+1.21.9` | `20.0.149` | `16.0.1` | 21 |
| `1.21.11` | `~1.21.11` | `0.141.6+1.21.11` | `21.11.153` | `17.0.0` | 21 |
| `26.2` (vcsVersion / active) | `~26.2` | `0.161.0+26.2` | `26.2.155` | `20.0.2` | 25 |

Cloth Config / Mod Menu versions have no `+fabric` suffix in the real Maven coordinate (confirmed
against `maven.shedaniel.me`/`maven.terraformersmc.com` metadata directly — `dependency-table.md`'s
`+fabric` annotation was a column label, not part of the version string).

Jar naming (`versions/<node>/build/libs/`), all produced by the same build:
`bettermobparticles-1.0+1.21-1.21.1.jar`, `bettermobparticles-1.0+1.21.2-1.21.3.jar`,
`bettermobparticles-1.0+1.21.4.jar`, `bettermobparticles-1.0+1.21.5.jar`,
`bettermobparticles-1.0+1.21.6-1.21.8.jar`, `bettermobparticles-1.0+1.21.9-1.21.10.jar`,
`bettermobparticles-1.0+1.21.11.jar`, `bettermobparticles-1.0+26.2.jar`.

## Milestone A

The `26.2` node's jar entries match `MINECRAFT - TestRig\baseline\26.2\bettermobparticles.entries.txt`
exactly except for three added files, all required by the port and behavior-neutral on 26.2:
`net/bettermobparticles/compat/Compat.class`, `net/bettermobparticles/client/compat/ClientCompat.class`,
and `bettermobparticles.mixins.json` (ships with an empty `"mixins": []` array on every node except
`1.21.1` — see the mixin gap below — so it is a no-op resource on 26.2). Verified with `jar tf` +
`Compare-Object`; MANIFEST.MF was not diffed (expected to differ, allowed by the playbook).

## Version conditions / compat helpers

All boundaries below were found by the compiler (a real "cannot find symbol" from `javac`, not
assumed) and then pinned down precisely with `javap -p` against each node's actual mapped
Minecraft/Fabric API jar under `%USERPROFILE%\.gradle\caches\fabric-loom\` and
`%USERPROFILE%\.gradle\caches\modules-2\files-2.1\net.fabricmc.fabric-api\fabric-api\<version>\...\META-INF\jars\`.
None were guessed from training-data memory of post-1.21.6/26.x APIs, per the playbook's rule 3.

| # | File:line | What differs | Which versions | How verified |
|---|---|---|---|---|
| 1 | `src/main/java/net/bettermobparticles/compat/Compat.java:6-33` (`Compat.id`) | `net.minecraft.resources.ResourceLocation` renamed to `net.minecraft.resources.Identifier`; both have an identical `fromNamespaceAndPath(String,String)` factory | Rename lands exactly at the `1.21.11` node — `1.21.1`-`1.21.10` have `ResourceLocation`, `1.21.11`/`26.2` have `Identifier` | `javap -classpath <node>/minecraft-common.jar net.minecraft.resources.{Identifier,ResourceLocation}` run against all 7 obfuscated nodes' cached jars |
| 2 | `src/main/java/net/bettermobparticles/compat/Compat.java:46-54` (`Compat.isType`) | Which call compiles: `Entity.is(TagKey<EntityType<?>>)` directly (26.2 only) vs. `EntityType.is(TagKey<EntityType<?>>)` via `target.getType().is(tag)` (1.21.1-1.21.11) — the direct `getType().is(tag)` call fails on 26.2 with a wildcard-capture "cannot find symbol" the compiler reports on `EntityType<CAP#1>` | `>=26.2` uses `target.is(tag)`; `<26.2` uses `target.getType().is(tag)` | `javap -p net.minecraft.world.entity.Entity` on `1.21.11`'s jar shows only `is(Entity)`, no `is(TagKey)`; `javap -p net.minecraft.world.entity.EntityType` shows `is(TagKey<EntityType<?>>)` present. The 26.2-only wildcard-capture failure was hit directly by `javac` when both nodes were built together (see commit "Get 1.21.10 and 1.21.11 nodes green") |
| 3 | `src/client/java/net/bettermobparticles/client/compat/ClientCompat.java:29-39` (`ClientCompat.registerBloodParticle`) | Fabric API's client particle registry class: `net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry` (nested `PendingParticleFactory<T>`) vs. `ParticleProviderRegistry` (nested `PendingParticleProvider<T>`) | `>=26.2` uses `ParticleProviderRegistry`; every 1.21.x node (`0.102.0+1.21` through `0.141.6+1.21.11`) uses `ParticleFactoryRegistry` | Extracted `fabric-particles-v1-*.jar` from `META-INF/jars/` of every fabric-api coordinate in the dependency table and ran `jar tf` / `javap -p` against each — `ParticleFactoryRegistry.class` present in all 9 tested 1.21.x builds, `ParticleProviderRegistry.class` only in `0.161.0+26.2` |
| 4 | `src/client/java/net/bettermobparticles/client/particle/BloodParticle.java:6-11,29-33,38-43,69-79` (class hierarchy, ctor, render method) | `SingleQuadParticle` merged the sprite-handling API (`TextureAtlasSprite`-taking constructor, `sprite` field, `getLayer()`/`SingleQuadParticle.Layer`) that used to live on its `TextureSheetParticle` subclass (`pickSprite(SpriteSet)`, `getRenderType()`/`ParticleRenderType`) | Merge lands between the `1.21.8` and `1.21.10` nodes — `1.21.1`-`1.21.8` need `TextureSheetParticle`+`getRenderType()`; `1.21.10`/`1.21.11`/`26.2` already have the merged `SingleQuadParticle`+`getLayer()` | `javap -p net.minecraft.client.particle.{SingleQuadParticle,TextureSheetParticle}` against all 7 obfuscated nodes' `minecraft-clientonly.jar` — constructor list and presence/absence of `TextureSheetParticle` flips exactly at that boundary |
| 5 | `src/client/java/net/bettermobparticles/client/particle/BloodParticle.java:131-144` (`Provider.createParticle`) | `ParticleProvider<T>.createParticle(...)` gained a trailing `RandomSource random` parameter | Same `1.21.8`/`1.21.10` boundary as #4 (8-arg overload on `1.21.1`-`1.21.8`, 9-arg with `RandomSource` on `1.21.10`/`1.21.11`/`26.2`) | `javap -p net.minecraft.client.particle.ParticleProvider` against all 7 obfuscated nodes |
| 6 | `src/main/java/net/bettermobparticles/WoundParticles.java:72-78` (`SULFUR` effect constant) | `net.minecraft.world.level.block.Blocks.SULFUR` does not exist pre-26.2 | `>=26.2` uses `Blocks.SULFUR`; `<26.2` substitutes `Blocks.YELLOW_CONCRETE_POWDER` (see Version gaps) | `javap -p net.minecraft.world.level.block.Blocks \| grep SULFUR` against all 7 obfuscated nodes — absent everywhere; `YELLOW_CONCRETE_POWDER` confirmed present on `1.21.1` |
| 7 | `src/main/java/net/bettermobparticles/WoundParticles.java:81-91` (`WOOD` effect constant) | `net.minecraft.world.level.block.Blocks.CREAKING_HEART` does not exist on the `1.21.1` node | `>=1.21.3` uses `Blocks.CREAKING_HEART`; `1.21.1` substitutes `Blocks.DARK_OAK_LOG` (see Version gaps) | `javap -p net.minecraft.world.level.block.Blocks` against all 7 obfuscated nodes — absent only on `1.21.1`, present `1.21.3` onward |
| 8 | `src/main/java/net/bettermobparticles/BetterMobParticlesMod.java:100-108` (`AFTER_DAMAGE` registration) | `net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DAMAGE` does not exist in any Fabric API build ever published for Minecraft 1.21/1.21.1 | `>=1.21.2` registers the Fabric API event as before; `1.21.1` node skips it (mixin fallback instead — see Version gaps) | Extracted `fabric-entity-events-v1-*.jar` from every fabric-api coordinate 1.21-1.21.11 and ran `javap -p net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents` — `AFTER_DAMAGE` field absent from `0.102.0+1.21`, `0.116.12+1.21.1` and `0.116.17+1.21.1` (the newest ever published for 1.21.1), present from `0.106.1+1.21.2` onward |
| 9 | `src/main/java/net/bettermobparticles/BetterMobParticlesMod.java:123-125` (`spawnWound` visibility) | Changed `private static` → `public static` so `LivingEntityDamageMixin` (different package, `1.21.1` node only) can call it | All nodes (visibility-only change, no behavior difference) | Compiles identically everywhere; not a version condition, listed here because it exists only to support #10 |
| 10 | `src/main/java/net/bettermobparticles/mixin/LivingEntityDamageMixin.java` (whole file, `<1.21.2`) | New mixin, active on the `1.21.1` node only — see "The one mixin" below | `<1.21.2` (i.e. only the `1.21.1` node) | See below |
| 11 | `build.gradle.kts:36-53` (`org.jspecify:jspecify` dependency) | `org.jspecify.annotations.Nullable` (used in `WoundParticles.java:172`) resolved transitively on `26.2` and `1.21.11` but was a real "package does not exist" compile error on `1.21.10` | All nodes now declare `compileOnly("org.jspecify:jspecify:1.0.1")` explicitly instead of relying on transitive luck | Direct `javac` failure on `:1.21.10:compileJava` before the dependency was added |

## The one mixin (`LivingEntityDamageMixin`, `1.21.1` node only)

This mod otherwise has **zero mixins** (unchanged from the original — confirmed by the parity doc
and by every other node building without one). The `1.21.1` node is a genuine exception because
**Fabric API never shipped `ServerLivingEntityEvents.AFTER_DAMAGE` for Minecraft 1.21 or 1.21.1** —
checked against every Fabric API build ever published for those two Minecraft versions
(`0.102.0+1.21`, `0.116.12+1.21.1`, `0.116.17+1.21.1`, the latter being the newest release for
1.21.1 as of this port), none have it. Per the playbook's rule 1 ("nothing gets lost") and rule
about reporting a genuine Fabric API gap rather than silently narrowing the range, the fix is a
small mixin reproducing the event's observable effect directly against vanilla, not dropping F1/
F3/F4/F5 (every non-lethal-hit particle) on this node. `AFTER_DEATH` (the killing-blow path, F2) is
unaffected — it IS present in `0.102.0+1.21`.

`LivingEntityDamageMixin` (`@Mixin(LivingEntity.class)`) injects into `LivingEntity.hurt(DamageSource,
float)` (confirmed via `javap -p net.minecraft.world.entity.LivingEntity` on the 1.21.1 node:
`public boolean hurt(DamageSource, float)`, returns whether the hit was applied):
- `@Inject(method = "hurt", at = @At("HEAD"))` captures `getHealth()` and
  `isDamageSourceBlocked(source)` (both public on `LivingEntity` in 1.21.1, confirmed via `javap` —
  `isDamageSourceBlocked` is the same check vanilla's own `hurt()` uses internally, not a guess).
- `@Inject(method = "hurt", at = @At("RETURN"))` skips entirely if `hurt()` returned `false`
  (invulnerable/dead/creative/disallowed damage type — nothing happened, no wound to draw), then
  computes `damageTaken` as the actual health lost (pre-hurt health minus post-hurt health, clamped
  to ≥0) and calls `BetterMobParticlesMod.spawnWound(...)` with the captured `blocked` flag, wrapped
  in the same try/catch + `logOnce` pattern as the Fabric-API-driven call sites (preserves F25).

**Verified**: the mixin target method (`hurt(DamageSource, float)`) and both members it reads
(`getHealth()`, `isDamageSourceBlocked(DamageSource)`) all exist on the 1.21.1 node with the
expected signatures (`javap -p`), and the `1.21.1` node compiles clean with this mixin included
(class file present in the built jar, `bettermobparticles.mixins.json`'s `"mixins"` array correctly
contains `"LivingEntityDamageMixin"` only on that node, empty everywhere else — checked by
extracting and reading the built jars directly).

**Not verified (flagged for the rig)**: this mixin's *runtime* behavior. `damageTaken` here is a
real health-before/after diff (arguably more faithful than Fabric API's own internal working value,
which is a mid-computation local, but still a different code path than every other node uses) and
`blocked` comes from `isDamageSourceBlocked` called at `HEAD` rather than wherever vanilla's own
`hurt()` internally re-derives it — if shield-blocking state could theoretically change between
`HEAD` and the point vanilla itself checks it within the same call, this could diverge. No Minecraft
was launched from this session (out of scope per the task); the separate rig should specifically
exercise F1/F3/F4/F5 on the `1.21.1` node (melee hit, bare-hand hit, shield-blocked hit, arrow hit)
to confirm parity, since this is the only node whose damage hook does not go through the exact same
Fabric API code path as the other seven.

## Version gaps

Per the playbook: "If vanilla genuinely lacks something on an old version... gate it with a version
condition and write it here — a reviewer must approve every gap." Three gaps, all involving content
added to vanilla or Fabric API after a node's target Minecraft/Fabric API version, none removing any
tag, constant, or code path — only substituting a stand-in so the mechanism stays wired up on old
versions per the parity doc's explicit instruction not to delete dormant future-proofing:

1. **`Blocks.SULFUR`** (`WoundParticles.java:72-78`) — the `sulfur_cube` mob and its themed block
   don't exist on any node except `26.2`. `bleeds_sulfur` tag dispatch is unreachable through
   built-in vanilla content pre-26.2 (the entity type doesn't resolve), but a datapack could still
   route an *existing* 1.21.x mob into that tag by hand, so the effect is kept alive with
   `Blocks.YELLOW_CONCRETE_POWDER` (a long-existing, thematically close "yellow powder" block) as
   the visual stand-in on `<26.2`, rather than deleting the effect or the tag.
2. **`Blocks.CREAKING_HEART`** (`WoundParticles.java:81-91`) — same reasoning, narrower range: only
   the `1.21.1` node lacks it (creaking content starts at Minecraft 1.21.2/1.21.3). Stand-in:
   `Blocks.DARK_OAK_LOG`.
3. **`ServerLivingEntityEvents.AFTER_DAMAGE`** (`BetterMobParticlesMod.java:100-108`,
   `LivingEntityDamageMixin.java`) — not a vanilla-content gap but the same category of "genuinely
   missing on an old version": Fabric API never published this event for Minecraft 1.21/1.21.1.
   Reported here rather than silently narrowing the `1.21.1` node's range or dropping F1/F3/F4/F5 on
   it; resolved with the mixin fallback described above. **This is the one gap most worth a second
   look from a reviewer** — the other two are cosmetic substitutions for content that cannot appear
   in-game on those versions anyway, but this one changes *how* the core damage hook is wired on one
   node, and its runtime correctness hasn't been exercised (see "Not verified" above).

No other version gaps were found. Every other vanilla API/block/particle-type surface the mod
touches (`ParticleTypes.SMALL_GUST`, `WHITE_ASH`, `Blocks.RAW_COPPER_BLOCK`, `BlockState.getShape`,
`DamageSource.getDirectEntity`, `LivingEntity.getMainHandItem/getBbHeight/getBbWidth`,
`ServerLevel.sendParticles` 8-arg overload, `ItemStack.is(TagKey<Item>)`, Cloth Config's
`ConfigBuilder`/`ConfigCategory`/`ConfigEntryBuilder` API, Mod Menu's `ConfigScreenFactory`/
`ModMenuApi`) compiled identically across all 8 nodes with no condition needed — confirmed by every
node building clean together in one Gradle invocation.

## Data-pack tag references (item/entity tags)

`draws_blood.json`'s vanilla tag references (`#minecraft:enchantable/sharp_weapon`,
`#minecraft:enchantable/trident`, `#minecraft:enchantable/mace`, `#minecraft:pickaxes`,
`#minecraft:shovels`, `#minecraft:hoes`) and `bleeds_bone.json`'s `#minecraft:skeletons` were
checked directly against the **oldest** node's vanilla data (`jar tf` on
`%USERPROFILE%\.gradle\caches\fabric-loom\1.21.1\minecraft-merged.jar`, which bundles `data/`) —
all seven referenced tag files exist on 1.21.1, including `enchantable/mace.json`. All other tag
files (`bettermobparticles:*`) already carry `"required": false` on every non-vanilla entry, per the
original source; this was not changed.

## Open questions / anything uncertain

- The mixin fallback (gap #3 above) is the main open item — see "Not verified (flagged for the rig)".
- Node-merge opportunities noted as unproven in `dependency-table.md` Q5 (e.g. folding `1.21.4` into
  the `1.21.3` node) were not attempted here — the task specified the 8-node set explicitly and nothing
  observed during this port suggests any of the 7 non-26.2 nodes are compatible enough to merge
  further (in fact `#4`/`#5`/`#8`/`#10` above show real API differences that land exactly at several
  of the existing node boundaries, which is evidence *against* further merging, not for it).
- `'var runDir: String' is deprecated` (Kotlin DSL warning from `loom { runConfigs.all { runDir = ... } }`)
  appears in every node's configure log, inherited from the TestRig PoC template as-is; cosmetic,
  does not fail any build, left unchanged per the PoC's own notes.
