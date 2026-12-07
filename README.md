# Tom's & Create LagFix (Forge 1.20.1)

A lightweight, **server-side (client optional)** performance optimization mod for **Minecraft 1.20.1 Forge** that fixes severe TPS drops and multi-second freeze spikes when combining **Tom's Simple Storage** with **Create** (0.5.1.x & 6.0.x).

Also works in **Singleplayer / Open to LAN** when placed in the client's `mods/` folder.

---

## Real-World Benchmark (Spark Profiler)

Measured on a live 1.20.1 Forge server (BMC4 + Create 6.0.8 + Tom's Simple Storage 1.7.1) with a large force-loaded storage warehouse + Filtered Cable Connectors + Create Chutes, Funnels, and Level Emitters:

| Metric | Before | After |
| :--- | :--- | :--- |
| **TPS** | `13.58` | **`20.0`** |
| **Median MSPT** | `20.6 ms` | **`1.1 ms`** |
| **95th %ile MSPT** | `87.1 ms` | **`1.6 ms`** |
| **Max MSPT Spike** | **`3,530 ms`** | **`9.0 ms`** |
| **Process CPU** | `13.7%` | **`2%`** |

- Before Spark profile: https://spark.lucko.me/yZrThm3s8C
- After Spark profile: https://spark.lucko.me/XNdJuMiYJQ

---

## What It Fixes

1. **Empty-Slot Filter Short-Circuit (`FilteredInventoryHandlerMixin`)**
   - Tom's Storage's `FilteredInventoryHandler` runs `isInFilter()` on every slot—even completely empty ones—looping through all 9 filter slots on air.
   - Short-circuiting empty slots immediately eliminates a massive portion of CPU overhead while keeping all filter behavior on non-empty slots 100% identical.

2. **O(1) Sequential Chest Cache (`MultiItemHandlerMixin`)**
   - Tom's Storage's `MultiItemHandler.getStackInSlot()` and `extractItem()` linearly loop through every connected chest on every single slot lookup (`O(chests)` per slot).
   - Adds a 1-chest sequential range cache (`O(1)` during sequential scans) with an `O(log N)` binary-search fallback for random access, speeding up Chutes, Funnels, Level Emitters, Terminals, and Inventory Hoppers.

3. **Time-Sliced Extraction & Slot Bookmarking (`ItemHelperMixin` + `VersionedInventoryTrackerBehaviourMixin`)**
   - Limits Create's `ItemHelper.extract()` on Tom's Storage handlers (`IProxy`, `MultiItemHandler`, `FilteredInventoryHandler`) to **256 slots per tick** (configurable), resuming cleanly on the next tick to eliminate multi-second freeze spikes.
   - Bookmarks the last matching slot so repeated pulls hit the same stack in `O(1)` instead of rescanning from slot `0`.
   - Preserves both `UPTO` and `EXACTLY` Create extraction modes.
   - Applies exponential backoff (`8 → 40` ticks, configurable) with per-block position jitter (`0–7` ticks) across Chutes, Smart Chutes, Funnels, Belt Funnels, Packagers, Smart Observers, and Threshold Switches after a full empty sweep, resetting immediately when filters change.

4. **Staggered Level Emitters (`LevelEmitterBlockEntityMixin`)**
   - Spreads Level Emitter item-count scans across 4 tick buckets (every 2s by default, configurable) instead of all firing on the exact same tick, while still updating immediately when filter/count/mode changes and keeping cable discovery working reliably.

5. **Safe Storage Terminal Throttling (`StorageTerminalBlockEntityMixin`)**
   - Throttles `StorageTerminalBlockEntity.updateServer()` (default every 4 ticks) while always preserving the `gameTime % 40 == 5` beacon-detection tick so Wireless Terminal range works properly.

---

## Configuration

Generates `config/toms_create_lagfix-common.toml` (also editable in-game via the **Mods → Config** menu if you have a config screen mod such as **Configured** installed):

- `enableFilteredEmptySkip` (`true`)
- `enableMultiHandlerCache` (`true`)
- `enableCreateTimeSlicing` (`true`)
- `sliceSize` (`256`, range `32–4096`)
- `maxBackoffTicks` (`40`, range `4–200`)
- `enableLevelEmitterStagger` (`true`)
- `levelEmitterBuckets` (`4`, range `1–20`)
- `enableStorageTerminalThrottle` (`true`)
- `storageTerminalInterval` (`4`, range `1–20`)

---

## Compatibility

- **Minecraft:** `1.20.1`
- **Loader:** Forge (`47+`)
- **Create:** `0.5.1.x` and `6.0.x` (optional — Tom's Storage fixes still apply if Create isn't installed)
- **Tom's Simple Storage:** `1.5.x` – `1.7.x`
- **Side:** Server-only (clients do **not** need to install it) or Singleplayer / LAN

## License

MIT License — see [LICENSE](LICENSE).
