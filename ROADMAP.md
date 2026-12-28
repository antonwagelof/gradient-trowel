# ROADMAP – Anton's Trowel (Minecraft 1.21.1 / Fabric)

Detta dokument samlar visionen och framtida funktioner för **Anton's Trowel**.
Målet är ett byggverktyg som känns som en **naturlig del av Vanilla Minecraft** (matchat mot Vanilla 1.21 + *Stay True*), med smidig byggkänsla inspirerad av bl.a. **Axiom**.

---

## Klart (v.1 – Grunden)
- [x] 4 Vanilla-tiers med **Variant B**-pixelart (*Stay True*-inspirerad palett):
  - **Iron Trowel** (`250` durability)
  - **Golden Trowel** (`32` durability, hög enchantability)
  - **Diamond Trowel** (`1 561` durability)
  - **Netherite Trowel** (`2 031` durability, eldresistent, uppgraderas i *Smithing Table*)
- [x] Slumpmässig blockplacering från hotbar (slot 0–8) på serversidan.
- [x] Anvil-reparation med respektive material + **Unbreaking** och **Mending**.
- [x] Automatiska **Fabric GameTests** (`.\gradlew.bat runGametest`) som verifierar placering, durability, Anvil, Enchantments och recept.

---

## Idébank för v.2 (Funktioner att bygga stegvis)

### 1. Höjdgradient
- Låt blockpaletten skifta gradvis efter höjd (Y-led), t.ex. mörkare *Deepslate* längst ner på en mur, *Stone Bricks* i mitten och *Mossy*/*Copper* upptill.
- Snabb markering av botten (`Y_min`) och topp (`Y_max`) direkt på väggen man bygger.

### 2. Simplex Noise & "Organic Weathering"
- Ersätt ren slump (som lätt ser "brusig" och konstgjord ut) med **3D Simplex Noise** så blocken bildar naturliga sjok och mönster.
- **Kombinerat läge (Höjdgradient + Noise):** Lägger ett justerbart Noise-offset på höjden så övergångarna blir mjuka och organiska istället för raka ränder.
- Justerbar klumpstorlek (*scale*) och slumptalsfrö (*seed*) – inspirerat av Axioms textureringsverktyg.

### 3. Kist- & Shulker-länkning
- Länka en **Chest**, **Barrel** eller **Shulker Box** till troweln (t.ex. via en egen Vanilla-känsla **Enchantment** som *Supply*/*Tether* + *Lodestone*-liknande Shift-klick) så troweln automatiskt drar block därifrån via **Fabric Transfer API**.
- **Bonusidé:** Stöd för att dra block direkt ur en **Shulker Box i spelarens eget inventory** (perfekt vid tak- och tornbyggen).

### 4. Spara mönster (Presets) & Trowel-meny (GUI)
- Spara inställningar (läge, palettordning, Noise-skala, höjdgradient) som namngivna **Presets** (t.ex. *"Borgmur"*, *"Skogsstig"*) för att enkelt återanvända samma stil på nästa bygge.
- Ren, Vanilla-stilad meny på snabbknapp (t.ex. `G`) för att justera inställningar utan krångel.

### 5. Riktningslås (Orientation Lock – Toggle)
- En enkel av/på-växel som låser blockens riktning/axel, t.ex. så att **Logs** alltid placeras stående oavsett vilken sida man klickar på.

### 6. Ersättningsläge (Replace Mode)
- Klicka på en redan byggd vägg (t.ex. ren *Stone Bricks*) för att byta ut befintliga block mot texturerade block ur paletten.
- **Smart skydd & bevarande:**
  - Ersätter bara säkra byggblock (aldrig kistor, dörrar, skyltar osv.).
  - Bevarar blocktillstånd (*facing*, *half*, *axis*, *waterlogged*) när t.ex. en *Stair* eller *Log* byts ut.
  - Lämnar tillbaka det utbytta blocket till spelarens inventory i Survival.
- **Bonusidé:** Valfri **3×3-pensel** i ersättningsläge för snabba fasader (t.ex. på högre tiers).

### 7. Diskret förhandsvisning (HUD-ikon / Ghost Preview)
- Eftersom Noise och Höjdgradient är koordinatbaserade kan en diskret ikon vid siktet visa **exakt vilket block** som kommer placeras/ersättas härnäst, samt om *Riktningslås* eller *Ersättningsläge* är aktivt.

### 8. Tier-balans (öppen fråga inför v.2)
- Bestämma om högre tiers (Iron → Golden → Diamond → Netherite) främst ger **mer durability / större räckvidd / fler sparade mönster**, eller om vissa avancerade funktioner låses upp per tier.

---

## Rekommenderad byggordning för v.2
1. **Fas 2.1 – Grundarkitektur + Riktningslås (#5) & Ersättningsläge (#6):**
   Bygger den gemensamma grunden (`DataComponentType` på itemet, `KeyMapping` i `src/client` och C2S-nätverkspaket) samtidigt som vi direkt får två superanvändbara byggfunktioner.
2. **Fas 2.2 – Höjdgradient (#1) + Simplex Noise (#2):**
   Kopplas rakt in på samma `DataComponentType` så vi får den fulla "Organic Weathering"-effekten (som i mur-exemplet).
3. **Fas 2.3 – Trowel-meny (GUI) + Spara Presets (#4) + HUD-indikator (#7):**
   Gör det lekande lätt att se och byta lägen, skala och sparade stilar.
4. **Fas 2.4 – Kist- & Shulker-länkning (#3) + Enchantment:**
   Lägger till Fabric Transfer API (`ItemStorage.SIDED`) och länkning mot kistor/shulkers.
