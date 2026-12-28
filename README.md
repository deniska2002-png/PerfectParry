# Perfect Parry

**Perfect Parry** is a Minecraft 1.21.1 mod for NeoForge that adds timed shield parrying, configurable shield protection, combat attributes, and shield-focused enchantments.

## Features

- Timed parry window when raising a shield.
- Successful parries block the hit, trigger impact visuals, and counterattack nearby attackers.
- Configurable parry effect, effect level, and duration.
- Optional per-shield damage protection values.
- Player attributes for parry window, damage, strength, stun chance, and shield protection.
- Five shield enchantments: Knockback Parry, Explosive Block, Extended Parry, Crushing Descent, and Shield Charge.
- Small HUD indicator for the parry window and cooldown.

## Requirements

- Minecraft **1.21.1**
- NeoForge **21.1.268** (or a compatible 21.1 build)
- Java **21**

## Installation

1. Install Minecraft 1.21.1 with NeoForge.
2. Download or build the Perfect Parry JAR.
3. Put the JAR into your Minecraft `mods` folder.
4. Launch the game with the NeoForge profile.

## Configuration

The common configuration file is created at:

```
config/perfectparry-common.toml
```

Available options:

| Option | Description |
| --- | --- |
| `shield_protection_enabled` | Enables the configurable shield protection system. |
| `shield_protection` | List of item IDs and their block percentages, formatted as `modid:item=percentage`. |
| `parry_effect` | Mob effect applied to an attacker after a successful parry. |
| `parry_effect_level` | Applied effect level. |
| `parry_effect_duration` | Effect duration in seconds. |

Example shield entry: `minecraft:shield=50`.

## Enchantments

| Enchantment | Purpose | Maximum level |
| --- | --- | ---: |
| Knockback Parry | Increases parry knockback strength. | III |
| Explosive Block | Creates an explosion after a successful parry. | III |
| Extended Parry | Extends the parry window. | III |
| Crushing Descent | Performs a shield-assisted downward strike. | I |
| Shield Charge | Charges forward while blocking. | III |

Enchantment definitions are stored as individual data files in `src/main/resources/data/perfectparry/enchantment/`. This resource path follows Minecraft's data-pack registry layout.

## Building from source

You need JDK 21.

**Windows:**
```bat
gradlew.bat build
```

**Linux / macOS:**
```bash
./gradlew build
```

The built JAR is placed in `build/libs/`.

To launch the development client:

**Windows:** `gradlew.bat runClient`

**Linux / macOS:** `./gradlew runClient`

## Project structure

```
src/main/java/com/gonich/perfectparry/
├── PerfectParry.java          # Main mod entry point
├── ModAttributes.java         # Custom player attributes
├── ModNetworking.java         # Network payload registration
├── ParryStatePayload.java     # Server-to-client parry state packet
├── config/                    # Common configuration
├── parry/                     # Core parry mechanics
├── enchantment/handler/       # Enchantment gameplay handlers
├── shield/                    # Shield protection and tooltip logic
├── client/                    # Client-only setup
│   └── hud/                   # Parry HUD and client state
└── mixin/                     # Minecraft mixins
```

Minecraft data files, translations, and mixin configuration remain under `src/main/resources/`.

---

# Perfect Parry (Русский)

**Perfect Parry** — мод для Minecraft 1.21.1 на NeoForge, добавляющий парирование щитом по времени, настраиваемую защиту щитов, боевые атрибуты и специальные зачарования.

## Возможности

- Окно парирования при поднятии щита.
- Успешное парирование полностью блокирует удар, воспроизводит визуальные эффекты и контратакует ближайшего противника.
- Настраиваемый эффект, его уровень и длительность после парирования.
- Дополнительная система настройки процента блокируемого урона для отдельных щитов.
- Атрибуты игрока: окно парирования, урон, сила отбрасывания, шанс оглушения и защита щита.
- Пять зачарований для щитов: Отбрасывающее парирование, Взрывной блок, Продлённое парирование, Сокрушительное падение и Щитовой натиск.
- Индикатор окна парирования и перезарядки рядом с прицелом.

## Требования

- Minecraft **1.21.1**
- NeoForge **21.1.268** (или совместимая сборка ветки 21.1)
- Java **21**

## Установка

1. Установи Minecraft 1.21.1 с NeoForge.
2. Скачай или собери JAR-файл Perfect Parry.
3. Помести JAR в папку `mods` Minecraft.
4. Запусти игру с профилем NeoForge.

## Настройка

Общий конфигурационный файл создаётся здесь:

```
config/perfectparry-common.toml
```

Доступные параметры:

| Параметр | Описание |
| --- | --- |
| `shield_protection_enabled` | Включает настраиваемую систему защиты щитов. |
| `shield_protection` | Список ID предметов и процентов блокировки в формате `modid:item=процент`. |
| `parry_effect` | Эффект, накладываемый на атакующего после успешного парирования. |
| `parry_effect_level` | Уровень накладываемого эффекта. |
| `parry_effect_duration` | Длительность эффекта в секундах. |

Пример записи щита: `minecraft:shield=50`.

## Зачарования

| Зачарование | Назначение | Макс. уровень |
| --- | --- | ---: |
| Отбрасывающее парирование | Увеличивает силу отбрасывания при парировании. | III |
| Взрывной блок | Создаёт взрыв после успешного парирования. | III |
| Продлённое парирование | Увеличивает длительность окна парирования. | III |
| Сокрушительное падение | Позволяет выполнить удар щитом при падении вниз. | I |
| Щитовой натиск | Позволяет совершить рывок вперёд с поднятым щитом. | III |

Определения зачарований хранятся отдельно в `src/main/resources/data/perfectparry/enchantment/`. Этот путь соответствует обязательной структуре data-pack реестров Minecraft.

## Сборка проекта

Требуется JDK 21.

**Windows:**
```bat
gradlew.bat build
```

**Linux / macOS:**
```bash
./gradlew build
```

Готовый JAR появится в папке `build/libs/`.

Для запуска клиента разработки:

**Windows:** `gradlew.bat runClient`

**Linux / macOS:** `./gradlew runClient`

## Структура проекта

```
src/main/java/com/gonich/perfectparry/
├── PerfectParry.java          # Главный класс мода
├── ModAttributes.java         # Пользовательские атрибуты игрока
├── ModNetworking.java         # Регистрация сетевых пакетов
├── ParryStatePayload.java     # Пакет состояния парирования
├── config/                    # Общая конфигурация
├── parry/                     # Основная механика парирования
├── enchantment/handler/       # Обработчики механик зачарований
├── shield/                    # Защита щитов и подсказки
├── client/                    # Клиентская часть
│   └── hud/                   # HUD и клиентское состояние
└── mixin/                     # Mixin-классы Minecraft
```

Файлы данных Minecraft, переводы и конфигурация Mixin остаются в `src/main/resources/`.
