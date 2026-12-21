<p align="center">
  <img src="media/banner.png" alt="Better Mob Particles — hit a mob, it throws off what it's made of" width="100%">
</p>

<p align="center">
  <a href="https://modrinth.com/mod/better-mob-particles"><img src="media/btn-modrinth.png" alt="Download on Modrinth" height="51"></a>
  <a href="https://github.com/Mixaold/BetterMobParticles/issues"><img src="media/btn-issues.png" alt="Report a bug" height="51"></a>
  <a href="https://app.lava.top/en/mixaold1337?tabId=donate"><img src="media/btn-donate.png" alt="Donate" height="51"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/loader-Fabric-dbd0b4?style=flat-square" alt="Fabric">
  <img src="https://img.shields.io/badge/minecraft-1.21%E2%80%9326.4-e3262f?style=flat-square" alt="Minecraft 1.21–26.4">
  <img src="https://img.shields.io/badge/side-client_or_both-1b1b20?style=flat-square" alt="Client-only or client and server">
  <img src="https://img.shields.io/badge/license-MIT-e3262f?style=flat-square" alt="MIT">
</p>

<p align="center"><b>English</b> · <a href="#русский">Русский</a></p>

---

## About

Hit a mob in vanilla and it flashes red for a moment. That's the whole feedback you get.

This mod makes hits look like hits. Whatever you hit throws off the stuff it's made of — blood from
flesh, bone chips from skeletons, sparks from a blaze, ash from a ghast, a puff of air from a breeze.
Blood flies out of the wound in the direction of the hit, falls, lands on the ground and slowly fades
away.

Works with any weapon from any mod, plus plain vanilla arrows and your bare fists.

## What comes out of what

| Mob | What flies out |
|---|---|
| Everything else, players included | Red blood |
| Skeletons | Bone chips |
| Blaze, magma cube, wither | Flame and lava embers |
| Iron golem | Iron chips and sparks |
| Copper golem | Copper chips |
| Snow golem | Snowflakes |
| Slime | Slime |
| Ghast, happy ghast | White ash |
| Breeze | A puff of air, straight up |
| Sulfur cube | Sulfur |
| Creaking | Wood chips |
| Armor stand, ender dragon, vex, allay, shulker, enderman | Nothing |

## When it happens

- **Arrow, trident or any projectile** — always
- **Sword, axe, pickaxe, shovel, hoe, trident, mace** — always
- **Bare fist, a block, a torch** — sometimes, and less of it

Nothing comes out if the hit was blocked by a shield, or from fall damage, fire, drowning and poison —
there is no wound to bleed from.

## Settings

**Mod Menu → Better Mob Particles → Settings.** How many particles, how long blood lies on the ground,
how far it sprays, and whether melee hits count at all. Everything can be turned off.

## Install

Needs [Fabric API](https://modrinth.com/mod/fabric-api) and
[Cloth Config](https://modrinth.com/mod/cloth-config). [Mod Menu](https://modrinth.com/mod/modmenu)
is optional — it just adds the settings button.

### Client vs Server

- **Client + Server (or Singleplayer / LAN) — Full experience:** server-authoritative wound particles
  synced to all players, with full support for custom server datapack tags (`bleeds_*`, `does_not_bleed`,
  `draws_blood`) for modded mobs and custom weapons.
- **Client only (Vanilla / Paper / Fabric server without the mod):** safe to join (never kicks, even on
  modded Fabric servers without this mod). Automatically switches to client-side fallback using vanilla
  damage-event packets: blood, bone chips, blaze embers, iron/copper sparks, slime, snowflakes, ghast ash,
  breeze air, creaking wood, and sulfur all work locally on melee hits, projectiles and killing blows.
  *Limitations without the server mod:* only visible to you (and other players with the mod), uses
  built-in vanilla mob/weapon rules and your local client settings (server datapacks do not apply; modded
  mobs default to red blood).
- **Server only (vanilla client without the mod):** **not supported.** Because this mod registers a custom
  `bettermobparticles:blood` particle type, if you install it on a Fabric server, players joining that
  server must also install it on their client (otherwise Fabric Registry Sync rejects the connection).

## Build

```
./gradlew build
```

The jar lands in `build/libs/`.

## License

[MIT](LICENSE).

---

<p align="center"><a href="#about">English</a> · <b>Русский</b></p>

## Русский

### О моде

Бьёшь моба в ванили — он на мгновение краснеет. Это вся обратная связь.

Мод делает так, что удар выглядит ударом. Из того, по кому ты попал, вылетает то, из чего он сделан:
кровь из плоти, костная крошка из скелета, искры из блейза, пепел из гаста, порыв воздуха из бриза.
Кровь вылетает из раны по направлению удара, падает, ложится на землю и медленно тает.

Работает с любым оружием из любого мода, а ещё с обычными стрелами и голыми кулаками.

### Из кого что летит

| Моб | Что вылетает |
|---|---|
| Все остальные, включая игроков | Красная кровь |
| Скелеты | Костная крошка |
| Блейз, лавовый куб, иссушитель | Пламя и угольки лавы |
| Железный голем | Крошка железа и искры |
| Медный голем | Крошка меди |
| Снежный голем | Снежинки |
| Слизень | Слизь |
| Гаст, дружелюбный гаст | Белый пепел |
| Бриз | Порыв воздуха, вверх |
| Серный куб | Сера |
| Скрипун | Древесная крошка |
| Стойка для брони, дракон Края, вредина, аллей, шалкер, эндермен | Ничего |

### Когда это происходит

- **Стрела, трезубец, любой снаряд** — всегда
- **Меч, топор, кирка, лопата, мотыга, трезубец, булава** — всегда
- **Кулак, блок, факел** — иногда и поменьше

Ничего не вылетает, если удар заблокировали щитом, а также от падения, огня, утопления и яда — там
нет раны.

### Настройки

**Mod Menu → Better Mob Particles → Настройки.** Сколько частиц, сколько кровь лежит на земле, как
далеко разлетается и считаются ли удары в ближнем бою. Всё можно выключить.

### Установка

Нужны [Fabric API](https://modrinth.com/mod/fabric-api) и
[Cloth Config](https://modrinth.com/mod/cloth-config). [Mod Menu](https://modrinth.com/mod/modmenu)
по желанию — он только добавляет кнопку настроек.

### Клиент и сервер — как работает в разных вариантах

- **Клиент + Сервер (или Одиночная игра / LAN) — полный режим:** серверные частицы ранений синхронизируются
  для всех игроков, работают кастомные серверные датапаки тегов (`bleeds_*`, `does_not_bleed`, `draws_blood`)
  для модовых мобов и оружия.
- **Только клиент (ванильный / Paper / Fabric-сервер без мода):** заходит спокойно и не кикает (даже на
  модовые Fabric-серверы без этого мода). Автоматически включается локальная адаптация по ванильным пакетам
  урона: кровь, кости, искры блейза и голема, медь, слизь, снежинки, пепел гаста, воздух бриза, древесина
  скрипуна и сера работают локально при ударах в ближнем бою, снарядах и добиваниях. *Ограничения без
  серверной части:* частицы видишь только ты (и игроки с этим модом), применяются встроенные правила для
  ванильных мобов/оружия и локальный конфиг клиента (серверные датапаки не действуют, модовые мобы по
  умолчанию кровоточат красным).
- **Только сервер (клиент без мода):** **не поддерживается.** Мод регистрирует собственный тип частицы
  `bettermobparticles:blood`, поэтому если поставить его на Fabric-сервер, он должен стоять и у клиентов —
  иначе Fabric Registry Sync не пустит клиента без мода на сервер.

### Сборка

```
./gradlew build
```

Готовый jar появится в `build/libs/`.

### Лицензия

[MIT](LICENSE).
