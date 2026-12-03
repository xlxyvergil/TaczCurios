# Riven Affix Pools — Datapack Guide

This guide is for anyone who wants to change riven (mod) affixes: which attributes can roll, how wide the magnitudes are, and how often each affix shows up.
No code required — editing JSON is enough.

Applies to: TCC 1.5.7 and later. Identical on Forge 1.20.1 and NeoForge 1.21.1.
**Not compatible with files from 1.5.6 and earlier**: the `range` and `weight` fields have been removed; the new required fields are `buff` and `debuff`, and neither band may have a 0 endpoint.
**Since the quality-landing rewrite the `bias` field is gone**: how strong a roll is now comes from the generator's quality landing (see "The quality landing" below). A `bias` left in a pool file is simply ignored — delete it.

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

It does **not** decide how large the value is, only its direction: `positive` outputs `+magnitude`, `negative` outputs `-magnitude`.
So for an attribute where smaller is better, such as recoil, write `negative`: a green affix is `-0.05` (recoil reduced by 5%) and a red affix is `+0.02` (recoil increased by 2%).

A typo (for example `Negative`) logs a warning and falls back to `positive`.

### `buff`: the beneficial (green) magnitude range

Required, two numbers, and `0 < weak end < strong end` must hold:

```json
"buff": [0.042, 0.17]
```

- The first number is the weakest a green affix can be (weak end); the second is the strongest (strong end).
- The actual value = `sign` direction × the magnitude interpolated between [weak end, strong end] along the quality landing (see "The quality landing" below).
- `0.01` to `0.04` means "a green affix gives 1% – 4%", so even the weakest roll is not zero.

**A 0 at either end is invalid**: a band such as `[0.0, 0.04]` makes the whole affix get skipped.
The 8 pools shipped with the mod all use weak end = strong end × 0.25 (rounded to 3 decimals) — e.g. `[0.042, 0.17]`, `[0.06, 0.24]`, `[0.005, 0.02]`; follow that ratio and values stay sane.

**A green affix never leaves this range**: the range you write is that affix's ceiling.

### `debuff`: the harmful (red) magnitude range

Required, written as the negated `buff` values, one for one:

```json
"buff":   [0.042, 0.17],
"debuff": [-0.042, -0.17]
```

- Taking the absolute values gives the lightest cost a red affix can carry (light end) and the harshest (heavy end); the sign and the writing order do not matter, since the parser takes absolute values and sorts them ascending.
- The actual red value = `sign` direction × the magnitude interpolated between [light end, heavy end] by the red affix's own quality landing — the lower its landing, the lighter the cost.
- Every affix can be picked as green, and every affix can be picked as red — there is no green-only affix.
- To keep an affix's downside light — recoil at most 2% worse, say — write `[-0.005, -0.02]`.
- **`debuff` is mandatory**: without it the affix is invalid and the whole entry is skipped (a warning is logged). An endpoint whose absolute value is 0, or a parse failure, is equally invalid.

### `chance`: how common

Defaults to `0.4`. Only compared with other affixes in the same pool: an affix at `0.4` appears about 40% as often as one at `1.0`.

Writing `0` or a negative number means the affix never appears (it still holds its id, and old rivens still use its definition when reverse-calculating quality).

It does **not** affect the value, only the chance of being picked.

## The quality landing: how a number is decided

Every affix first computes a **quality landing** `D` (inside `0.11 ~ 1.0`), then converts that landing into a position `t` within its own band:

```
D = clamp(a×b + e/2 - f/2 + c, 0.11, 1.0)
t = (D - 0.11) / 0.89                              ← 0 = weak end, 1 = strong end
green magnitude = buff weak end   + (buff strong end   - buff weak end)   × t
red magnitude   = debuff light end + (debuff heavy end - debuff light end) × t
green value = +green magnitude               (negated when sign is negative)
red value   = -red magnitude                 (negated when sign is negative)
```

The five inputs:

| Term | Meaning | Value |
| --- | --- | --- |
| `a` | The riven's quality base: rolled **once** per generate / reroll, shared by every affix on that riven | `0.1 + 0.1 × nextInt(10) + P`, where `P` is the probability of that affix count (2 → `0.45`, 3 → `0.35`, 4 → `0.20`) |
| `b` | The discount for having a red affix | `0.2` with a red, `0.1` for all green |
| `c` | Per-affix jitter, rolled **independently** for each affix | `0.1 + 0.4 × nextInt(20) / 19`, 20 steps, `0.1000 ~ 0.5000`, both ends reachable |
| `e` | How harsh this riven's red affix is | `0` with no red; otherwise the red's `t` quantized into 10 steps: `0.1 + 0.4 × k / 9` with `k = round(t × 9)` |
| `f` | The quality of the locked green affixes | `0` with no locked greens; otherwise the arithmetic mean of their `t`, quantized the same way |

What follows from that:

- **`a` decides whether the whole riven leans strong or weak**: a high `a` pushes every affix on that riven toward its strong end; `c` only decides how much the affixes differ from each other.
- **The red affix is rolled first and the greens eat its `e`**: the harsher the red, the stronger its sibling greens (`e/2` adds at most `+0.25`). The red itself does not take `e`, only the locked-green `f`.
- **`e` and `f` both default to `0`**, so a riven with no red and nothing locked is simply `D = clamp(a×b + c, 0.11, 1.0)`.
- **The landing is only clamped, never normalized**: `a×b + e/2 + c` cannot mathematically reach `1.0`, and the generator does not rescale to hit it, so the strong end you write in `buff` / `debuff` is a hard ceiling.
- **Fewer affixes means a bigger `P`**: individual affixes on a 2-affix riven land higher more often; a 4-affix riven gets weaker individual rolls but more of them.
- When folded into `e` / `f`, red and locked-green quality is first quantized into ten steps (`0.100 / 0.144 / … / 0.500`) so a tiny difference is not amplified layer by layer.

**Locking never rerolls**: a locked affix is not recalculated at all — no new attribute, no new value, not even a new `c`. Its already-fixed quality is only folded into `f` (locked green) or `e` (locked red). The more you lock, the less can change; the better your locked greens, the bigger `f` and the harder new greens are pushed toward their weak end.

## What the numbers actually look like

No exact maths needed — these few points are enough to tune:

- **A riven has 2 to 4 affixes**, with a 45% / 35% / 20% split for 2 / 3 / 4.
- **Red slots are rolled in slot order**: every lockable empty slot rolls `riven_roll.negativeChance` (default 0.30) once; a hit makes that slot red and later slots stop rolling, so a riven has **at most 1 red affix**. At the default 30%, roughly 51% / 66% / 76% of 2 / 3 / 4-affix rivens carry one red affix.
- This step **only decides whether a slot is green or red**; no affix is drawn yet. Once the slots are set, the red affix is drawn first (the greens need its `e`), then the greens are filled in.
- **The quality base `a` is rolled once per reroll**, so every affix on a riven leans strong or weak together; each affix's own `c` only decides the spread between them.
- **Rivens with a red affix get slightly stronger greens**: `b` is `0.2` with a red (versus `0.1` all-green), plus the `e/2` compensation — the red pays the cost, the greens get paid back. The red's own value also uses `b = 0.2`, so when a red does show up it tends to be harsher too.
- **The strong end you write is a hard ceiling**: the landing tops out at `1.0`, so `t` tops out at `1.0` and nothing can leave its band.
- **Locking never rerolls**: a locked affix keeps its value and only contributes `f` (locked green) or `e` (locked red); the better your locked greens, the harder new greens are pushed toward their weak end, so rivens do not keep getting stronger. A locked red takes the single red slot.
- Every affix in a pool can roll red, so the red candidate list is never empty; only in the extreme case where locked affixes have taken every candidate does that slot fall back to green — **no error, and no discarding the whole roll**.

If rivens feel too strong, lower the second number of `buff` first; if perfect rolls feel too common, lower it further and raise the weak end (a narrower band leaves less room for an outlier high roll).

## Common edits

**Just tune the power**
Only the band endpoints can be changed. Rifle crit damage from `[0.042, 0.17]` to `[0.06, 0.24]` is a clear buff
(raise both ends; the shipped pools keep weak end = strong end × 0.25).
To boost only the upside, raise `buff`; to lighten only the cost, make the absolute value of `debuff` smaller.

**Make an affix a better deal**
Raise `buff` and shrink the absolute values in `debuff` (`debuff` is written as negative numbers). There is no green-only or red-only pattern any more: every affix in a pool
can be picked as green and can be picked as red, so the only things to tune are the two band endpoints.

**Make an affix more or less common**
Change `chance` (see above). It only affects how often the affix is picked, never how strong it is.

**Remove an affix**
Set `chance` to `0`, or delete it from `affixes`.
**Keep at least 2**: the generator rolls 2~4, so when the pool has only 1 affix left, that riven carries only 1 affix.

**Add an affix to one gun type only**
Put it in that gun type's own pool file.

**Add a brand new affix**
Add it to `affixes`, then add its display name under `riven.affix.<id>` in the language file.

## What happens if you get it wrong

| Case | Result |
| --- | --- |
| `buff` missing, a single number, a 0 at either end, negative, or reversed | That affix is skipped |
| `debuff` missing, a single number, or an endpoint whose absolute value is 0 | That affix is skipped |
| `compute` / `sign` misspelled | Falls back to the default (`multiply_base` / `positive`) |
| `chance` missing | Treated as `0.4` |
| `chance` set to 0 or negative | The affix is never picked |
| File name is not one of the eight | The whole pool is dropped |
| `type_weights` missing | Treated as 1 |
| `affixes` empty | The whole pool is dropped |
| Old `range` / `weight` / `bias` still present | Ignored; `buff` / `debuff` are missing → that affix is skipped |

A dropped pool does not crash the game, but that gun type can no longer drop rivens.
Errors are written to `logs/latest.log` — search for `tcc-riven-pools`.

## Things to keep in mind

- **Only affects newly generated rivens**. Existing rivens store their concrete values; editing the files will not change them.
- **Old saves are incompatible**: affixes on old rivens have no beneficial/harmful mark (the new format calls it `ben`), so every one of them is read back as a red affix. Rivens opened before this version are best voided and rerolled.
- **Changing an `id` is changing the affix**; old rivens keep the old id and will show the raw key if the translation is missing.
- `attr` must be an attribute that actually exists. A typo will not crash, but the affix does nothing.
- `chance` only decides how common an affix is, never its value; the value comes only from the `buff` / `debuff` bands and the quality landing that was rolled.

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
      "buff": [0.01, 0.04],
      "debuff": [-0.01, -0.04],
      "chance": 1.0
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

The roll parameters themselves — for example `negativeChance` under `[riven_roll]`, default `0.30`, the chance that each lockable empty slot is made red — also live in the `[riven_roll]` section of the same config file.
