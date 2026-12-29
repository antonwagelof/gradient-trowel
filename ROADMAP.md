# ROADMAP – Anton's Trowel (Minecraft 1.21.1 / Fabric)

Detta dokument samlar status och framtida idéer för **Anton's Trowel**.
Målet är ett byggverktyg som känns som en **naturlig del av Vanilla Minecraft** (matchat mot Vanilla 1.21 + *Stay True*), med smidig byggkänsla inspirerad av bl.a. **Axiom**.

Teckenförklaring: `[x]` Klart · `[~]` Byggt – under speltest · `[ ]` Planerat / idé

---

## Klart (v.1 – Grunden)
- [x] 4 Vanilla-tiers med **Variant B**-pixelart (*Stay True*-inspirerad palett):
  - **Iron Trowel** (`250` durability, `16` block länkräckvidd)
  - **Golden Trowel** (`32` durability, `24` block länkräckvidd, hög enchantability)
  - **Diamond Trowel** (`1 561` durability, `48` block länkräckvidd)
  - **Netherite Trowel** (`2 031` durability, `96` block länkräckvidd, eldresistent, *Smithing Table*)
- [x] Slumpmässig blockplacering från hotbar (slot 0–8) på serversidan.
- [x] Anvil-reparation med respektive material + **Unbreaking** och **Mending**.
- [x] Automatiska **Fabric GameTests** (`.\gradlew.bat runGametest` – 14 tester som körs vid varje `build`).

---

## Byggt – under speltest (v.2-kärnan)
- [~] **Vägg-läge (Höjdgradient + 2-lagers FBM 3D Simplex Noise):**
  - Växla **Slump ↔ Vägg** med **`R`**, markera `Y_min`/`Y_max` med **Shift + högerklick**.
  - Kalibrerade värden (`scale = 6.0`, `strength = 70%`, `dither = 20%`) med mjuk `0.12 → 0.88` kantmarginal.
- [~] **Ersättningsläge (`Shift + R` + vänsterklick):**
  - 60% grävhastighet på sten, jord/grus och trä (skalar per tier).
  - Bevarar riktning/form på stockar, trappor, slabs och murar, droppar vanliga Vanilla-drops och skyddar kistor/ugnar/Bedrock/dörrar.
- [~] **Kist-, Barrel- & Shulker-länkning (Fabric Transfer API):**
  - **Shift + högerklick** på Chest / Double Chest / Barrel / Shulker Box för att länka/avlänka (auto-avlänkas om kistan tas bort).
  - **Översta raden (slot 0–8)** = palett med **1-blocks palettlås**; **undre rader (slot 9+)** = buffer som förbrukas först.
  - Funkar med både vanlig placering och Ersättningsläge.
- [~] **Vanilla fade-out status-popup:**
  - Ren vit skuggad text ovanför item-namnet som tonar bort på 40 ticks (gult/rött vid varning) + korta Vanilla-varningar i actionbar.

---

## Kvar i idébanken (framtida steg)
- [ ] **Riktningslås (#5):** Toggle som t.ex. låser *Logs* stående oavsett vilken sida man klickar på.
- [ ] **Trowel-meny / GUI (#4) & sparade Presets:** Ren Vanilla-meny för att justera skala/styrka, avlänka kista och spara namngivna mönster (t.ex. *"Borgmur"*, *"Skogsstig"*, *"Tak"*).
- [ ] **Skogsstig (Mitt→Kant + Noise) & fler presets:** Automatisk kant-detektering mot gräs/omgivning för slingrande stigar.
- [ ] **Shulker Box i eget inventory & 3×3-pensel:** Dra block ur Shulker Box i ryggsäcken och valfri 3×3-ersättningspensel på stora fasader.
- [ ] **Eventuell Enchantment-koppling & finjustering av tier-balans** efter speltest i Survival.
