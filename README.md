<p align="center">
  <img src="media/banner.png" alt="Better Mob Particles — hit a mob, it throws off what it's made of" width="100%">
</p>

**[v1.2.0 · Download by Minecraft version / Скачать под свою версию](VERSIONS.md)** · [Install](#install) · [Установка](#установка) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/better-mob-particles)

<p align="center">
  <a href="https://github.com/Mixaold/BetterMobParticles/issues"><img src="media/btn-issues.png" alt="Report a bug" height="51"></a>
  <a href="https://app.lava.top/en/mixaold1337?tabId=donate"><img src="media/btn-donate.png" alt="Donate" height="51"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/loader-Fabric%20%7C%20Quilt%20%7C%20Forge%20%7C%20NeoForge-dbd0b4?style=flat-square" alt="Fabric, Quilt, Forge, NeoForge">
  <img src="https://img.shields.io/badge/license-MIT-e3262f?style=flat-square" alt="MIT">
</p>

<p align="center"><b>English</b> · <a href="#русский">Русский</a></p>

---

## About

A skeleton scatters bone chips, an iron golem throws sparks, and a ghast leaves a puff of ash. Blood from a hit lands on the ground and slowly fades.

Weapons and projectiles trigger the effect on a hit. Bare fists cause smaller, occasional bursts. Blocking with a shield, taking a fall or catching fire produces no hit particles.

**Install on your client** to see the effects, even on a server without the mod. Add it to the server to sync hits and use custom rules for mobs and weapons. On a Fabric server with the mod installed, players need it too.

In **Mod Menu → Better Mob Particles**, adjust the amount, spread and lifetime of particles or turn off melee effects.

<details>
<summary>Mob effects</summary>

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

</details>

## Install

[Download one JAR](VERSIONS.md) for your Minecraft version and loader. Put it in `mods`.

- **Fabric** (1.16.5+): install [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (1.18.2+): use the Fabric JAR and a compatible API version.
- **Forge** (including 1.12.2): use the Forge JAR. **NeoForge**: use the Forge JAR on 1.20.1 and the NeoForge JAR from 1.20.4.

[Cloth Config](https://modrinth.com/mod/cloth-config) and [Mod Menu](https://modrinth.com/mod/modmenu) are optional. The mod includes a settings screen without Cloth Config.

---

## Русский

Ударь скелета — полетят осколки костей. От железного голема посыплются искры, а от гаста останется облачко пепла. Капли крови падают на землю и постепенно исчезают.

Эффекты появляются от попаданий оружием и снарядами. От кулака частиц меньше, и появляются они не всегда. Если удар пришёлся в щит или моб пострадал от падения или огня, частиц не будет.

**Можно поставить только себе**, даже если на сервере мода нет. Установка на сервер добавляет синхронизацию попаданий и свои правила для мобов и оружия. Если мод стоит на Fabric-сервере, он нужен и игрокам.

В **Mod Menu → Better Mob Particles** можно настроить количество частиц, их разлёт и время исчезновения или отключить эффекты ближнего боя.

<details>
<summary>Какие частицы появляются у разных мобов</summary>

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

</details>

### Установка

[Выбери один файл](VERSIONS.md) под свою версию Minecraft и загрузчик. Положи его в папку `mods`.

- **Fabric** (с 1.16.5): нужен [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (с 1.18.2): файл Fabric и совместимая версия API.
- **Forge** (включая 1.12.2): файл Forge. **NeoForge**: на 1.20.1 берите файл Forge, с 1.20.4 — NeoForge.

[Cloth Config](https://modrinth.com/mod/cloth-config) и [Mod Menu](https://modrinth.com/mod/modmenu) необязательны. Без Cloth Config работает встроенный экран настроек.

---

## Build

Example: `./gradlew :26.4-fabric:dist` copies the release JAR to `dist/`. See [targets](settings.gradle.kts) and [version ranges](stonecutter.properties.toml). Forge 1.12.2 has its own [build](legacy-1.12.2/build.gradle).

[MIT](LICENSE)

All supported versions share `main`. [Forge 1.12.2](legacy-1.12.2/) builds separately. [Build targets](settings.gradle.kts) · [Version ranges](stonecutter.properties.toml)
