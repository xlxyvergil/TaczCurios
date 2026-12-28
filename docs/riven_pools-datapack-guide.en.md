# Riven Affix Pools — Datapack Guide

This guide is for anyone who wants to change riven (mod) affixes: which attributes can roll, how wide the magnitudes are, and how often each affix shows up.
No code required — editing JSON is enough.

Applies to: XLCC 1.5.7 and later. Identical on Forge 1.20.1 and NeoForge 1.21.1.
**Not compatible with files from 1.5.6 and earlier**: the `range` and `weight` fields have been removed; the new required fields are `buff` and `debuff`, and neither band may have a 0 endpoint.
**The `bias` field is gone**: a `bias` left in a pool file is simply ignored — delete it.

## Where the files go

```
data/xlcc/riven_pools/xxx.json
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
    { "id": "crit_damage", "attr": "fusedcritical:crit_damage", "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.40 }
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
  "sign": "positive",
  "buff": [0.042, 0.17],
  "debuff": [-0.042, -0.17],
  "chance": 0.40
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
  A gun with 100 base damage gains 10 from `0.10`; one with 200 base damage gains 20 from the same affix.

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

Using the wrong one will not error, it just gives a different result than you wanted. For example magazine capacity with `multiply_base` and `buff` `[0.5, 2.0]` does not mean "0.5 to 2 extra bullets" but scales the magazine by ×1.5 to ×3.0, turning a 30-round magazine into 45 to 90.

### `sign`: is bigger better or smaller better

It answers one question only: is a **bigger** value better for this attribute, or a **smaller** one.

| Value | Meaning |
| --- | --- |
| `positive` (default) | Bigger is better |
| `negative` | Smaller is better |

It does **not** decide how large the value is, only which direction counts as good: for `positive` a bigger value is good and a smaller one is bad; for `negative` it is the other way round.
So for an attribute where smaller is better, such as recoil, write `negative`: a green affix shows `-5%` (less recoil, a win for the player) and a red affix shows `+2%` (more recoil, a loss).

A typo (for example `Negative`) makes the whole affix get skipped.

### `buff`: the beneficial (green) range

Required, the exact values a green affix can take, ordered from weak to strong by benefit:

```json
"buff": [0.042, 0.17]
```

That is what the green affix will grant: `+4.2%` to `+17.0%`. Write it this way when `sign` is `positive` (bigger is better).

When `sign` is `negative` (smaller is better), a beneficial roll means a smaller number, so the whole band is negative:

```json
"sign": "negative",
"buff": [-0.01, -0.04]
```

`-0.01` is the weakest (1% less) and `-0.04` the strongest (4% less).

**Both ends must sit on the beneficial side**: `positive` takes positive numbers only, `negative` negative only. A 0, two equal ends, or an end on the wrong side makes the whole affix get skipped.
The 8 pools shipped with the mod all use weak end = strong end × 0.25 (rounded to 3 decimals) — e.g. `[0.042, 0.17]`, `[0.06, 0.24]`, `[0.005, 0.02]`; follow that ratio and values stay sane.

### `debuff`: the harmful (red) range

Required, the exact values a red affix can take, ordered from light to heavy:

```json
"debuff": [-0.042, -0.17]
```

That is what the red affix will cost: `-4.2%` to `-17.0%`. Write it this way when `sign` is `positive`.

When `sign` is `negative`, a harmful roll means a bigger number, so the whole band is positive:

```json
"sign": "negative",
"debuff": [0.01, 0.04]
```

`0.01` is the lightest (1% more) and `0.04` the heaviest (4% more).

**Both ends must sit on the harmful side**: `positive` takes negative numbers only, `negative` positive only. A 0, two equal ends, or an end on the wrong side also makes the whole affix get skipped.
Every affix can be picked as green and as red — there is no green-only affix.
To make the cost very light, say recoil increased by at most 2%, write `[0.005, 0.02]`.
**`debuff` is mandatory**: without it the affix is invalid, skipped entirely (logged as a warning) and never rolled.

### `chance`: how common

Required, and must be positive. Only compared with other affixes in the same pool: an affix at `0.4` appears about 40% as often as one at `1.0`.

Writing `0` or a negative number makes the entry invalid: the whole affix is skipped (a warning is logged), exactly as if it were not written at all. To make an affix rarer, lower the positive number instead of writing `0`.

It does **not** affect the value, only the chance of being picked.

## Common edits

**Just tune the power**
Only the band endpoints can be changed. Rifle crit damage from `[0.042, 0.17]` to `[0.06, 0.24]` is a clear buff
(raise both ends; the shipped pools keep weak end = strong end × 0.25).
To boost only the upside, move `buff` toward the good end; to lighten only the cost, move `debuff` toward 0.

**Make an affix a better deal**
Move `buff` toward the good end and move `debuff` toward 0. There is no green-only or red-only pattern any more: every affix in a pool
can be picked as green and can be picked as red, so the only things to tune are the two band endpoints.

**Make an affix more or less common**
Change `chance` (see above). It only affects how often the affix is picked, never how strong it is.

**Remove an affix**
Delete it from `affixes`. `chance` must be positive; writing `0` only makes the entry get skipped, so delete it outright.
**Keep at least 2**: a riven carries 2–4 affixes, so when the pool has only 1 affix left, that riven carries only 1 affix.

**Add an affix to one gun type only**
Put it in that gun type's own pool file.

**Add a brand new affix**
Add it to `affixes`, then add its display name under `riven.affix.<id>` in the language file.

## What happens if you get it wrong

| Case | Result |
| --- | --- |
| `buff` missing, a single number, a 0 at either end, two equal ends, or an end on the wrong side of `sign` | That affix is skipped |
| `debuff` missing, a single number, a 0 at either end, two equal ends, or an end on the wrong side of `sign` | That affix is skipped |
| `compute` / `sign` misspelled | That affix is skipped |
| `attr` missing or empty | That affix is skipped |
| `chance` missing | That affix is skipped |
| `chance` set to 0 or negative | That affix is skipped |
| File name is not one of the eight | The whole pool is dropped |
| `type_weights` missing | Treated as 1 |
| `affixes` empty | The whole pool is dropped |
| Old `range` / `weight` / `bias` still present | Ignored; `buff` / `debuff` are missing → that affix is skipped |

A dropped pool does not crash the game, but that gun type can no longer drop rivens.
Errors are written to `logs/latest.log` — search for `xlcc-riven-pools`.

## Things to keep in mind

- **Only affects newly generated rivens**. Existing rivens store their concrete values; editing the files will not change them.
- **Old saves are incompatible**: affixes on old rivens have no beneficial/harmful mark (the new format calls it `ben`), so every one of them is read back as a red affix. Rivens opened before this version are best voided and rerolled.
- **Changing an `id` is changing the affix**; old rivens keep the old id and will show the raw key if the translation is missing.
- `attr` must be an attribute that actually exists. A typo will not crash, but the affix does nothing.
- `chance` only decides how common an affix is, never how large the value is.

## Full example

Replacing the pistol pool with a three-affix version (overwrites `data/xlcc/riven_pools/pistol.json`):

```json
{
  "type_weights": 1,
  "affixes": [
    {
      "id": "crit_chance",
      "attr": "fusedcritical:crit_chance",
      "compute": "multiply_base",
      "sign": "positive",
      "buff": [0.05, 0.20],
      "debuff": [-0.05, -0.20],
      "chance": 1.0
    },
    {
      "id": "crit_damage",
      "attr": "fusedcritical:crit_damage",
      "compute": "multiply_base",
      "sign": "positive",
      "buff": [0.05, 0.20],
      "debuff": [-0.05, -0.20],
      "chance": 1.0
    },
    {
      "id": "reload",
      "attr": "taa:reload_time",
      "compute": "multiply_base",
      "sign": "negative",
      "buff": [-0.01, -0.04],
      "debuff": [0.01, 0.04],
      "chance": 1.0
    }
  ]
}
```
