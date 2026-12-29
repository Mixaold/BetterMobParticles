# Better Mob Particles — для выкладки на Modrinth

**v1.2.0 · 37 JAR в `dist/`.** Для каждого файла указывать его загрузчик и диапазон из [матрицы](stonecutter.properties.toml), а не весь диапазон проекта. [Релиз GitHub](https://github.com/Mixaold/BetterMobParticles/releases/tag/v1.2.0).

---

Это шаблон для v1.2.0. [Выбор файла](VERSIONS.md) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/better-mob-particles). Указывай только загрузчики и версии фактически загруженных файлов.

# ЧАСТЬ 1. Поля формы (не часть описания)

| Поле | Значение |
|---|---|
| **Name** | Better Mob Particles |
| **Slug** | `better-mob-particles` |
| **Summary** | Hit a skeleton and bone chips fly. Hit an iron golem and you get sparks. Works on your client, with optional server sync. |
| **Type / Loaders** | Mod / Fabric, Quilt, Forge, NeoForge |
| **Game versions** | 1.12.2–26.4.1 |
| **Client side** | **Required** |
| **Server side** | **Optional** (Works client-only on unmodded servers; if installed on server, clients must also have it) |
| **License** | MIT |
| **Categories** | Decoration, Mobs |

**Зависимости:** Fabric — Fabric API; Quilt — файл Fabric и совместимый API; Forge и NeoForge — без Fabric API. Для NeoForge 1.20.1 используется файл Forge, с 1.20.4 — NeoForge. Cloth Config и Mod Menu — Optional там, где доступны.

**Ссылки в форме:** Source code — `https://github.com/Mixaold/BetterMobParticles`, Issue tracker — тот же адрес с `/issues`. Wiki и Discord — пусто. Donation — Lava.top (`https://app.lava.top/en/mixaold1337?tabId=donate`) через «Other».

**Client — Required, Server — Optional:** мод умеет работать **только на клиенте** на любом ванильном/Paper/Fabric-сервере без мода (локальный fallback по ванильным пакетам урона, без кика!). А если поставить мод **на сервер**, он также обязателен и на клиенте (из-за регистрации собственного типа частицы `bettermobparticles:blood`).

**Скриншоты в галерею:** скелет (костная крошка), блейз (пламя + угольки), железный голем (крошка + искры), капли крови на земле, экран настроек.

**Иконка проекта:** `icons/icon-512.png`.

---
---

# ЧАСТЬ 2. Описание (English)

A skeleton scatters bone chips, an iron golem throws sparks, and a ghast leaves a puff of ash. Blood from a hit lands on the ground and slowly fades.

Weapons and projectiles trigger the effect on a hit. Bare fists cause smaller, occasional bursts. Blocking with a shield, taking a fall or catching fire produces no hit particles.

**Install on your client** to see the effects, even on a server without the mod. Add it to the server to sync hits and use custom rules for mobs and weapons. On a Fabric server with the mod installed, players need it too.

In **Mod Menu → Better Mob Particles**, adjust the amount, spread and lifetime of particles or turn off melee effects.

Download one JAR for your Minecraft version and loader. Put it in `mods`.

- **Fabric** (1.16.5+): install [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (1.18.2+): use the Fabric JAR and a compatible API version.
- **Forge** (including 1.12.2): use the Forge JAR. **NeoForge**: use the Forge JAR on 1.20.1 and the NeoForge JAR from 1.20.4.

[Cloth Config](https://modrinth.com/mod/cloth-config) and [Mod Menu](https://modrinth.com/mod/modmenu) are optional. The mod includes a settings screen without Cloth Config.

# ЧАСТЬ 3. Описание (Русский)

Ударь скелета — полетят осколки костей. От железного голема посыплются искры, а от гаста останется облачко пепла. Капли крови падают на землю и постепенно исчезают.

Эффекты появляются от попаданий оружием и снарядами. От кулака частиц меньше, и появляются они не всегда. Если удар пришёлся в щит или моб пострадал от падения или огня, частиц не будет.

**Можно поставить только себе**, даже если на сервере мода нет. Установка на сервер добавляет синхронизацию попаданий и свои правила для мобов и оружия. Если мод стоит на Fabric-сервере, он нужен и игрокам.

В **Mod Menu → Better Mob Particles** можно настроить количество частиц, их разлёт и время исчезновения или отключить эффекты ближнего боя.

Выбери один файл под свою версию Minecraft и загрузчик. Положи его в папку `mods`.

- **Fabric** (с 1.16.5): нужен [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (с 1.18.2): файл Fabric и совместимая версия API.
- **Forge** (включая 1.12.2): файл Forge. **NeoForge**: на 1.20.1 берите файл Forge, с 1.20.4 — NeoForge.

[Cloth Config](https://modrinth.com/mod/cloth-config) и [Mod Menu](https://modrinth.com/mod/modmenu) необязательны. Без Cloth Config работает встроенный экран настроек.
