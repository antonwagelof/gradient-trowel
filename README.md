# Gradient Trowel

**A Vanilla+ survival building tool for natural texturing, height gradients, block replacing, and chest linking.**

Most trowel mods stop at random hotbar placement. **Gradient Trowel** keeps that simple, tactile Vanilla feel while giving survival builders the extra tools they actually need for walls, facades, and large builds — with **four balanced tiers** and **Fabric API as the only dependency**.

<!-- GIF 1 (Hero, 5–8 sec): Building a textured stone/mossy/brick wall using Wall Mode (height gradient + noise) -->

---

## Features

### 1. Random & Wall Mode (Height Gradients + 3D Noise)
Press **`R`** to switch between two placement modes:
* **Random Mode:** Places a random block from your hotbar (slots 1–9), respecting slot weights just like a classic trowel.
* **Wall Mode:** Creates natural vertical gradients using your hotbar order (left = bottom, right = top) blended with 3D Simplex Noise so transitions look organic instead of flat stripes.
  * `Shift + Right-Click` the bottom block and top block of your wall to set the height range (`Y_min` → `Y_max`).

<!-- GIF 2 (5–8 sec): Marking bottom & top with Shift+Right-Click, then quickly filling a wall with a smooth gradient -->

### 2. Replace Mode
Press **`Shift + R`** to toggle **Replace Mode**, then **Left-Click** existing blocks to swap them directly with your active palette (works with both Random and Wall mode):
* Preserves block orientation and shape on **logs, stairs, slabs, and walls**.
* Drops normal Vanilla items from the replaced blocks.
* Safely protects containers (chests, furnaces, shulkers), doors, and unbreakable blocks like Bedrock.

<!-- GIF 3 (5–8 sec): Swapping plain stone bricks and stairs on an existing wall into a textured gradient -->

### 3. Chest, Barrel & Shulker Box Linking
Tired of refilling your hotbar every 30 seconds? `Shift + Right-Click` any **Chest, Double Chest, Barrel, or Shulker Box** to link your trowel to it:
* **Top row (slots 1–9):** Acts as your **palette** with a **1-block palette lock** (the last block in each palette slot is never consumed, so your pattern stays intact).
* **Lower rows (slots 10+):** Acts as your **supply buffer** and gets used up first.
* Works seamlessly with both normal placement and Replace Mode, and automatically unlinks if the container is broken.

<!-- Screenshot 1: Linked chest inventory showing top row palette + lower row buffer, with the subtle fade-out status text visible -->

### 4. Subtle Vanilla Feedback
No clunky menus or permanent HUD clutter — switching modes or linking containers shows clean, fade-out Vanilla text right above your hotbar, plus clear item tooltips.

---

## Tiers & Crafting

Craft Iron, Golden, and Diamond trowels diagonally using **1 Stick + 2 Ingots/Diamonds** (or upgrade Diamond to Netherite in a **Smithing Table**). All tiers support **Anvil repair**, **Unbreaking**, and **Mending**.

| Tier | Durability | Container Link Range | Repair / Upgrade |
| :--- | :---: | :---: | :--- |
| **Iron Trowel** | 250 | 16 blocks | Iron Ingot (Anvil) |
| **Golden Trowel** | 32 | 24 blocks | Gold Ingot (Anvil, high enchantability) |
| **Diamond Trowel** | 1,561 | 48 blocks | Diamond (Anvil) |
| **Netherite Trowel** | 2,031 | 96 blocks | Smithing Table + Netherite Ingot (Fire-resistant) |

<!-- Screenshot 2: Clean crafting recipe grid showing the diagonal trowel recipe + all 4 trowel tiers -->

---

## Controls Quick Reference

| Action | Default Control |
| :--- | :--- |
| Place block (from hotbar or linked container) | `Right-Click` |
| Switch mode (Random ↔ Wall) | `R` *(rebindable)* |
| Toggle Replace Mode | `Shift + R` |
| Replace existing block *(when Replace Mode is ON)* | `Left-Click` |
| Mark wall bottom / top *(in Wall Mode)* | `Shift + Right-Click` on block |
| Link / unlink Chest, Barrel, or Shulker Box | `Shift + Right-Click` on container |

---

## Requirements & Compatibility

* **Minecraft:** `1.21.1` (Fabric)
* **Required Dependencies:** [Fabric API](https://modrinth.com/mod/fabric-api) *(no Kotlin or extra libraries required)*
* **Environment:** Required on both **Client and Server**
* **Languages:** English (`en_us`) and Swedish (`sv_se`)
* **Modpacks:** Licensed under **MIT** — feel free to include this mod in any modpack!

> **Beta Notice (`0.1.0`):** This is the first public beta release. Feedback, balance suggestions, and bug reports are very welcome!
