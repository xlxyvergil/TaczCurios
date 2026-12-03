# Riven Affix Pools — Datapack Guide

This guide is for anyone who wants to change riven (mod) affixes: which attributes can roll, how wide the range is, and how often each affix shows up.
No code required — editing JSON is enough.

Applies to: TCC 1.5.6 and later. Identical on Forge 1.20.1 and NeoForge 1.21.1.

## Where the files go

```
data/tcc/riven_pools/xxx.json
```

The mod ships 8 files, one per riven type:

```
general.json   general
pistol.json    pistol
rifle.json     rifle
shotgun.json   shotgun
sniper.json    sniper
smg.json       SMG
mg.json        machine gun
rpg.json       heavy
```

**To change one, overwrite the same path.** Put a file with the same name and path in your own datapack.
`/reload` in game applies it immediately — no restart.

Using a different namespace (`data/mypack/riven_pools/...`) **adds** a new pool instead of replacing a built-in one.

## What a file looks like

```json
{
  "type_weights": 120,
  "affixes": [
    {
      "id": "crit_damage",
      "attr": "fusedcritical:crit_damage",
      "compute": "multiply_base",
      "range": [-0.04, 0.17],
      "weight": 0.40,
      "sign": "positive"
    }
  ]
}
```

Only two fields: `type_weights` is how common this riven type is, `affixes` is the affix list.

## `type_weights`: how common this riven is

**The file name is the type**: `rifle.json` is the rifle pool, `general.json` is the general pool. The word before `.json` is the type name.
The type is not written inside the file — a wrong file name just means a different pool.

So:

- **Changing an existing pool**: keep the file name, edit the affixes inside.
- **Adding a pool**: the file name must be one of the names below, otherwise loading fails and the whole pool is dropped.
- One type, one pool — a unique file name is what guarantees that.

The value is **a single number**; bigger means more common:

```json
"type_weights": 120
```

The numbers are compared **against each other across all eight types**: rifle 120 versus heavy 60 means rifle shows up roughly twice as often as heavy.
Writing 120 or 1.2 makes no difference as long as the other pools move by the same ratio.

Valid file names and their current numbers:

```
general.json     60   general
pistol.json     110   pistol
rifle.json      120   rifle
shotgun.json    100   shotgun
sniper.json      90   sniper
smg.json        100   SMG
mg.json          90   machine gun
rpg.json         60   heavy
```

To make snipers more common, change the 90 in `sniper.json` to 200 — nothing else needs touching.

### `affixes`: the affix list

Required, at least one entry.

```json
{
  "id": "crit_damage",
  "attr": "fusedcritical:crit_damage",
  "compute": "multiply_base",
  "range": [-0.04, 0.17],
  "weight": 0.40,
  "sign": "positive"
}
```

## Fields of an affix

### `id`: the affix's name

Required, must be unique within a pool.

It decides which text appears on screen: the game looks up the translation key `riven.affix.<id>`.
So a new affix also needs `"riven.affix.your_id": "Display name"` in the language file.
**Language files belong to resource packs, not datapacks** — if it is missing you will see the raw key.

The same `id` can also only appear once on a single riven.

### `attr`: which attribute it modifies

Required. Write an attribute id, for example:

```
minecraft:max_health       max health
minecraft:movement_speed   movement speed
taa:recoil                 recoil
taa:reload_time            reload time
taa:magazine_capacity      magazine capacity
taa:pierce                 pierce
fusedcritical:crit_chance  crit chance
fusedcritical:crit_damage  crit damage
```

A non-existent attribute will not crash, but the affix becomes empty and wastes a slot.

### `compute`: how the number is applied

Three values, matching the three vanilla attribute operations.

`multiply_base` (default, what you normally want)
: Scales the base value. `0.10` means base × 1.10, shown as `+10.0%`.
  A gun with 100 base damage gains 10; one with 200 base damage gains 20 from the same affix.

`multiply`
: Scales the value **after** other modifiers. `0.10` multiplies the final value by 1.10, shown as `+10.0%`.
  The more other bonuses you have, the larger the absolute gain. Affixes amplify each other and it can run away — use sparingly.

`add`
: Adds the number as-is, independent of the attribute's size. `2.0` always adds 2, shown as `+2.0`.
  Right for attributes that are counts ("how many, how many shots").

The tooltip tells them apart: `add` shows `+2.0`, the other two show `+2.0%`.

How to choose:

- Attributes that are ratios, multipliers or seconds (recoil, reload time, crit damage, movement speed) → `multiply_base`
- Attributes that are counts (pierce, projectile count, magazine capacity) → `add`

Using the wrong one will not error, it just gives a different result than you wanted. For example magazine capacity with `multiply_base` and range `[0.5, 2.0]` does not mean "0.5 to 2 extra bullets" but "×1.5 to ×3", turning a 30-round magazine into 45 to 90.

### `range`: the value range

Required, two numbers:

```json
"range": [-0.04, 0.17]
```

The first is the minimum, the second the maximum; they are sorted automatically, so writing them in reverse still works.

- The second number is what you get when the roll is at its best — this is the affix's ceiling.
- The first number is what you get when the roll is at its worst. It can be 0, or negative (that is a harmful result).

Both being `0` counts as invalid and the affix is dropped.

### `weight`: how common

Defaults to `1.0`. Only compared with other affixes in the same pool: an affix with `0.4` appears about 40% as often as one with `1.0`.

`0` means the affix never appears (while still holding its id).

It does **not** affect the value, only the chance of being picked.

### `sign`: is bigger better or smaller better

It answers one question only: is a **bigger** value better for this attribute, or a **smaller** one.

| Value | Meaning |
| --- | --- |
| `positive` (default) | Bigger is better |
| `negative` | Smaller is better |

It takes **no part in the roll**, which only looks at `range`. `sign` does two things: decide whether the rolled number counts as good or bad, and decide which end a negative affix is rolled toward.

So with `range` `[-0.04, 0.17]`, where the number lands is explained under "What the numbers actually look like" below; `sign` only judges the result:

- `positive`: `+0.17` is green, `-0.04` is red;
- `negative`: the other way round, `-0.04` is green and `+0.17` is red.

If you never want an affix to become a net loss, write `0` as the first number of `range`.

Recoil, reload time, aim time → `negative`; damage, fire rate, crit damage → `positive`.

## What the numbers actually look like

No exact maths needed — these few points are enough to tune:

- **A riven has 2 to 4 affixes**, with a 35% / 35% / 30% split for 2 / 3 / 4.
- **Each affix is independently tested for harmful**, stopping at the first hit, so a riven has **at most one harmful affix**. The default is 30% each, giving roughly 51% / 66% / 76% of 2 / 3 / 4-affix rivens one harmful affix.
- The roll does not spread uniformly across the whole `range`; it first picks a **window** and samples uniformly inside it. The more affixes, the narrower the window (76% / 66% / 56% of `range` for 2 / 3 / 4 affixes), and the top of the window always keeps a 4% margin, so the second number is never reachable. Treat it as a theoretical ceiling.
- **Where the window starts** is decided by the harmful affix: with none, the window sits against the worst end (it can roll near 0); the worse the harmful affix, the further the whole window shifts toward the good end. At the extreme, a 2-affix riven's window is 20% – 96% of the way to the good end.
- **Locking changes the window**: a locked harmful affix fixes its value, so the window is set by it; it also uses up the single harmful slot, so everything else is guaranteed non-harmful. A locked affix that is close to perfect pushes the window **backwards** (down to 70% of the original width at most), so rerolling does not keep snowballing.

So if rivens feel too strong, shrink the second number of `range`; if perfect rolls feel too easy, lower it — the window top already sits 4% below it, so a small cut shows quickly.

## Common edits

**Just tune the power**
Change the second number of `range`. Rifle crit damage from `[-0.04, 0.17]` to `[-0.04, 0.30]` is a clear buff.

**Never allow a harmful result**
Write the first number as `0`, e.g. `[0.0, 0.17]`. It can never roll negative and can never be picked as the harmful affix.

**A purely harmful affix**
Set `sign` to `negative` and make the whole range negative, e.g. `[-0.06, -0.01]`. The better the roll, the closer to `-0.06`.

**Remove an affix**
Set `weight` to `0`, or delete it from `affixes`.
**Keep at least 2**: the generator rolls 2~4, so a pool with a single affix produces rivens with a single affix.

**Add an affix to one gun type only**
Put it in that gun type's own pool file.

**Add a brand new affix**
Add it to `affixes`, then add its display name under `riven.affix.<id>` in the language file.

## What happens if you get it wrong

| Case | Result |
| --- | --- |
| `range` missing, only one number, or both 0 | That affix is skipped |
| `compute` / `sign` misspelled | Falls back to the default (`multiply_base` / `positive`) |
| File name is not one of the eight | The whole pool is dropped |
| `type_weights` missing | Treated as 1 |
| `affixes` empty | The whole pool is dropped |

A dropped pool does not crash the game, but that gun type can no longer drop rivens.
Errors are written to `logs/latest.log` — search for `tcc-riven-pools`.

## Things to keep in mind

- **Only affects newly generated rivens**. Existing rivens store their concrete values; editing the files will not change them.
- **Changing an `id` is changing the affix**; old rivens keep the old id and will show the raw key if the translation is missing.
- `attr` must be an attribute that actually exists. A typo will not crash, but the affix does nothing.
- `weight` only changes how common an affix is, never its value.

## Full example

Replacing the pistol pool with a three-affix version (overwrites `data/tcc/riven_pools/pistol.json`):

```json
{
  "type_weights": 1,
  "affixes": [
    {
      "id": "crit_chance",
      "attr": "fusedcritical:crit_chance",
      "compute": "multiply_base",
      "range": [-0.03, 0.20],
      "weight": 1,
      "sign": "positive"
    },
    {
      "id": "crit_damage",
      "attr": "fusedcritical:crit_damage",
      "compute": "multiply_base",
      "range": [-0.03, 0.20],
      "weight": 1,
      "sign": "positive"
    },
    {
      "id": "reload",
      "attr": "taa:reload_time",
      "compute": "multiply_base",
      "range": [-0.05, 0.05],
      "weight": 1,
      "sign": "negative"
    }
  ]
}
```

## Not covered by datapacks

Reroll cost, how many affixes can be locked, and chest drop rates are server settings — edit `config/tcc-common.toml`:

| Option | Default | Purpose |
| --- | --- | --- |
| `netherChance` | `0.05` | Chance for nether fortress / bastion chests to drop an unidentified riven |
| `endChance` | `0.05` | Chance for end city chests |
| `ancientCityChance` | `0.04` | Chance for ancient city chests |
| `rivenCostBase` | `900` | Kuva for the first reroll |
| `rivenCostIncrement` | `260` | Extra kuva per reroll |
| `rivenCostMaxIncrements` | `10` | How many times the increment applies before it stops growing |
| `rivenCostCap` | `3500` | Most expensive single reroll (lock doubling is applied on top) |
| `rivenMaxLocks` | `3` | How many affixes can be locked at once |

Roll parameters live in the same file under `[riven_roll]` — for example `negativeChance` (default `0.30`), the per-affix chance of being harmful.
