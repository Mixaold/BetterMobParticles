# Better Mob Particles — Порт на Minecraft 26.4 (2026-12-14)

## Среда сборки
- **Minecraft:** `26.4` (unobfuscated, Java 25)
- **Gradle / Loom / Stonecutter:** Gradle `9.9.4`, Fabric Loom `1.20.2` (через `dev.kikugie.loom-back-compat:0.4.2`), Stonecutter `0.9.8`
- **Зависимости:** `fabric-loader >=0.19.3`, `fabric-api >=0.169.4` (`0.169.4+26.4`), `cloth-config` (`26.4.173+fabric`), `modmenu` (`22.0.0-rc.1`, опционально)
- **Артефакт:** `dist/bettermobparticles-1.1+26.4.jar` (94 270 байт)

## Изменения под 26.4
- Исходный Java-код не потребовал правок — `26.4` собрался с первой попытки с 0 ошибками (`compileJava` + `compileClientJava`).
- Добавлен узел `"26.4"` в `settings.gradle.kts` и `stonecutter.properties.toml`; обновлены `gradle-wrapper.properties` (`9.9.4`) и `loomx.loom_version` (`1.20.2`).

## Верификация
- `./gradlew :26.4:build --no-daemon` — **BUILD SUCCESSFUL**.
- Проверен `fabric.mod.json` внутри `dist/bettermobparticles-1.1+26.4.jar`: `minecraft: "26.4"`, `fabric-api: ">=0.169.4"`, `java: ">=25"`, `bettermobparticles.client.mixins.json` (`JAVA_25`).
- Статический аудит единственного миксина (`ClientPacketListenerMixin` → `ClientPacketListener.handleDamageEvent(ClientboundDamageEventPacket)`) через `javap` против `minecraft-clientonly-deobf-26.4.jar` — **exact match**.
