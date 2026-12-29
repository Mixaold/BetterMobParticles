# Port notes — Better Mob Particles, 1.21 … 1.21.11 + 26.2

> Historical Fabric port. For current loader support and build targets, see the [README](../README.md) and [version matrix](../stonecutter.properties.toml).

Stonecutter multiversion port from the single-version 26.2 codebase. All 8 nodes build clean,
individually and together. This document is the record required by
`MINECRAFT - TestRig\docs\porting-playbook.md` step 5: node → range, every version condition
(file:line, what differs, verified how), version gaps, and open questions.

## Nodes → Minecraft range

| Stonecutter node | Minecraft range | Fabric API (compiled against, lowest of range) | Cloth Config | Mod Menu | Java |
|---|---|---|---|---|---|
| `1.21.1` | `>=1.21 <=1.21.1` | `0.102.0+1.21` | `15.0.140` | `11.0.4` | 21 |
| `1.21.3` | `>=1.21.2 <=1.21.3` | `0.106.1+1.21.2` | `16.0.143` | `12.0.1` | 21 |
| `1.21.4` | `1.21.4` (exact) | `0.119.4+1.21.4` | `17.0.144` | `13.0.4` | 21 |
| `1.21.5` | `1.21.5` (exact) | `0.128.2+1.21.5` | `18.0.145` | `14.0.2` | 21 |
| `1.21.8` | `>=1.21.6 <=1.21.8` | `0.128.2+1.21.6` | `19.0.147` | `15.0.2` | 21 |
| `1.21.10` | `>=1.21.9 <=1.21.10` | `0.134.1+1.21.9` | `20.0.149` | `16.0.1` | 21 |
| `1.21.11` | `~1.21.11` | `0.141.6+1.21.11` | `21.11.153` | `17.0.0` | 21 |
| `26.2` (vcsVersion / active) | `~26.2` | `0.158.0+26.2` | `26.2.155` | `20.0.2` | 25 |

Review 1 (`docs/review-1.md`) changed three things in this table: `1.21.4`/`1.21.5` were `~1.21.4`/
`~1.21.5`, which Fabric Loader reads as `>=1.21.x <1.22` (it would have loaded those jars on
1.21.9-1.21.11, where they crash - checked with fabric-loader 0.19.3's own `VersionPredicate`);
`~1.21.11` and `~26.2` only match their own version and stay. `26.2` is built against
`0.158.0+26.2` again - the Fabric API the original 26.2 release was built against - so its
declared floor is `>=0.158.0` (was `>=0.161.0`; the original declared `"*"`).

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
exactly except for two added classes, both required by the port and behavior-neutral on 26.2:
`net/bettermobparticles/compat/Compat.class` and `net/bettermobparticles/client/compat/ClientCompat.class`.
(Until review 1 a third one, an empty `bettermobparticles.mixins.json`, shipped on every node; the
mixin config and the `"mixins"` key of `fabric.mod.json` now exist only in the `1.21.1` jar.)
Review 1 re-checked this with `javap -p -c` on every baseline class: the only bytecode differences are
`Identifier.fromNamespaceAndPath` -> `Compat.id` (same call inside), `LivingEntity.is(TagKey)` ->
`Compat.isType` (same call inside), `ParticleProviderRegistry.getInstance().register` ->
`ClientCompat.registerBloodParticle` (same call inside), and `spawnWound` private -> public.
`fabric.mod.json` differs from the baseline only in `"fabric-api": ">=0.158.0"` (baseline `"*"`).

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
| 8 | `src/main/java/net/bettermobparticles/BetterMobParticlesMod.java:96-108` (`AFTER_DAMAGE` registration) | `net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DAMAGE` does not exist in `0.102.0+1.21`, the Fabric API floor this node is compiled against and declares (the only Fabric API for MC 1.21 proper; it declares `minecraft >=1.21- <1.21.1-`) | `>=1.21.2` registers the Fabric API event as before; `1.21.1` node skips it (mixin instead — see below) | `javap -p ServerLivingEntityEvents` on the nested `fabric-entity-events-v1` jar: field absent in `0.102.0+1.21`, **present** in `0.116.12+1.21.1` / `0.116.17+1.21.1` (module 1.8.0, declares `minecraft >=1.21- <1.21.2-`) and in `0.106.1+1.21.2` onward. (The original port notes said it was absent from the 0.116.x builds too - that was wrong; review 1.) |
| 9 | `src/main/java/net/bettermobparticles/BetterMobParticlesMod.java:123-125` (`spawnWound` visibility) | Changed `private static` → `public static` so `LivingEntityDamageMixin` (different package, `1.21.1` node only) can call it | All nodes (visibility-only change, no behavior difference) | Compiles identically everywhere; not a version condition, listed here because it exists only to support #10 |
| 10 | `src/main/java/net/bettermobparticles/mixin/LivingEntityDamageMixin.java` (whole file, `<1.21.2`) + `build.gradle.kts` `hasMixins` (mixin config / `fabric.mod.json` `"mixins"` key only in that jar) | New mixin, active on the `1.21.1` node only — see "The one mixin" below | `<1.21.2` (i.e. only the `1.21.1` node) | See below |
| 11 | `build.gradle.kts:36-53` (`org.jspecify:jspecify` dependency) | `org.jspecify.annotations.Nullable` (used in `WoundParticles.java:172`) resolved transitively on `26.2` and `1.21.11` but was a real "package does not exist" compile error on `1.21.10` | All nodes now declare `compileOnly("org.jspecify:jspecify:1.0.1")` explicitly instead of relying on transitive luck | Direct `javac` failure on `:1.21.10:compileJava` before the dependency was added |

## The one mixin (`LivingEntityDamageMixin`, `1.21.1` node only) — rewritten in review 1

This mod otherwise has **zero mixins** (unchanged from the original). The `1.21.1` node needs one
because it is compiled against, and declares, the Fabric API floor `0.102.0+1.21` (the playbook's
rule: the Fabric API of the lowest MC version in the range), and that build has no
`ServerLivingEntityEvents.AFTER_DAMAGE`. (`0.116.12/0.116.17+1.21.1` do have it and also run on
MC 1.21, so the alternative would have been raising this node's Fabric API floor - the playbook says
not to do that silently. The mixin keeps the floor and loses nothing.) `AFTER_DEATH` (killing blow,
F2) exists in `0.102.0+1.21` and is registered as on every other node.

The mixin is a copy of **Fabric API's own 1.21.1 implementation of AFTER_DAMAGE**
(`fabric-entity-events-v1` 1.8.0 inside `fabric-api-0.116.17+1.21.1`,
`net.fabricmc.fabric.mixin.entity.event.LivingEntityMixin#afterDamage`, read with `javap -p -v -c`):

```java
@Inject(method = "hurt", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILHARD)
private void bettermobparticles$afterDamage(DamageSource source, float damageTaken,
        CallbackInfoReturnable<Boolean> cir, float baseDamageTaken, boolean blocked) {
    if (self.isDeadOrDying()) return;                       // Fabric: if (!isDead())
    spawnWound(self, source, damageTaken, blocked);          // same args the AFTER_DAMAGE lambda passes
}
```

| | Fabric AFTER_DAMAGE on 1.21.1 | this mixin |
|---|---|---|
| target | `LivingEntity.damage` (yarn) = `method_5643` | `LivingEntity.hurt` = `method_5643` (remapped by Loom, checked in the built jar) |
| point | `@At("TAIL")` = the final `ireturn` (offset 868 of 6 returns) | same |
| early `return false` exits (invulnerable, client side, dead, fire resistance, weaker hit in i-frames) | not reached | not reached |
| dead/dying after the hit | skipped (AFTER_DEATH covers it) | skipped |
| `damageTaken` | the `amount` parameter slot at TAIL (after shield=0 / freeze x5 / helmet x0.75, before armor) | same slot |
| `baseDamageTaken` | first float local (slot 3, `float g = amount` copy of the original) | same |
| `blocked` | first boolean local (slot 4, vanilla's shield flag) | same |
| capture | `CAPTURE_FAILHARD` | same; handler descriptor `(class_1282;F;CallbackInfoReturnable;F;Z)V` identical to Fabric's |

Verified with `javap -p -c` on the 1.21.1 node's Mojang-named and intermediary Minecraft jars:
`public boolean hurt(DamageSource, float)` = `method_5643(class_1282, float)`, slot 3 `float`
(`fstore_3` at 80), slot 4 `boolean` (`istore 4` at 82), `die()` is called inside `hurt` (offset 685)
before the final return. Mixin config: `required: true`, `JAVA_21`, `defaultRequire: 1`, ships only in
the `1.21.1` jar.

What the first version of this mixin (HEAD health snapshot + `@At("RETURN")` + `return==true`) got
wrong, fixed in review 1: it fired on the killing blow too (the entity is dead but `hurt` returns
true), so every kill drew two bursts together with AFTER_DEATH; it used "health lost" instead of
Fabric's `damageTaken`, so hits fully soaked by absorption hearts / Resistance / armor drew nothing
on this node only; and it kept per-hit state in entity fields.

Still runtime-only (rig): MC **1.21** proper has no mapped jar in the local caches. Fabric API
0.116.x+1.21.1 declares 1.21 support with this identical `CAPTURE_FAILHARD` on the identical method,
which is strong evidence the locals are the same on 1.21, but only a 1.21 run proves it.

## Boundary check inside node ranges (review 1)

A node's jar runs on MC versions whose jars are not in the local caches (1.21, 1.21.2, 1.21.6,
1.21.7, 1.21.9). Checked by resolving every `net/minecraft/*` and Fabric API class/field/method the
remapped jars reference (and every inherited abstract method) against the intermediary jars of the
neighbouring versions (scratch tool `RefCheck.java`, java.lang.classfile):
- every node's jar resolves 100% against its own MC version + its Fabric API floor;
- `1.21.8` node vs MC **1.21.5**: 0 missing -> everything it uses existed before and after 1.21.6/1.21.7;
- `1.21.3` node vs MC 1.21.1: only `Blocks.CREAKING_HEART` (`field_54717`) missing; its id sits in the
  Winter Drop id block and Fabric API 0.106.1+1.21.2 references field ids up to 54961 -> present in 1.21.2;
- `1.21.10` node vs MC 1.21.8: missing = the particle rework (`SingleQuadParticle` sprite ctor,
  `SingleQuadParticle.Layer` `class_11941`, `getLayer`, 9-arg `createParticle`) plus `Entity.level()`/
  `position()` re-issued as `method_73183`/`method_73189`. Fabric API 0.134.1+1.21.9 (built against
  1.21.9) references `method_73183`/`method_73189`, extends `class_3940` with the
  `(ClientLevel,DDD,TextureAtlasSprite)` super ctor, and uses the reworked `class_11939` sprite
  manager; `class_11941`/`method_74255` lie below the highest ids it references -> the rework is in
  1.21.9. The `RandomSource` parameter of `createParticle` could not be proven offline (no 1.21.9
  artifact implements `ParticleProvider`): **rig must render blood on a 1.21.9 client**.
- Name-only renames (`ResourceLocation` -> `Identifier`, `Entity.is(TagKey)`) never reach an
  obfuscated node's runtime (the jar is intermediary), so they cannot move a boundary.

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
3. **`ServerLivingEntityEvents.AFTER_DAMAGE`** (`BetterMobParticlesMod.java:96-108`,
   `LivingEntityDamageMixin.java`) — not a vanilla-content gap: the event is missing from the
   `1.21.1` node's Fabric API floor `0.102.0+1.21` (it exists in later 1.21.1 builds, 0.116.x).
   Resolved, without raising the floor or dropping F1/F3/F4/F5, by a mixin that copies Fabric API's
   own 1.21.1 implementation of the event (see above). Approved in review 1 after that rewrite;
   runtime proof on MC 1.21 and 1.21.1 is still owed by the rig (`docs/review-1.md`).

Not a gap, but worth knowing for tests: the tagged mobs `creaking` (1.21.2+, experimental until
1.21.4), `happy_ghast` (1.21.6+) and `copper_golem` (1.21.9+) DO exist inside the 1.21.x range
(checked in each node's mappings); only `sulfur_cube` is 26.2-only. Their tag entries are
`"required": false`, so they simply start resolving on those versions.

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

- Runtime-only items (see `docs/review-1.md` "What the rig must test"): the `1.21.1` mixin on MC
  1.21 and 1.21.1, and blood rendering on a 1.21.9 client (`createParticle(..., RandomSource)`).
- Node-merge opportunities noted as unproven in `dependency-table.md` Q5 (e.g. folding `1.21.4` into
  the `1.21.3` node) were not attempted here — the task specified the 8-node set explicitly and nothing
  observed during this port suggests any of the 7 non-26.2 nodes are compatible enough to merge
  further (in fact `#4`/`#5`/`#8`/`#10` above show real API differences that land exactly at several
  of the existing node boundaries, which is evidence *against* further merging, not for it).
- `'var runDir: String' is deprecated` (Kotlin DSL warning from `loom { runConfigs.all { runDir = ... } }`)
  appears in every node's configure log, inherited from the TestRig PoC template as-is; cosmetic,
  does not fail any build, left unchanged per the PoC's own notes.
