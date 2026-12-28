# AGENTS.md – Låsta regler för Anton's Trowel

Detta projekt är ett Fabric-mod (**Anton's Trowel**, mod-ID: `antons_trowel`) byggt specifikt för **Minecraft 1.21.1** (kompatibelt med modpacket **Additive 1.21.1**).

---

## Arbetssätt & kommunikation
- **Pedagogisk mittemellan-nivå:** Förklara på enkel, tydlig svenska *vad som händer* och hur delarna hänger ihop, så att användaren lär sig grunderna i moddning utan att bli överöst av råa Java-klassnamn, metodsignaturer eller långa filsökvägar. Förenkla inte heller bort själva lärandet — håll en bra balans.
- **Behåll engelska ord på engelska:** Översätt inte engelska Minecraft-ord eller tekniska termer till svenska (använd t.ex. *Trowel*, *Stick*, *Iron Ingot*, *item*, *recipe*, *hotbar*, *registry*, *entrypoint*, *mappings*).
- **Stegvis teknisk nivå:** Introducera högst 1–2 nya tekniska begrepp per steg och förklara dem kort första gången de dyker upp. Bygg gradvis upp den tekniska nivån över tid när användaren förstår tidigare begrepp.
- **Kort förklaring per fil:** Förklara kort (2–3 meningar) vad varje ny fil gör och varför den behövs, på begriplig nivå.
- **Plan före ändring:** Presentera alltid en kort, lättläst plan innan större ändringar eller nya funktioner implementeras.
- **Verifiera alltid bygget:** Kör `./gradlew build` efter varje delsteg för att säkerställa att projektet kompilerar och bygger grönt.

---

## Låst målversion & miljö
- **Minecraft-version:** Låst till **Minecraft 1.21.1** — **INTE** 1.20.x, **INTE** 1.21.2+, **INTE** 1.21.4+, **INTE** 26.x.
- **Java-version:** Moddet kompileras alltid för **Java 21** (`release = 21`).
- **Mappings:** **Official Mojang Mappings** (+ Parchment `2024.11.17`) **endast**.
  - Blanda **aldrig** in Yarn-namn som `Identifier`, `World`, `PlayerEntity`, `ItemPlacementContext`, `ActionResult`, osv.
  - Använd alltid Mojang-namn (`ResourceLocation`, `Level`, `Player`, `BlockPlaceContext`, `InteractionResult`, osv.).
- **Split sources (`src/main` + `src/client`):**
  - Importera **aldrig** `net.minecraft.client.*` (eller klient-only Fabric API-klasser) i `src/main`.
  - All klientkod (rendering, keybindings, klient-skärmar) hör hemma i `src/client`.

---

## 1.21.1-specifika API- och resursregler
- **ResourceLocation:** Använd alltid `ResourceLocation.fromNamespaceAndPath(MOD_ID, "namn")` (eller hjälparen `AntonsTrowel.id("namn")`). Konstruktorn är skyddad i 1.21.
- **Item-registrering:** Registrera items direkt via:
  ```java
  Registry.register(BuiltInRegistries.ITEM, id, new TrowelItem(...))
  ```
  Använd **INTE** 1.21.2+-mönstret med `ResourceKey`-fabrik (`Items.registerItem` / `Item.Properties#setId`).
- **Item-modeller:** Placera item-modeller i `src/main/resources/assets/antons_trowel/models/item/<item>.json` med `"parent": "item/handheld"`.
  - Skapa **INTE** `assets/<modid>/items/` (det är för Minecraft 1.21.4+).
- **Datapack-mappar (singular):** Använd singular-mappar som `src/main/resources/data/antons_trowel/recipe/` (inte `recipes/`).
  - Receptresultat i JSON ska använda nyckeln `"id"` (inte `"item"`).

---

## Regler för framtida v.2 (höjdgradient, Simplex Noise, kistlänkning)
- **Inställningar på items:** Spara data med `DataComponentType` (ej gammal `CompoundTag`/NBT direkt på `ItemStack`).
- **Keybindings:** Använd `String`-kategori i `KeyMapping` (ej 1.21.9 `KeyMapping.Category`).
- **Nätverkspaket (C2S):** Registrera alltid `PayloadTypeRegistry.playC2S().register(...)` **före** `ServerPlayNetworking.registerGlobalReceiver(...)`.
- **Blockplacering:** Placera alltid block på **serversidan** via `BlockItem#place(new BlockPlaceContext(...))`.
- **Kistlänkning:** Läs och dra block från länkade kistor via **Fabric Transfer API** (`ItemStorage.SIDED`) inuti `try (Transaction tx = Transaction.openOuter()) { ... }`.
