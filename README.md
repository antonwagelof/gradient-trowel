# Gradient Trowel

I made this mod for my own survival world because I wanted a Vanilla-style trowel that could do wall gradients, block replacing, and pull blocks from a nearby chest. Sharing it here in case anyone else wants to use it too.

![Wall Mode gradient in action](docs/media/wall-mode.webp)

## What it does

**Random & Wall Mode (`R`)**  
In Random mode it places a random block from your hotbar, just like a normal trowel. Switch to Wall mode to build vertical gradients using your hotbar order (left = bottom, right = top) with some 3D noise mixed in so it doesn't look like flat stripes. `Shift + Right-Click` the bottom and top of your wall to set the height.

![Replace Mode swapping blocks](docs/media/replace-mode.webp)

**Replace Mode (`Shift + R`)**  
Turn on Replace mode and `Left-Click` existing blocks to swap them with your palette. Keeps the rotation on logs, stairs, slabs, and walls, drops normal items, and skips chests/furnaces/doors/bedrock.

**Chest, Barrel & Shulker Linking (`Shift + Right-Click`)**  
`Shift + Right-Click` a chest, double chest, barrel, or shulker box to link it. The top row is your palette (it keeps at least 1 block in each slot so your pattern stays), and the rows below are used as your supply buffer first.

![Linked chest with status text](docs/media/chest-linking.jpg)

## Tiers & Crafting

Crafted diagonally with **1 Stick + 2 Iron / Gold / Diamonds**, or upgraded to Netherite in a **Smithing Table**. Supports Anvil repair, Unbreaking, and Mending.

* **Iron:** 250 durability, 16 block link range
* **Golden:** 32 durability, 24 block link range
* **Diamond:** 1,561 durability, 48 block link range
* **Netherite:** 2,031 durability, 96 block link range, fire-resistant

<!-- Optional future screenshot: Crafting Table recipe + all 4 trowels in hotbar (docs/media/crafting-tiers.png) -->

## Controls

* `Right-Click` — Place block
* `R` — Switch Random / Wall mode *(rebindable)*
* `Shift + R` — Toggle Replace mode
* `Left-Click` *(Replace mode)* — Swap existing block
* `Shift + Right-Click` — Set wall bottom/top, or link/unlink a container

## Info

* Fabric, only needs [Fabric API](https://modrinth.com/mod/fabric-api) (needed on both client and server)
* English and Swedish translations included
* MIT license, feel free to use in modpacks
* Still in beta (`0.1.0`), let me know on [GitHub](https://github.com/antonwagelof/gradient-trowel/issues) if you find a bug!
