# MongeCAD Web Lite

Osekaná webová varianta MongeCADu postavená na Kotlin/Wasm a Compose Multiplatform.

## První etapa

- Mongeovo 2D plátno s osou x₁₂
- body zadané půdorysem a nárysem
- úsečky a přímky mezi existujícími body
- výběr, mazání, posun, zoom a historie zpět/vpřed
- světlý a tmavý motiv

Záměrně chybí OpenGL/3D okno, PDF a tiskový export, výplně a occlusion,
průniky objektů a další výpočetně nebo platformně náročné desktopové funkce.

## Spuštění

```bash
./gradlew wasmJsBrowserDevelopmentRun
```

Produkční sestavení:

```bash
./gradlew wasmJsBrowserDistribution
```

Výstup vznikne v `build/dist/wasmJs/productionExecutable`.

## Lokalizace (cs / sk / en)

Stejný princip jako na desktopu: **český text ve zdrojáku je klíč překladu**, `i18n.Text`
a `tr("… {0}", x)` ho přeloží za běhu.

- `composeResources/files/i18n/en.tsv`, `sk.tsv` – kopie desktopových slovníků
  (`Deskav4/src/main/resources/i18n/`), při přenosu změn z desktopu je zkopíruj znovu.
- `composeResources/files/i18n/web-en.tsv`, `web-sk.tsv` – texty, které má jen web
  (úvodní obrazovka, webové menu, 3D náhled…). Nový webový text přidej do obou.
- Slovník se načítá asynchronně (`loadTranslations`) – před prvním vykreslením a při změně jazyka.
- Jazyk „Auto“ přebírá volbu z přepínače na stránkách webu (`localStorage["mongecad-lang"]`,
  událost `mongecad-lang`), jinak jazyk prohlížeče. Změna jazyka v Nastavení aplikace přepne
  i stránku (`window.mcSetLanguage` ze `site-i18n.js`).

Stránky webu překládá `site-i18n.js` v kořeni webu; jeho zdroje a postup jsou v `../i18n/`.

Tutoriály a samostatné úlohy z desktopu se na web nepřenášejí – při 3cestném mergi
desktopových změn je potřeba jejich háčky (`tutorialSession`, `TutorialTargetFrame`,
`challenge.*`) odstranit.
