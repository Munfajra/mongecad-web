/* Vygenerováno skriptem i18n/build-site-i18n.py – needitovat ručně. */
/*
 * Jazyk webu mongecad.cz: čeština (výchozí obsah stránek), slovenština a angličtina.
 *
 * Stránky jsou napsané česky; skript při načtení najde textové bloky, jejichž český obsah
 * je ve slovníku, a vymění je za překlad. Přepínač v hlavičce mění jazyk bez obnovení
 * stránky. Volba se ukládá do localStorage pod klíčem "mongecad-lang" – stejný klíč čte
 * i MongeCAD Web, takže aplikace mluví stejným jazykem jako web.
 */
(function () {
  'use strict';

  var STORAGE_KEY = 'mongecad-lang';
  var LANGS = ['cs', 'sk', 'en'];
  var LABELS = { cs: 'CZ', sk: 'SK', en: 'EN' };
  var NAMES = { cs: 'Čeština', sk: 'Slovenčina', en: 'English' };
  var COLUMN = { en: 0, sk: 1 };

  var DICT = {
"MongeCAD — program na deskriptivní geometrii a rýsování zdarma": [
"MongeCAD — free software for descriptive geometry and technical drawing",
"MongeCAD — program na deskriptívnu geometriu a rysovanie zadarmo"
],
"Program na deskriptivní geometrii a&nbsp;rýsování zdarma": [
"Free software for descriptive geometry and&nbsp;technical drawing",
"Program na deskriptívnu geometriu a&nbsp;rysovanie zadarmo"
],
"Mongeovo promítání online v prohlížeči — MongeCAD Web": [
"Monge projection online in your browser — MongeCAD Web",
"Mongeovo premietanie online v prehliadači — MongeCAD Web"
],
"Domů": [
"Home",
"Domov"
],
"Stažení": [
"Download",
"Na stiahnutie"
],
"O programu": [
"About",
"O programe"
],
"Návody a úlohy": [
"Tutorials and tasks",
"Návody a úlohy"
],
"MongeCAD je aplikace pro vytváření a řešení úloh <strong>deskriptivní geometrie</strong> — Mongeovo promítání, axonometrie, kótované promítání, rýsování v&nbsp;rovině a&nbsp;stereometrie.": [
"MongeCAD is an application for creating and solving problems in <strong>descriptive geometry</strong> — Monge projection, axonometry, dimensioned projection, drawing in&nbsp;the plane and&nbsp;solid geometry.",
"MongeCAD je aplikácia na tvorbu a riešenie úloh <strong>deskriptívnej geometrie</strong> — Mongeovo premietanie, axonometria, kótované premietanie, rysovanie v&nbsp;rovine a&nbsp;stereometria."
],
"<a class=\"btn-primary\" href=\"stazeni.html\">Stáhnout MongeCAD</a>": [
"<a class=\"btn-primary\" href=\"stazeni.html\">Download MongeCAD</a>",
"<a class=\"btn-primary\" href=\"stazeni.html\">Stiahnuť MongeCAD</a>"
],
"Funkce plné verze": [
"Features of the full version",
"Funkcie plnej verzie"
],
"<svg></svg>Pět režimů promítání": [
"<svg></svg>Five projection modes",
"<svg></svg>Päť režimov premietania"
],
"Mongeovo promítání (půdorys + nárys), axonometrie (kolmá, šikmá, kosoúhlá...), kótované promítání, čistě 2D rýsování v&nbsp;rovině a&nbsp;řezy těles (stereometrie).": [
"Monge projection (plan view + elevation), axonometry (orthogonal, oblique, cavalier...), dimensioned projection, pure 2D drawing in&nbsp;the plane and&nbsp;sections of solids (solid geometry).",
"Mongeovo premietanie (pôdorys + nárys), axonometria (kolmá, šikmá, kosouhlá...), kótované premietanie, čisto 2D rysovanie v&nbsp;rovine a&nbsp;rezy telies (stereometria)."
],
"<svg></svg>Bohatá paleta objektů": [
"<svg></svg>A rich set of objects",
"<svg></svg>Bohatá paleta objektov"
],
"Aplikace nabízí konstrukce všech základních objektů (body, přímky, úsečky, oblouky, kuželosečky, křivky) a umožňuje přímo konstruovat složité objekty - kulové plochy, kužely, válce, hranoly, jehlany a rotační a přímkové plochy.": [
"The application offers constructions of all basic objects (points, lines, segments, arcs, conics, curves) and lets you construct complex objects directly - spheres, cones, cylinders, prisms, pyramids and surfaces of revolution and ruled surfaces.",
"Aplikácia ponúka konštrukcie všetkých základných objektov (body, priamky, úsečky, oblúky, kužeľosečky, krivky) a umožňuje priamo konštruovať zložité objekty - guľové plochy, kužele, valce, hranoly, ihlany a rotačné a priamkové plochy."
],
"<svg></svg>Návody a samostatné úlohy": [
"<svg></svg>Tutorials and standalone tasks",
"<svg></svg>Návody a samostatné úlohy"
],
"Interaktivní návody vás krok za krokem provedou základními konstrukcemi ve všech režimech. Přes 120 samostatných úloh s&nbsp;náhodně generovaným zadáním si pak vyřešíte sami — program řešení zkontroluje a&nbsp;za splněné úlohy získáváte body.": [
"Interactive tutorials guide you step by step through the basic constructions in every mode. You can then solve over 120 standalone tasks with&nbsp;randomly generated assignments on your own — the program checks your solution and&nbsp;you earn points for every task you complete.",
"Interaktívne návody vás krok za krokom prevedú základnými konštrukciami vo všetkých režimoch. Viac ako 120 samostatných úloh s&nbsp;náhodne generovaným zadaním potom vyriešite sami — program riešenie skontroluje a&nbsp;za splnené úlohy získavate body."
],
"<svg></svg>Živá 3D vizualizace": [
"<svg></svg>Live 3D visualization",
"<svg></svg>Živá 3D vizualizácia"
],
"Vše nakreslené se okamžitě promítá do interaktivního 3D pohledu s&nbsp;volnou kamerou.": [
"Everything you draw is instantly shown in an interactive 3D view with&nbsp;a free camera.",
"Všetko nakreslené sa okamžite premieta do interaktívneho 3D pohľadu s&nbsp;voľnou kamerou."
],
"<svg></svg>Ukládání a export": [
"<svg></svg>Saving and export",
"<svg></svg>Ukladanie a export"
],
"Vlastní formát <code>.monge</code> pro ukládání a&nbsp;sdílení konstrukcí, vektorový export výkresů do&nbsp;PDF, undo/redo a&nbsp;automatické obnovení práce při nečekaném ukončení.": [
"Its own <code>.monge</code> format for saving and&nbsp;sharing constructions, vector export of drawings to&nbsp;PDF, undo/redo and&nbsp;automatic recovery of your work after an unexpected exit.",
"Vlastný formát <code>.monge</code> na ukladanie a&nbsp;zdieľanie konštrukcií, vektorový export výkresov do&nbsp;PDF, undo/redo a&nbsp;automatické obnovenie práce pri nečakanom ukončení."
],
"<svg></svg>Kompatibilita napříč aplikací": [
"<svg></svg>Compatibility across the application",
"<svg></svg>Kompatibilita naprieč aplikáciou"
],
"Každý výkres můžete převést do jakékoli ze tří promítacích metod — například výkres v&nbsp;Mongeově promítání lze převést do kosoúhlého promítání.": [
"Any drawing can be converted to any of the three projection methods — for example, a drawing in&nbsp;Monge projection can be converted to oblique projection.",
"Každý výkres môžete previesť do ktorejkoľvek z troch premietacích metód — napríklad výkres v&nbsp;Mongeovom premietaní možno previesť do kosouhlého premietania."
],
"Ukázky z&nbsp;aplikace": [
"Screenshots from&nbsp;the application",
"Ukážky z&nbsp;aplikácie"
],
"Pár záběrů z&nbsp;běžné práce v&nbsp;programu.": [
"A few shots from&nbsp;everyday work in&nbsp;the program.",
"Pár záberov z&nbsp;bežnej práce v&nbsp;programe."
],
"Řez kužele rovinou — hlavní okno, tmavý režim.": [
"Plane section of a cone — main window, dark mode.",
"Rez kužeľa rovinou — hlavné okno, tmavý režim."
],
"Průnik rotačního hyperboloidu a&nbsp;koule — 3D náhled.": [
"Intersection of a hyperboloid of revolution and&nbsp;a sphere — 3D preview.",
"Prienik rotačného hyperboloidu a&nbsp;gule — 3D náhľad."
],
"Eliptický řez kužele v axonometrii.": [
"Elliptic section of a cone in axonometry.",
"Eliptický rez kužeľa v axonometrii."
],
"Ukázky výstupů": [
"Output samples",
"Ukážky výstupov"
],
"Výkresy lze exportovat jak v&nbsp;rastrové podobě, tak ve vektorovém PDF. Samotné 3D prostředí pak poskytuje export fotky scény ve formátu PNG.": [
"Drawings can be exported both as&nbsp;raster images and as vector PDF. The 3D environment itself can also export a snapshot of the scene as PNG.",
"Výkresy možno exportovať v&nbsp;rastrovej podobe aj vo vektorovom PDF. Samotné 3D prostredie potom poskytuje export fotky scény vo formáte PNG."
],
"Průnik válce a&nbsp;hyperboloidu — axonometrický výkres.": [
"Intersection of a cylinder and&nbsp;a hyperboloid — axonometric drawing.",
"Prienik valca a&nbsp;hyperboloidu — axonometrický výkres."
],
"Průsečnice 2 rovin v kótovaném promítání.": [
"Intersection line of 2 planes in dimensioned projection.",
"Priesečnica 2 rovín v kótovanom premietaní."
],
"Průnik torusu tečnou rovinou.": [
"Section of a torus by a tangent plane.",
"Rez anuloidu dotykovou rovinou."
],
"Řez kulové plochy v MP.": [
"Section of a sphere in Monge projection.",
"Rez guľovej plochy v MP."
],
"Řez válce v kolmé axonometrii.": [
"Section of a cylinder in orthogonal axonometry.",
"Rez valca v kolmej axonometrii."
],
"Řez válce v kolmé axonometrii (3D render).": [
"Section of a cylinder in orthogonal axonometry (3D render).",
"Rez valca v kolmej axonometrii (3D render)."
],
"Licence": [
"Licence",
"Licencia"
],
"Podpořit vývoj": [
"Support development",
"Podporiť vývoj"
],
"Stáhnout MongeCAD zdarma — Windows a Linux": [
"Download MongeCAD for free — Windows and Linux",
"Stiahnuť MongeCAD zadarmo — Windows a Linux"
],
"Aktuální verze: <strong>1.5.0</strong> (listopad 2026). Všechny balíčky obsahují všechny potřebné knihovny včetně veškerých závislostí, Javu není třeba instalovat. <a href=\"https://github.com/Munfajra/MongeCAD-releases/releases\">GitHub&nbsp;→</a>": [
"Current version: <strong>1.5.0</strong> (November 2026). All packages contain every required library including all dependencies, there is no need to install Java. <a href=\"https://github.com/Munfajra/MongeCAD-releases/releases\">GitHub&nbsp;→</a>",
"Aktuálna verzia: <strong>1.5.0</strong> (november 2026). Všetky balíčky obsahujú všetky potrebné knižnice vrátane všetkých závislostí, Javu netreba inštalovať. <a href=\"https://github.com/Munfajra/MongeCAD-releases/releases\">GitHub&nbsp;→</a>"
],
"<a href=\"changelog.html\">Co je nového ve verzi 1.5.0? Prohlédnout changelog&nbsp;→</a>": [
"<a href=\"changelog.html\">What's new in version 1.5.0? See the changelog&nbsp;→</a>",
"<a href=\"changelog.html\">Čo je nové vo verzii 1.5.0? Pozrieť changelog&nbsp;→</a>"
],
"Instalátor (EXE), 64-bit · 125&nbsp;MB · Windows 10/11": [
"Installer (EXE), 64-bit · 125&nbsp;MB · Windows 10/11",
"Inštalátor (EXE), 64-bit · 125&nbsp;MB · Windows 10/11"
],
"Stáhnout MongeCAD-1.5.0-setup.exe": [
"Download MongeCAD-1.5.0-setup.exe",
"Stiahnuť MongeCAD-1.5.0-setup.exe"
],
"Instaluje se do profilu uživatele, nevyžaduje oprávnění správce.": [
"Installs into the user profile, no administrator rights required.",
"Inštaluje sa do profilu používateľa, nevyžaduje oprávnenia správcu."
],
"<strong>Upozornění při instalaci:</strong> Instalátor momentálně není opatřen digitálním podpisem, takže Windows při spuštění pravděpodobně zobrazí varování „Systém Windows ochránil váš počítač“ (SmartScreen) nebo upozornění na neznámého vydavatele. Instalaci povolíte kliknutím na <strong>„Další informace“</strong> a poté <strong>„Přesto spustit“</strong>. Podobné varování se může objevit i&nbsp;v&nbsp;prohlížeči při stahování — zvolte „Zachovat“ / „Přesto stáhnout“.": [
"<strong>Installation notice:</strong> The installer is currently not digitally signed, so Windows will probably show the warning “Windows protected your PC” (SmartScreen) or a notice about an unknown publisher when you run it. Allow the installation by clicking <strong>“More info”</strong> and then <strong>“Run anyway”</strong>. A similar warning may also appear in&nbsp;your&nbsp;browser while downloading — choose “Keep” / “Download anyway”.",
"<strong>Upozornenie pri inštalácii:</strong> Inštalátor momentálne nie je opatrený digitálnym podpisom, takže Windows pri spustení pravdepodobne zobrazí varovanie „Systém Windows ochránil váš počítač“ (SmartScreen) alebo upozornenie na neznámeho vydavateľa. Inštaláciu povolíte kliknutím na <strong>„Ďalšie informácie“</strong> a potom <strong>„Aj tak spustiť“</strong>. Podobné varovanie sa môže objaviť aj&nbsp;v&nbsp;prehliadači pri sťahovaní — zvoľte „Zachovať“ / „Aj tak stiahnuť“."
],
"Archiv ZIP, 64-bit · 151&nbsp;MB · bez instalace": [
"ZIP archive, 64-bit · 151&nbsp;MB · no installation",
"Archív ZIP, 64-bit · 151&nbsp;MB · bez inštalácie"
],
"Stáhnout MongeCAD-1.5.0-portable_windows.zip": [
"Download MongeCAD-1.5.0-portable_windows.zip",
"Stiahnuť MongeCAD-1.5.0-portable_windows.zip"
],
"Rozbalte archiv a spusťte <code>MongeCAD\\bin\\MongeCAD.exe</code>.": [
"Extract the archive and run <code>MongeCAD\\bin\\MongeCAD.exe</code>.",
"Rozbaľte archív a spustite <code>MongeCAD\\bin\\MongeCAD.exe</code>."
],
"Balíček .deb, amd64 · 132&nbsp;MB": [
".deb package, amd64 · 132&nbsp;MB",
"Balíček .deb, amd64 · 132&nbsp;MB"
],
"Stáhnout mongecad_1.5.0_amd64.deb": [
"Download mongecad_1.5.0_amd64.deb",
"Stiahnuť mongecad_1.5.0_amd64.deb"
],
"Instalace: <code>sudo apt install ./mongecad_1.5.0_amd64.deb</code>": [
"Installation: <code>sudo apt install ./mongecad_1.5.0_amd64.deb</code>",
"Inštalácia: <code>sudo apt install ./mongecad_1.5.0_amd64.deb</code>"
],
"Archiv ZIP, x86-64 · 157&nbsp;MB · bez instalace": [
"ZIP archive, x86-64 · 157&nbsp;MB · no installation",
"Archív ZIP, x86-64 · 157&nbsp;MB · bez inštalácie"
],
"Stáhnout MongeCAD-1.5.0-portable_linux.zip": [
"Download MongeCAD-1.5.0-portable_linux.zip",
"Stiahnuť MongeCAD-1.5.0-portable_linux.zip"
],
"Rozbalte archiv a spusťte <code>MongeCAD/bin/MongeCAD</code>.": [
"Extract the archive and run <code>MongeCAD/bin/MongeCAD</code>.",
"Rozbaľte archív a spustite <code>MongeCAD/bin/MongeCAD</code>."
],
"Systémové požadavky": [
"System requirements",
"Systémové požiadavky"
],
"Windows 10/11 (64-bit) nebo Linux (x86-64)": [
"Windows 10/11 (64-bit) or Linux (x86-64)",
"Windows 10/11 (64-bit) alebo Linux (x86-64)"
],
"Grafická karta s&nbsp;podporou OpenGL (3D&nbsp;náhled)": [
"Graphics card with&nbsp;OpenGL support (3D&nbsp;preview)",
"Grafická karta s&nbsp;podporou OpenGL (3D&nbsp;náhľad)"
],
"Alespoň 300&nbsp;MB volného místa na disku": [
"At least 300&nbsp;MB of free disk space",
"Aspoň 300&nbsp;MB voľného miesta na disku"
],
"O programu — MongeCAD": [
"About — MongeCAD",
"O programe — MongeCAD"
],
"Jak MongeCAD vznikl": [
"How MongeCAD came to be",
"Ako MongeCAD vznikol"
],
"Jako čerstvě vystudovaný učitel matematiky a deskriptivní geometrie na PřF MUNI jsem se rozhodl, že zkusím doučovat online. Brzy jsem ale zjistil, že výuka deskriptivní geometrie přes obrazovku má svá úskalí.": [
"As a freshly graduated teacher of mathematics and descriptive geometry from the Faculty of Science at Masaryk University, I decided to try tutoring online. I soon found out, however, that teaching descriptive geometry over a screen has its pitfalls.",
"Ako čerstvo vyštudovaný učiteľ matematiky a deskriptívnej geometrie na PřF MUNI som sa rozhodol, že skúsim doučovať online. Čoskoro som však zistil, že výučba deskriptívnej geometrie cez obrazovku má svoje úskalia."
],
"Jedním z hlavních problémů bylo najít vhodný program: jednoduchý na pochopení, přehledný pro žáky a zároveň dostatečně svižný na to, aby se s ním pracovalo podobně rychle jako při rýsování do sešitu. Za půl roku jsem vyzkoušel několik aplikací, ale všechny jsem nakonec opustil ze stejného důvodu — pro pochopení výkresu je někdy potřeba podívat se na problém z jiného úhlu. A to doslova.": [
"One of the main problems was finding a suitable program: easy to understand, clear for students and at the same time quick enough to work with almost as fast as drawing in a notebook. Over half a year I tried several applications, but in the end I abandoned all of them for the same reason — to understand a drawing you sometimes need to look at the problem from a different angle. Literally.",
"Jedným z hlavných problémov bolo nájsť vhodný program: jednoduchý na pochopenie, prehľadný pre žiakov a zároveň dostatočne svižný na to, aby sa s ním pracovalo podobne rýchlo ako pri rysovaní do zošita. Za pol roka som vyskúšal niekoľko aplikácií, ale všetky som nakoniec opustil z rovnakého dôvodu — na pochopenie výkresu je niekedy potrebné pozrieť sa na problém z iného uhla. A to doslova."
],
"Vždy jsem se chtěl naučit programovat, ale nikdy jsem se k tomu pořádně nedostal. Po několika frustrujících hodinách online deskriptivní geometrie jsem si řekl, že to zkusím změnit a vytvořím aplikaci podle vlastních představ. Vždyť je to přece z velké části jen matematika — a ta mi jde. Tedy alespoň jsem si to tehdy myslel.": [
"I had always wanted to learn programming, but never really got around to it. After several frustrating hours of online descriptive geometry, I told myself I would try to change that and build an application the way I imagined it. After all, it is mostly just mathematics — and I am good at that. Or at least that is what I thought back then.",
"Vždy som sa chcel naučiť programovať, ale nikdy som sa k tomu poriadne nedostal. Po niekoľkých frustrujúcich hodinách online deskriptívnej geometrie som si povedal, že to skúsim zmeniť a vytvorím aplikáciu podľa vlastných predstáv. Veď je to predsa z veľkej časti len matematika — a tá mi ide. Teda aspoň som si to vtedy myslel."
],
"Předem upozorňuji, že nejsem profesionální programátor a na aplikaci je to místy znát. MongeCAD je hobby projekt, ze kterého se postupně vyklubala použitelná aplikace schopná vytvářet přehledné a přesné výkresy.": [
"Let me say up front that I am not a professional programmer, and in places the application shows it. MongeCAD is a hobby project that gradually grew into a usable application capable of creating clear and precise drawings.",
"Vopred upozorňujem, že nie som profesionálny programátor a na aplikácii je to miestami poznať. MongeCAD je hobby projekt, z ktorého sa postupne vykľula použiteľná aplikácia schopná vytvárať prehľadné a presné výkresy."
],
"MongeCAD je napsaný v jazyce Kotlin a pro 3D zobrazení využívá OpenGL. Výhodou tohoto jazyku byla poměrně přímočará migrace na webovou verzi. Cílem aplikace není nahradit profesionální CAD systémy, ale nabídnout jednoduchý a srozumitelný nástroj pro výuku, procvičování a vysvětlování deskriptivní geometrie.": [
"MongeCAD is written in Kotlin and uses OpenGL for 3D display. An advantage of this language was a fairly straightforward migration to the web version. The goal of the application is not to replace professional CAD systems, but to offer a simple and understandable tool for teaching, practising and explaining descriptive geometry.",
"MongeCAD je napísaný v jazyku Kotlin a na 3D zobrazenie využíva OpenGL. Výhodou tohto jazyka bola pomerne priamočiara migrácia na webovú verziu. Cieľom aplikácie nie je nahradiť profesionálne CAD systémy, ale ponúknuť jednoduchý a zrozumiteľný nástroj na výučbu, precvičovanie a vysvetľovanie deskriptívnej geometrie."
],
"Program dál postupně vylepšuji podle toho, co při výuce skutečně potřebuji — od rychlého rýsování základních konstrukcí až po 3D náhledy, export výkresů a funkce, které pomáhají lépe pochopit prostorové vztahy.": [
"I keep improving the program step by step based on what I actually need when teaching — from quick drawing of basic constructions to 3D previews, drawing export and features that help to better understand spatial relationships.",
"Program ďalej postupne vylepšujem podľa toho, čo pri výučbe skutočne potrebujem — od rýchleho rysovania základných konštrukcií až po 3D náhľady, export výkresov a funkcie, ktoré pomáhajú lepšie pochopiť priestorové vzťahy."
],
"Jak můžete pomoct": [
"How you can help",
"Ako môžete pomôcť"
],
"MongeCAD je zdarma a&nbsp;vyvíjí ho jeden člověk ve svém volném čase. I&nbsp;tak ale můžete pomoct:": [
"MongeCAD is free and&nbsp;developed by one person in their spare time. Even&nbsp;so, you can help:",
"MongeCAD je zadarmo a&nbsp;vyvíja ho jeden človek vo svojom voľnom čase. Aj&nbsp;tak však môžete pomôcť:"
],
"<svg></svg>Řekněte o něm dál": [
"<svg></svg>Spread the word",
"<svg></svg>Povedzte o ňom ďalej"
],
"Největší pomoc je, když se o&nbsp;programu dozvědí další studenti a&nbsp;vyučující deskriptivní geometrie. Sdílejte odkaz na tento web spolužákům, kolegům i&nbsp;kantorům.": [
"The biggest help is when other students and&nbsp;teachers of descriptive geometry learn about the&nbsp;program. Share a link to this website with classmates, colleagues and&nbsp;teachers.",
"Najväčšia pomoc je, keď sa o&nbsp;programe dozvedia ďalší študenti a&nbsp;vyučujúci deskriptívnej geometrie. Zdieľajte odkaz na tento web spolužiakom, kolegom aj&nbsp;učiteľom."
],
"<svg></svg>Hlaste chyby a nápady": [
"<svg></svg>Report bugs and ideas",
"<svg></svg>Hláste chyby a nápady"
],
"Narazili jste na chybu nebo vám chybí nějaká funkce? Napište to do <a href=\"https://github.com/Munfajra/MongeCAD-releases/issues\">Issues na GitHubu</a> nebo mně na email: <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a> - každé hlášení pomáhá program zlepšovat.": [
"Found a bug or missing a feature? Write it in the <a href=\"https://github.com/Munfajra/MongeCAD-releases/issues\">Issues on GitHub</a> or send me an email: <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a> - every report helps improve the program.",
"Narazili ste na chybu alebo vám chýba nejaká funkcia? Napíšte to do <a href=\"https://github.com/Munfajra/MongeCAD-releases/issues\">Issues na GitHube</a> alebo mne na e-mail: <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a> - každé hlásenie pomáha program zlepšovať."
],
"<svg></svg>Přispějte na kafe": [
"<svg></svg>Buy me a coffee",
"<svg></svg>Prispejte na kávu"
],
"Líbí se vám MongeCAD a&nbsp;chcete podpořit další vývoj? Naskenujte QR platbu libovolnou částkou — díky!": [
"Do you like MongeCAD and&nbsp;want to support further development? Scan the QR payment with any amount — thank you!",
"Páči sa vám MongeCAD a&nbsp;chcete podporiť ďalší vývoj? Naskenujte QR platbu ľubovoľnou sumou — ďakujem!"
],
"MongeCAD Web — rýsujte rovnou v&nbsp;prohlížeči": [
"MongeCAD Web — draw right in&nbsp;your browser",
"MongeCAD Web — rysujte priamo v&nbsp;prehliadači"
],
"Mongeovo promítání a&nbsp;rýsování v&nbsp;rovině běží přímo v&nbsp;prohlížeči — v&nbsp;plném rozsahu, včetně těles, rotačních a&nbsp;přímkových ploch, průniků, výplní i&nbsp;3D náhledu. Nic nemusíte instalovat.": [
"Monge projection and&nbsp;drawing in&nbsp;the plane run right in&nbsp;your browser — in&nbsp;full, including solids, surfaces of revolution and&nbsp;ruled surfaces, intersections, fills and&nbsp;the 3D preview. Nothing to install.",
"Mongeovo premietanie a&nbsp;rysovanie v&nbsp;rovine beží priamo v&nbsp;prehliadači — v&nbsp;plnom rozsahu, vrátane telies, rotačných a&nbsp;priamkových plôch, prienikov, výplní aj&nbsp;3D náhľadu. Nič nemusíte inštalovať."
],
"Prostředí i&nbsp;ovládání jsou shodné s&nbsp;desktopovou verzí. Výkresy ve&nbsp;formátu <code>.monge</code> jsou kompatibilní oběma směry, takže je můžete později otevřít také v&nbsp;desktopové verzi aplikace.": [
"The environment and&nbsp;controls are the same as in&nbsp;the desktop version. Drawings in&nbsp;the <code>.monge</code> format are compatible in both directions, so you can later open them in&nbsp;the desktop version of the application as well.",
"Prostredie aj&nbsp;ovládanie sú zhodné s&nbsp;desktopovou verziou. Výkresy vo&nbsp;formáte <code>.monge</code> sú kompatibilné oboma smermi, takže ich môžete neskôr otvoriť aj v&nbsp;desktopovej verzii aplikácie."
],
"<a class=\"btn-primary\" href=\"aplikace-spustit.html\">Spustit MongeCAD Web</a>": [
"<a class=\"btn-primary\" href=\"aplikace-spustit.html\">Launch MongeCAD Web</a>",
"<a class=\"btn-primary\" href=\"aplikace-spustit.html\">Spustiť MongeCAD Web</a>"
],
"Průniky objektů a&nbsp;výplně těles": [
"Intersections of objects and&nbsp;fills of solids",
"Prieniky objektov a&nbsp;výplne telies"
],
"Otevření i&nbsp;uložení formátu <code>.monge</code>": [
"Opening and&nbsp;saving the <code>.monge</code> format",
"Otvorenie aj&nbsp;uloženie formátu <code>.monge</code>"
],
"3D náhled scény (pouze ve společném okně)": [
"3D preview of the scene (in the shared window only)",
"3D náhľad scény (iba v spoločnom okne)"
],
"Export výkresu do&nbsp;PNG nebo JPG": [
"Export of the drawing to&nbsp;PNG or JPG",
"Export výkresu do&nbsp;PNG alebo JPG"
],
"Bez axonometrie": [
"No axonometry",
"Bez axonometrie"
],
"Bez kótovaného promítání": [
"No dimensioned projection",
"Bez kótovaného premietania"
],
"Bez PDF exportu a&nbsp;tisku": [
"No PDF export or&nbsp;printing",
"Bez PDF exportu a&nbsp;tlače"
],
"Spouštím MongeCAD Web": [
"Launching MongeCAD Web",
"Spúšťam MongeCAD Web"
],
"Načítám aplikaci…": [
"Loading the application…",
"Načítavam aplikáciu…"
],
"Changelog — MongeCAD": [
"Changelog — MongeCAD",
"Changelog — MongeCAD"
],
"Přehled novinek, oprav a&nbsp;drobných úprav v&nbsp;jednotlivých verzích MongeCADu. Kliknutím na verzi zobrazíte podrobnosti.": [
"Overview of new features, fixes and&nbsp;minor changes in&nbsp;individual versions of MongeCAD. Click a version to show the details.",
"Prehľad noviniek, opráv a&nbsp;drobných úprav v&nbsp;jednotlivých verziách MongeCADu. Kliknutím na verziu zobrazíte podrobnosti."
],
"<span class=\"release-version\"> <strong>Verze 1.3.0</strong> <time datetime=\"2026-07-30\"> - 30. července 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.3.0</strong> <time datetime=\"2026-07-30\"> - 30 July 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.3.0</strong> <time datetime=\"2026-07-30\"> - 30. júla 2026</time> </span>"
],
"Vestavěné 3D okno": [
"Built-in 3D window",
"Vstavané 3D okno"
],
"OpenGL 3D okno se nyní ve výchozím nastavení otevírá uvnitř hlavního okna aplikace.": [
"The OpenGL 3D window now opens inside the main application window by default.",
"OpenGL 3D okno sa teraz v predvolenom nastavení otvára vo vnútri hlavného okna aplikácie."
],
"Při trhání obrazu, nesprávném vykreslení nebo jiných artefaktech lze vestavěné okno vypnout v nastavení a používat původní externí okno.": [
"If you see tearing, incorrect rendering or other artefacts, the built-in window can be turned off in the settings and the original external window used instead.",
"Pri trhaní obrazu, nesprávnom vykresľovaní alebo iných artefaktoch možno vstavané okno vypnúť v nastaveniach a používať pôvodné externé okno."
],
"Objekty ve 3D výkresu nyní reagují na tmavý a světlý režim, aby zůstaly správně viditelné.": [
"Objects in the 3D drawing now respond to dark and light mode so that they stay clearly visible.",
"Objekty v 3D výkrese teraz reagujú na tmavý a svetlý režim, aby zostali správne viditeľné."
],
"Vedle voleb pohledů přibylo tlačítko Reset, které vrátí kameru náhledu do výchozí polohy.": [
"Next to the view options there is a new Reset button that returns the preview camera to its default position.",
"Vedľa volieb pohľadov pribudlo tlačidlo Reset, ktoré vráti kameru náhľadu do predvolenej polohy."
],
"Přibyla verze aplikace s Mongeovým promítáním a rýsováním v rovině, kterou lze spustit přímo v prohlížeči.": [
"A version of the application with Monge projection and drawing in the plane was added that runs right in the browser.",
"Pribudla verzia aplikácie s Mongeovým premietaním a rysovaním v rovine, ktorú možno spustiť priamo v prehliadači."
],
"Soubory z webové a desktopové aplikace jsou vzájemně kompatibilní.": [
"Files from the web and the desktop application are mutually compatible.",
"Súbory z webovej a desktopovej aplikácie sú navzájom kompatibilné."
],
"3D náhled je vykreslován pomocí WebGL.": [
"The 3D preview is rendered with WebGL.",
"3D náhľad sa vykresľuje pomocou WebGL."
],
"Hlášení chyb": [
"Error reporting",
"Hlásenie chýb"
],
"Po zachycené chybě se zobrazí dialog s celým textem hlášení a možností odeslat jej autorovi.": [
"After a captured error, a dialog shows the full text of the report with an option to send it to the author.",
"Po zachytenej chybe sa zobrazí dialóg s celým textom hlásenia a možnosťou odoslať ho autorovi."
],
"Odeslání je dobrovolné; bez výslovného souhlasu hlášení neopustí počítač a nikdy neobsahuje obsah výkresu.": [
"Sending is voluntary; without explicit consent the report never leaves the computer and it never contains the content of the drawing.",
"Odoslanie je dobrovoľné; bez výslovného súhlasu hlásenie neopustí počítač a nikdy neobsahuje obsah výkresu."
],
"K hlášení lze připojit popis situace a kontakt pro doplňující dotaz.": [
"A description of the situation and a contact for follow-up questions can be attached to the report.",
"K hláseniu možno pripojiť popis situácie a kontakt pre doplňujúcu otázku."
],
"S aplikací se nyní dodává úplný přehled komponent třetích stran (<code>THIRD-PARTY-NOTICES.md</code>) a znění jejich licencí.": [
"The application now ships with a complete overview of third-party components (<code>THIRD-PARTY-NOTICES.md</code>) and the texts of their licences.",
"S aplikáciou sa teraz dodáva úplný prehľad komponentov tretích strán (<code>THIRD-PARTY-NOTICES.md</code>) a znenie ich licencií."
],
"Licenční ujednání upřesňuje bezplatné použití i šíření, komponenty třetích stran a kontrolu aktualizací.": [
"The licence agreement clarifies free use and distribution, third-party components and update checks.",
"Licenčná zmluva spresňuje bezplatné použitie aj šírenie, komponenty tretích strán a kontrolu aktualizácií."
],
"Jádro": [
"Core",
"Jadro"
],
"Aplikace byla povýšena na Kotlin 2.2.21 a Compose 1.9.3.": [
"The application was upgraded to Kotlin 2.2.21 and Compose 1.9.3.",
"Aplikácia bola povýšená na Kotlin 2.2.21 a Compose 1.9.3."
],
"<span class=\"release-version\"> <strong>Verze 1.2.0</strong> <time datetime=\"2026-07-24\"> - 24. července 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.2.0</strong> <time datetime=\"2026-07-24\"> - 24 July 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.2.0</strong> <time datetime=\"2026-07-24\"> - 24. júla 2026</time> </span>"
],
"Novinky": [
"New features",
"Novinky"
],
"Přidáno menu pro tisk výkresu": [
"Added a menu for printing the drawing",
"Pridané menu na tlač výkresu"
],
"Pro spuštění menu použijte zkratku <kbd>Ctrl</kbd>+<kbd>P</kbd> nebo je vyberte z hlavního panelu programu.": [
"Open the menu with the <kbd>Ctrl</kbd>+<kbd>P</kbd> shortcut or select it from the main panel of the program.",
"Na otvorenie menu použite skratku <kbd>Ctrl</kbd>+<kbd>P</kbd> alebo ho vyberte z hlavného panela programu."
],
"Dialog přebírá momentální nastavení velikosti papíru.": [
"The dialog takes over the current paper size setting.",
"Dialóg preberá aktuálne nastavenie veľkosti papiera."
],
"Přidána funkce PŘÍMKOVÉ PLOCHY": [
"Added the RULED SURFACES feature",
"Pridaná funkcia PRIAMKOVÉ PLOCHY"
],
"Pro vytvoření zvolte tři řídicí prostorové křivky.": [
"To create one, choose three directing spatial curves.",
"Na vytvorenie zvoľte tri riadiace priestorové krivky."
],
"Řídicí křivky mohou být přímky, kuželosečky, obecné křivky nebo rovina (jako nevlastní přímka) pro vytvoření konoidu.": [
"The directing curves can be lines, conics, general curves or a plane (as a line at infinity) to create a conoid.",
"Riadiace krivky môžu byť priamky, kužeľosečky, všeobecné krivky alebo rovina (ako nevlastná priamka) na vytvorenie konoidu."
],
"Zvlášť je podporován i kulový konoid (přímka, kulová plocha, rovina).": [
"The spherical conoid (line, sphere, plane) is supported separately as well.",
"Osobitne je podporovaný aj guľový konoid (priamka, guľová plocha, rovina)."
],
"Podporované typy přímkových ploch": [
"Supported types of ruled surfaces",
"Podporované typy priamkových plôch"
],
"Kuželosečkové válcové plochy.": [
"Conic cylindrical surfaces.",
"Kužeľosečkové valcové plochy."
],
"Kuželosečkové konoidy (kruhový, eliptický, parabolický, hyperbolický).": [
"Conic conoids (circular, elliptic, parabolic, hyperbolic).",
"Kužeľosečkové konoidy (kruhový, eliptický, parabolický, hyperbolický)."
],
"Zborcený hyperboloid.": [
"Hyperboloid of one sheet.",
"Zborený hyperboloid."
],
"Hyperbolický paraboloid (sedlo).": [
"Hyperbolic paraboloid (saddle).",
"Hyperbolický paraboloid (sedlo)."
],
"Šroubový konoid.": [
"Helicoidal conoid.",
"Skrutkový konoid."
],
"Speciální typy jako plocha Štramberské trúby, Whitneyho deštník, Plückerův a Küpperův konoid nebo Montpellierský oblouk.": [
"Special types such as the Štramberk trumpet surface, the Whitney umbrella, the Plücker and Küpper conoids or the Montpellier arch.",
"Špeciálne typy ako plocha Štramberskej trúby, Whitneyho dáždnik, Plückerov a Küpperov konoid alebo Montpellierský oblúk."
],
"Ostatní konoidy stupně vyššího než 3 je možné vytvořit pomocí obecné křivky.": [
"Other conoids of degree higher than 3 can be created using a general curve.",
"Ostatné konoidy stupňa vyššieho než 3 možno vytvoriť pomocou všeobecnej krivky."
],
"Kulový konoid daný přímkou, řídicí rovinou nebo průmětnou a kulovou plochou.": [
"Spherical conoid given by a line, a directing plane or projection plane, and a sphere.",
"Guľový konoid daný priamkou, riadiacou rovinou alebo priemetňou a guľovou plochou."
],
"Všechny přímkové plochy podporují nástroj PRŮNIK OBJEKTŮ.": [
"All ruled surfaces support the INTERSECTION OF OBJECTS tool.",
"Všetky priamkové plochy podporujú nástroj PRIENIK OBJEKTOV."
],
"Opravy": [
"Fixes",
"Opravy"
],
"Pomocné přímky v režimu monge už řeší průsečíky i s objekty v druhé průmětně.": [
"Helper lines in Monge mode now also find intersections with objects in the other projection plane.",
"Pomocné priamky v režime monge už riešia priesečníky aj s objektmi v druhej priemetni."
],
"Kolmá válcová plocha: klik na elipsu v nárysu už neumístí horní podstavu týmž klikem; výběr a umístění jsou opět dva kroky.": [
"Perpendicular cylindrical surface: clicking the ellipse in the elevation no longer places the top base with the same click; selecting and placing are two steps again.",
"Kolmá valcová plocha: klik na elipsu v náryse už neumiestni hornú podstavu tým istým klikom; výber a umiestnenie sú opäť dva kroky."
],
"Opravena výplň válcových ploch s degenerovaným průmětem podstavy, kde chyběl roh výplně.": [
"Fixed the fill of cylindrical surfaces with a degenerate projection of the base, where a corner of the fill was missing.",
"Opravená výplň valcových plôch s degenerovaným priemetom podstavy, kde chýbal roh výplne."
],
"Opraveny prohozené poloosy u osově zarovnaných řídicích elips, které způsobovaly špatný tvar horní podstavy válce a obrysů kužele či válce.": [
"Fixed swapped semi-axes of axis-aligned directing ellipses, which caused a wrong shape of the cylinder's top base and of the outlines of cones and cylinders.",
"Opravené prehodené poloosi pri osovo zarovnaných riadiacich elipsách, ktoré spôsobovali zlý tvar hornej podstavy valca a obrysov kužeľa či valca."
],
"Skrytí os v axo režimu nyní skryje také axo trojúhelník.": [
"Hiding the axes in axo mode now also hides the axonometric triangle.",
"Skrytie osí v axo režime teraz skryje aj axonometrický trojuholník."
],
"Při konstrukci stop rovin, kružnic a elips se nyní kurzor přichytává k horizontálním a vertikálním směrům, je-li pravý kurzor dostatečně blízko.": [
"When constructing traces of planes, circles and ellipses, the cursor now snaps to horizontal and vertical directions when the real cursor is close enough.",
"Pri konštrukcii stôp rovín, kružníc a elíps sa teraz kurzor prichytáva k horizontálnym a vertikálnym smerom, ak je skutočný kurzor dostatočne blízko."
],
"V axo režimu se nyní kurzor při konstrukcích přichytává na rovnoběžky s osami v dané průmětně.": [
"In axo mode the cursor now snaps to lines parallel to the axes in the given projection plane during constructions.",
"V axo režime sa teraz kurzor pri konštrukciách prichytáva na rovnobežky s osami v danej priemetni."
],
"Doplnění přímek přes bokorysnou projekci už v povolených případech nevrací chybovou hlášku.": [
"Completing lines via the side view no longer returns an error message in the allowed cases.",
"Doplnenie priamok cez bokorysnú projekciu už v povolených prípadoch nevracia chybové hlásenie."
],
"Tlačítko pro doplnění průmětů už reaguje okamžitě.": [
"The button for completing projections now reacts immediately.",
"Tlačidlo na doplnenie priemetov už reaguje okamžite."
],
"Soubory <code>.monge</code> mají po instalaci v Linuxu ikonu MongeCAD.": [
"<code>.monge</code> files have the MongeCAD icon after installation on Linux.",
"Súbory <code>.monge</code> majú po inštalácii v Linuxe ikonu MongeCAD."
],
"Výběr objektů je plynulejší napříč všemi režimy.": [
"Selecting objects is smoother across all modes.",
"Výber objektov je plynulejší naprieč všetkými režimami."
],
"V rýsování v rovině se nyní správně detekují mnohoúhelníky.": [
"Polygons are now detected correctly in drawing in the plane.",
"V rysovaní v rovine sa teraz správne detegujú mnohouholníky."
],
"Opravena funkčnost klávesových zkratek po přejmenování objektu v postranním menu.": [
"Fixed keyboard shortcuts after renaming an object in the side menu.",
"Opravená funkčnosť klávesových skratiek po premenovaní objektu v bočnom menu."
],
"Nákresna": [
"Drawing plane",
"Nákresňa"
],
"Přidány vrcholy axonometrického trojúhelníku. Jsou zobrazeny jako needitovatelné body X, Y, Z.": [
"Added the vertices of the axonometric triangle. They are shown as non-editable points X, Y, Z.",
"Pridané vrcholy axonometrického trojuholníka. Zobrazujú sa ako needitovateľné body X, Y, Z."
],
"3D okno": [
"3D window",
"3D okno"
],
"OpenGL čárkované části jsou tenčí a mají hustší vzor se stálou délkou při zoomování kamery.": [
"OpenGL dashed parts are thinner and have a denser pattern with a constant length while zooming the camera.",
"OpenGL čiarkované časti sú tenšie a majú hustejší vzor so stálou dĺžkou pri zoomovaní kamery."
],
"Vypsané objekty v pravém postranním seznamu nyní jdou rozkliknout, obsahují-li více částí.": [
"Objects listed in the right side list can now be expanded if they consist of several parts.",
"Vypísané objekty v pravom bočnom zozname teraz možno rozkliknúť, ak obsahujú viac častí."
],
"Editace objektů má nyní přehlednější menu, které je vizuálně sjednoceno napříč všemi objekty.": [
"Editing objects now has a clearer menu that is visually unified across all objects.",
"Úprava objektov má teraz prehľadnejšie menu, ktoré je vizuálne zjednotené naprieč všetkými objektmi."
],
"Horní panel je nyní přehlednější.": [
"The top panel is now clearer.",
"Horný panel je teraz prehľadnejší."
],
"<span class=\"release-version\"> <strong>Verze 1.1.1</strong> <time datetime=\"2026-07-11\"> - 11. července 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.1.1</strong> <time datetime=\"2026-07-11\"> - 11 July 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.1.1</strong> <time datetime=\"2026-07-11\"> - 11. júla 2026</time> </span>"
],
"Opraveno vykreslování křivek v OpenGL s jinými objekty ve scéně.": [
"Fixed rendering of curves in OpenGL together with other objects in the scene.",
"Opravené vykresľovanie kriviek v OpenGL s inými objektmi v scéne."
],
"Opravena chyba, kdy příležitostně doplnění druhého průmětu vzalo špatný vzor.": [
"Fixed a bug where completing the second projection occasionally took the wrong template.",
"Opravená chyba, keď príležitostne doplnenie druhého priemetu vzalo zlý vzor."
],
"Opravena ikona u <code>.monge</code> souborů na linuxu.": [
"Fixed the icon of <code>.monge</code> files on Linux.",
"Opravená ikona pri súboroch <code>.monge</code> v Linuxe."
],
"Opraveno otevírání většího počtu souborů naráz.": [
"Fixed opening multiple files at once.",
"Opravené otváranie väčšieho počtu súborov naraz."
],
"<span class=\"release-version\"> <strong>Verze 1.1.0</strong> <time datetime=\"2026-07-8\"> - 8. července 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.1.0</strong> <time datetime=\"2026-07-8\"> - 8 July 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.1.0</strong> <time datetime=\"2026-07-8\"> - 8. júla 2026</time> </span>"
],
"Přidán nový nástroj ŠROUBOVICE.": [
"Added a new HELIX tool.",
"Pridaný nový nástroj SKRUTKOVICA."
],
"Přidán changelog.": [
"Added a changelog.",
"Pridaný changelog."
],
"Doplnění průmětu objektů přemapováno na mezerník.": [
"Completing the projection of objects is now mapped to the space bar.",
"Doplnenie priemetu objektov premapované na medzerník."
],
"Kótu bodu lze změnit nebo přidat v editačním menu.": [
"The height (dimension) of a point can be changed or added in the edit menu.",
"Kótu bodu možno zmeniť alebo pridať v editačnom menu."
],
"Upravena logika fillu průniku rotačních ploch.": [
"Adjusted the fill logic for intersections of surfaces of revolution.",
"Upravená logika výplne prieniku rotačných plôch."
],
"Opraveno přejmenování objektů při vypnutém pojmenování.": [
"Fixed renaming objects when naming is turned off.",
"Opravené premenovanie objektov pri vypnutom pomenovaní."
],
"Opraven a sjednocen postup zadávání a pojmenování jednoduchých objektů (přímky, stopy, body).": [
"Fixed and unified the procedure for entering and naming simple objects (lines, traces, points).",
"Opravený a zjednotený postup zadávania a pomenovania jednoduchých objektov (priamky, stopy, body)."
],
"Opravena funkčnost klávesových zkratek.": [
"Fixed keyboard shortcuts.",
"Opravená funkčnosť klávesových skratiek."
],
"Označení objektů pro dané konstrukce nyní akceptuje označení z listu objektů.": [
"Selecting objects for a construction now accepts selection from the object list.",
"Označenie objektov pre dané konštrukcie teraz akceptuje označenie zo zoznamu objektov."
],
"Opraveno zobrazování některých ikon na Windows.": [
"Fixed the display of some icons on Windows.",
"Opravené zobrazovanie niektorých ikon vo Windows."
],
"Vrcholy mnohostěnů a mnohoúhelníků se vypisují v listu objektů jako podmnožina objektu.": [
"Vertices of polyhedra and polygons are listed in the object list as a subset of the object.",
"Vrcholy mnohostenov a mnohouholníkov sa vypisujú v zozname objektov ako podmnožina objektu."
],
"Linux instalace si již také přivlastní <code>.monge</code> jako spustitelný soubor.": [
"The Linux installation now also registers <code>.monge</code> as an executable file.",
"Linuxová inštalácia si už tiež priradí <code>.monge</code> ako spustiteľný súbor."
],
"Drobné úpravy": [
"Minor changes",
"Drobné úpravy"
],
"Drobné úpravy uživatelského rozhraní.": [
"Minor user interface changes.",
"Drobné úpravy používateľského rozhrania."
],
"Přemapování několika klávesových zkratek.": [
"Remapped several keyboard shortcuts.",
"Premapovanie niekoľkých klávesových skratiek."
],
"Opraven popisek verze v hlavním menu.": [
"Fixed the version label in the main menu.",
"Opravený popisok verzie v hlavnom menu."
],
"Licence — MongeCAD": [
"Licence — MongeCAD",
"Licencia — MongeCAD"
],
"MongeCAD je <strong>bezplatný software</strong>. Můžete ho zdarma používat i dále šířit — pro osobní potřebu, ve škole i při výuce. Tato stránka shrnuje podmínky použití a uvádí licence knihoven, písem a ikon, na kterých MongeCAD stojí.": [
"MongeCAD is <strong>free software</strong>. You may use it free of charge and pass it on — for personal use, at school and in teaching. This page summarises the terms of use and lists the licences of the libraries, fonts and icons MongeCAD is built on.",
"MongeCAD je <strong>bezplatný softvér</strong>. Môžete ho zadarmo používať aj ďalej šíriť — pre osobnú potrebu, v škole aj pri výučbe. Táto stránka zhŕňa podmienky použitia a uvádza licencie knižníc, písiem a ikon, na ktorých MongeCAD stojí."
],
"Co smíte": [
"What you may do",
"Čo smiete"
],
"Používat zdarma": [
"Use it for free",
"Používať zadarmo"
],
"Osobně, ve škole, při výuce i doučování. Bez registrace, bez časového omezení, bez poplatků.": [
"Personally, at school, in teaching and tutoring. No registration, no time limit, no fees.",
"Osobne, v škole, pri výučbe aj doučovaní. Bez registrácie, bez časového obmedzenia, bez poplatkov."
],
"Dále šířit": [
"Pass it on",
"Ďalej šíriť"
],
"Instalátor smíte kopírovat a předávat dál — v nezměněné podobě, včetně licenčních souborů.": [
"You may copy and pass on the installer — unchanged, including the licence files.",
"Inštalátor smiete kopírovať a odovzdávať ďalej — v nezmenenej podobe, vrátane licenčných súborov."
],
"Nakládat s výkresy": [
"Use your drawings",
"Nakladať s výkresmi"
],
"Vše, co v MongeCADu vytvoříte, je vaše. Výkresy i exporty můžete volně používat a sdílet.": [
"Everything you create in MongeCAD is yours. You can freely use and share drawings and exports.",
"Všetko, čo v MongeCADe vytvoríte, je vaše. Výkresy aj exporty môžete voľne používať a zdieľať."
],
"Co nesmíte": [
"What you may not do",
"Čo nesmiete"
],
"Prodávat aplikaci": [
"Sell the application",
"Predávať aplikáciu"
],
"MongeCAD nesmí být prodáván jako samostatný produkt ani vydáván za dílo někoho jiného.": [
"MongeCAD must not be sold as a standalone product or passed off as someone else's work.",
"MongeCAD nesmie byť predávaný ako samostatný produkt ani vydávaný za dielo niekoho iného."
],
"Upravovat a vydávat znovu": [
"Modify and republish it",
"Upravovať a vydávať znova"
],
"Bez souhlasu autora nelze aplikaci upravovat ani šířit upravené verze. Netýká se komponent třetích stran, které mají vlastní licence, ani práv daných zákonem.": [
"Without the author's consent, the application must not be modified and modified versions must not be distributed. This does not apply to third-party components, which have their own licences, nor to rights granted by law.",
"Bez súhlasu autora nemožno aplikáciu upravovať ani šíriť upravené verzie. Netýka sa to komponentov tretích strán, ktoré majú vlastné licencie, ani práv daných zákonom."
],
"Úplné znění licenčního ujednání": [
"Full text of the licence agreement",
"Úplné znenie licenčnej zmluvy"
],
"Závazné znění je v souboru <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/LICENSE\" target=\"_blank\" rel=\"noopener\">LICENSE</a> a je také součástí každé instalace. Níže je jeho shrnutí po bodech.": [
"The binding text is in the <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/LICENSE\" target=\"_blank\" rel=\"noopener\">LICENSE</a> file and is also part of every installation. Below is a point-by-point summary.",
"Záväzné znenie je v súbore <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/LICENSE\" target=\"_blank\" rel=\"noopener\">LICENSE</a> a je tiež súčasťou každej inštalácie. Nižšie je jeho zhrnutie po bodoch."
],
"1. Bezplatné použití": [
"1. Free use",
"1. Bezplatné použitie"
],
"Program je poskytován zdarma pro osobní, školní, výukové i nekomerční účely.": [
"The Program is provided free of charge for personal, school, educational and non-commercial purposes.",
"Program sa poskytuje zadarmo na osobné, školské, výučbové aj nekomerčné účely."
],
"2. Bezplatné šíření": [
"2. Free distribution",
"2. Bezplatné šírenie"
],
"Program lze bezplatně kopírovat a předávat dál, pokud:": [
"The Program may be copied and passed on free of charge, provided that:",
"Program možno bezplatne kopírovať a odovzdávať ďalej, ak:"
],
"je šířen v nezměněné podobě včetně licenčních souborů,": [
"it is distributed unchanged, including the licence files,",
"je šírený v nezmenenej podobe vrátane licenčných súborov,"
],
"zůstane zachováno označení autora, název a informace o verzi,": [
"the author attribution, name and version information are preserved,",
"zostane zachované označenie autora, názov a informácie o verzii,"
],
"není vydáván za dílo jiné osoby,": [
"it is not passed off as another person's work,",
"nie je vydávaný za dielo inej osoby,"
],
"není prodáván jako samostatný produkt.": [
"it is not sold as a standalone product.",
"nie je predávaný ako samostatný produkt."
],
"3. Úpravy a zpětný překlad": [
"3. Modifications and reverse engineering",
"3. Úpravy a spätný preklad"
],
"Bez souhlasu autora nelze Program upravovat, dekompilovat ani z něj vytvářet odvozené verze. Toto omezení se nevztahuje na komponenty třetích stran (ty se řídí vlastními licencemi) ani na jednání dovolené zákonem — zejména na zpětný překlad kvůli interoperabilitě podle § 66 odst. 1 písm. e) autorského zákona.": [
"Without the author's consent, the Program must not be modified, decompiled or used to create derived versions. This restriction does not apply to third-party components (which are governed by their own licences) nor to acts permitted by law — in particular decompilation for interoperability under Section 66(1)(e) of the Czech Copyright Act.",
"Bez súhlasu autora nemožno Program upravovať, dekompilovať ani z neho vytvárať odvodené verzie. Toto obmedzenie sa nevzťahuje na komponenty tretích strán (tie sa riadia vlastnými licenciami) ani na konanie dovolené zákonom — najmä na spätný preklad kvôli interoperabilite podľa § 66 ods. 1 písm. e) českého autorského zákona."
],
"4. Autorská práva a název": [
"4. Copyright and name",
"4. Autorské práva a názov"
],
"Program je chráněn autorským právem. Název MongeCAD, logo a další identifikační prvky nesmí být použity způsobem vyvolávajícím dojem oficiální podpory nebo spolupráce, pokud neexistuje.": [
"The Program is protected by copyright. The MongeCAD name, logo and other identifying elements must not be used in a way that suggests official endorsement or cooperation where none exists.",
"Program je chránený autorským právom. Názov MongeCAD, logo a ďalšie identifikačné prvky nesmú byť použité spôsobom vyvolávajúcim dojem oficiálnej podpory alebo spolupráce, ak neexistuje."
],
"5. Komponenty třetích stran": [
"5. Third-party components",
"5. Komponenty tretích strán"
],
"Licence knihoven, písem a ikon uvedených níže mají v rozsahu, v jakém se na danou komponentu vztahují, přednost před tímto ujednáním.": [
"The licences of the libraries, fonts and icons listed below take precedence over this agreement to the extent they apply to the given component.",
"Licencie knižníc, písiem a ikon uvedených nižšie majú v rozsahu, v akom sa na daný komponent vzťahujú, prednosť pred touto zmluvou."
],
"6. Kontrola aktualizací": [
"6. Update checks",
"6. Kontrola aktualizácií"
],
"Desktopová aplikace po spuštění stahuje soubor <code>version.json</code> z tohoto webu, aby zjistila, zda existuje novější verze. Přenáší se přitom pouze IP adresa zařízení a označení verze; žádné údaje o uživateli ani obsah výkresů se neodesílají. Aplikace neobsahuje analytické ani telemetrické funkce a data ukládá výhradně na vaše zařízení.": [
"After start, the desktop application downloads the <code>version.json</code> file from this website to find out whether a newer version exists. Only the device's IP address and the version identifier are transmitted; no user data or drawing content is sent. The application contains no analytics or telemetry features and stores data exclusively on your device.",
"Desktopová aplikácia po spustení sťahuje súbor <code>version.json</code> z tohto webu, aby zistila, či existuje novšia verzia. Prenáša sa pritom iba IP adresa zariadenia a označenie verzie; žiadne údaje o používateľovi ani obsah výkresov sa neodosielajú. Aplikácia neobsahuje analytické ani telemetrické funkcie a dáta ukladá výhradne na vaše zariadenie."
],
"7.–8. Záruky a odpovědnost": [
"7.–8. Warranty and liability",
"7.–8. Záruky a zodpovednosť"
],
"Program je poskytován „tak, jak je“, bez záruky. Autor neodpovídá za škody vzniklé jeho používáním v rozsahu, který připouští zákon; odpovědnost za újmu způsobenou úmyslně nebo z hrubé nedbalosti tím není dotčena. Důležité výsledky si prosím vždy ověřte.": [
"The Program is provided “as is”, without warranty. To the extent permitted by law, the author is not liable for damage arising from its use; liability for harm caused intentionally or through gross negligence is not affected. Please always verify important results.",
"Program sa poskytuje „tak, ako je“, bez záruky. Autor nezodpovedá za škody vzniknuté jeho používaním v rozsahu, ktorý pripúšťa zákon; zodpovednosť za ujmu spôsobenú úmyselne alebo z hrubej nedbanlivosti tým nie je dotknutá. Dôležité výsledky si prosím vždy overte."
],
"Knihovny, písma a ikony": [
"Libraries, fonts and icons",
"Knižnice, písma a ikony"
],
"MongeCAD by nevznikl bez práce ostatních. Úplné přehledy komponent a znění jejich licencí: <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">desktopová verze</a>, <a href=\"https://github.com/Munfajra/mongecad-web/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">webová verze</a>.": [
"MongeCAD would not exist without the work of others. Complete overviews of the components and the texts of their licences: <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">desktop version</a>, <a href=\"https://github.com/Munfajra/mongecad-web/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">web version</a>.",
"MongeCAD by nevznikol bez práce ostatných. Úplné prehľady komponentov a znenie ich licencií: <a href=\"https://github.com/Munfajra/MongeCAD-releases/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">desktopová verzia</a>, <a href=\"https://github.com/Munfajra/mongecad-web/blob/main/THIRD-PARTY-NOTICES.md\" target=\"_blank\" rel=\"noopener\">webová verzia</a>."
],
"Vykreslování a rozhraní": [
"Rendering and interface",
"Vykresľovanie a rozhranie"
],
"(3D okno desktopové verze) — BSD 3-Clause": [
"(3D window of the desktop version) — BSD 3-Clause",
"(3D okno desktopovej verzie) — BSD 3-Clause"
],
"Výpočty, soubory a export": [
"Calculations, files and export",
"Výpočty, súbory a export"
],
"3D matematika — MIT": [
"3D mathematics — MIT",
"3D matematika — MIT"
],
"© Peter Abeles, práce s maticemi — Apache License 2.0": [
"© Peter Abeles, matrix operations — Apache License 2.0",
"© Peter Abeles, práca s maticami — Apache License 2.0"
],
"© Frank Asseg, vyhodnocování výrazů — Apache License 2.0": [
"© Frank Asseg, expression evaluation — Apache License 2.0",
"© Frank Asseg, vyhodnocovanie výrazov — Apache License 2.0"
],
"export do PDF — Apache License 2.0": [
"PDF export — Apache License 2.0",
"export do PDF — Apache License 2.0"
],
"Písma": [
"Fonts",
"Písma"
],
"Ikony": [
"Icons",
"Ikony"
],
"Běhové prostředí": [
"Runtime environment",
"Behové prostredie"
],
"GNU GPL v2 s výjimkou Classpath Exception. Zdrojový kód: <a href=\"https://github.com/adoptium/temurin21-binaries\" target=\"_blank\" rel=\"noopener\">adoptium/temurin21-binaries</a>. Licence jsou součástí instalace ve složce <code>lib/runtime/legal/</code>.": [
"GNU GPL v2 with the Classpath Exception. Source code: <a href=\"https://github.com/adoptium/temurin21-binaries\" target=\"_blank\" rel=\"noopener\">adoptium/temurin21-binaries</a>. The licences are included in the installation in the <code>lib/runtime/legal/</code> folder.",
"GNU GPL v2 s výnimkou Classpath Exception. Zdrojový kód: <a href=\"https://github.com/adoptium/temurin21-binaries\" target=\"_blank\" rel=\"noopener\">adoptium/temurin21-binaries</a>. Licencie sú súčasťou inštalácie v priečinku <code>lib/runtime/legal/</code>."
],
"Instalátory": [
"Installers",
"Inštalátory"
],
"© Jordan Russell, <a href=\"https://jrsoftware.org/isinfo.php\" target=\"_blank\" rel=\"noopener\">jrsoftware.org</a> — instalátor pro Windows": [
"© Jordan Russell, <a href=\"https://jrsoftware.org/isinfo.php\" target=\"_blank\" rel=\"noopener\">jrsoftware.org</a> — Windows installer",
"© Jordan Russell, <a href=\"https://jrsoftware.org/isinfo.php\" target=\"_blank\" rel=\"noopener\">jrsoftware.org</a> — inštalátor pre Windows"
],
"balíček MSI (přes jpackage) — MS-RL": [
"MSI package (via jpackage) — MS-RL",
"balíček MSI (cez jpackage) — MS-RL"
],
"Máte dotaz?": [
"Any questions?",
"Máte otázku?"
],
"Pokud si nejste jistí, zda vaše použití MongeCADu podmínky splňuje, nebo jste v přehledu licencí našli chybu, napište na <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a>.": [
"If you are not sure whether your use of MongeCAD meets the terms, or you have found a mistake in the licence overview, write to <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a>.",
"Ak si nie ste istí, či vaše použitie MongeCADu spĺňa podmienky, alebo ste v prehľade licencií našli chybu, napíšte na <a href=\"mailto:supportmongecad@gmail.com\">supportmongecad@gmail.com</a>."
],
"Podpořit — MongeCAD": [
"Support — MongeCAD",
"Podporiť — MongeCAD"
],
"Stránka se přesunula": [
"This page has moved",
"Stránka sa presunula"
],
"Obsah najdete v&nbsp;sekci <a href=\"o-programu.html#podporit\">O&nbsp;programu → Jak můžete pomoct</a>.": [
"You can find the content in&nbsp;the section <a href=\"o-programu.html#podporit\">About → How you can help</a>.",
"Obsah nájdete v&nbsp;sekcii <a href=\"o-programu.html#podporit\">O&nbsp;programe → Ako môžete pomôcť</a>."
],
"Návody a úlohy z deskriptivní geometrie — MongeCAD": [
"Descriptive geometry tutorials and tasks — MongeCAD",
"Návody a úlohy z deskriptívnej geometrie — MongeCAD"
],
"Návody a samostatné úlohy": [
"Tutorials and standalone tasks",
"Návody a samostatné úlohy"
],
"Od verze 1.4.0 se v&nbsp;MongeCADu dá nejen rýsovat, ale také učit. Interaktivní <strong>návody</strong> vás krok za krokem provedou ovládáním aplikace a&nbsp;základními konstrukcemi, <strong>samostatné úlohy</strong> pak prověří, jestli je zvládnete sami. Obojí najdete na úvodní obrazovce u&nbsp;každého režimu promítání.": [
"Since version 1.4.0, MongeCAD is not just for drawing but also for learning. Interactive <strong>tutorials</strong> guide you step by step through the controls of the application and&nbsp;the basic constructions, and <strong>standalone tasks</strong> then test whether you can do them on your own. You will find both on the start screen of&nbsp;every projection mode.",
"Od verzie 1.4.0 sa v&nbsp;MongeCADe dá nielen rysovať, ale aj učiť. Interaktívne <strong>návody</strong> vás krok za krokom prevedú ovládaním aplikácie a&nbsp;základnými konštrukciami, <strong>samostatné úlohy</strong> potom preveria, či ich zvládnete sami. Oboje nájdete na úvodnej obrazovke pri&nbsp;každom režime premietania."
],
"návodů": [
"tutorials",
"návodov"
],
"samostatných úloh": [
"standalone tasks",
"samostatných úloh"
],
"režimy promítání": [
"projection modes",
"režimy premietania"
],
"Návody": [
"Tutorials",
"Návody"
],
"Návod je řízená úloha přímo ve výkresu. Karta v&nbsp;rohu plátna říká, co udělat dál, zvýrazní tlačítko nebo pole, které je na řadě, a&nbsp;program sám pozná, kdy je krok splněný. Nástroje, které v&nbsp;daném kroku nepotřebujete, jsou dočasně zamčené, takže se v&nbsp;aplikaci nedá ztratit.": [
"A tutorial is a guided task right in the drawing. A card in&nbsp;the corner of the canvas tells you what to do next, highlights the button or field that comes next, and&nbsp;the program itself recognises when a step is done. Tools you do not need in&nbsp;the current step are temporarily locked, so you cannot get lost in&nbsp;the application.",
"Návod je riadená úloha priamo vo výkrese. Karta v&nbsp;rohu plátna hovorí, čo urobiť ďalej, zvýrazní tlačidlo alebo pole, ktoré je na rade, a&nbsp;program sám spozná, kedy je krok splnený. Nástroje, ktoré v&nbsp;danom kroku nepotrebujete, sú dočasne zamknuté, takže sa v&nbsp;aplikácii nedá stratiť."
],
"<svg></svg>Krok za krokem": [
"<svg></svg>Step by step",
"<svg></svg>Krok za krokom"
],
"Každá konstrukce je rozdělená na krátké kroky s&nbsp;vysvětlením, proč se dělá právě takhle — od zadání bodu souřadnicemi až po otočení roviny.": [
"Every construction is split into short steps with&nbsp;an explanation of why it is done exactly this way — from entering a point by coordinates to rotating a plane.",
"Každá konštrukcia je rozdelená na krátke kroky s&nbsp;vysvetlením, prečo sa robí práve takto — od zadania bodu súradnicami až po otočenie roviny."
],
"<svg></svg>Vlastní zadání": [
"<svg></svg>Your own assignment",
"<svg></svg>Vlastné zadanie"
],
"U většiny návodů si vyberete vygenerované zadání, nebo zadáte vlastní hodnoty — třeba příklad ze sešitu.": [
"For most tutorials you can choose a generated assignment or enter your own values — for example a problem from your notebook.",
"Pri väčšine návodov si vyberiete vygenerované zadanie, alebo zadáte vlastné hodnoty — napríklad príklad zo zošita."
],
"<svg></svg>Postupné odemykání": [
"<svg></svg>Gradual unlocking",
"<svg></svg>Postupné odomykanie"
],
"Přehled návodů": [
"Tutorials overview",
"Prehľad návodov"
],
"Mongeovo promítání": [
"Monge projection",
"Mongeovo premietanie"
],
"Doplnění přímky a&nbsp;bodu do roviny": [
"Placing a line and&nbsp;a point in a plane",
"Doplnenie priamky a&nbsp;bodu do roviny"
],
"Kótované promítání": [
"Dimensioned projection",
"Kótované premietanie"
],
"Bod s&nbsp;kótou a&nbsp;přímka okótovanými body": [
"A point with&nbsp;a height and&nbsp;a line through dimensioned points",
"Bod s&nbsp;kótou a&nbsp;priamka okótovanými bodmi"
],
"Stopník přímky sklápěním": [
"Trace point of a line by folding",
"Stopník priamky sklápaním"
],
"Průsečík přímky a&nbsp;roviny, průsečnice dvou rovin": [
"Intersection of a line and&nbsp;a plane, intersection line of two planes",
"Priesečník priamky a&nbsp;roviny, priesečnica dvoch rovín"
],
"Axonometrie": [
"Axonometry",
"Axonometria"
],
"Vynášení bodu konstrukcí i&nbsp;nástrojem": [
"Plotting a point by construction and&nbsp;with a tool",
"Vynášanie bodu konštrukciou aj&nbsp;nástrojom"
],
"Samostatné úlohy": [
"Standalone tasks",
"Samostatné úlohy"
],
"V&nbsp;úloze už vás nikdo nevede. Dostanete jen zadání a&nbsp;konstrukci provedete sami. Aby šlo opravdu o&nbsp;procvičení, máte k&nbsp;dispozici jen základní nástroje — ty, které by úlohu vyřešily za vás (například Průnik objektů u&nbsp;řezů těles), jsou zakázané.": [
"In&nbsp;a task nobody guides you any more. You only get the assignment and&nbsp;do the construction yourself. To make it real practice, only the basic tools are available — the ones that would solve the task for you (for example Intersection of objects for sections of solids) are disabled.",
"V&nbsp;úlohe vás už nikto nevedie. Dostanete len zadanie a&nbsp;konštrukciu urobíte sami. Aby išlo naozaj o&nbsp;precvičenie, máte k&nbsp;dispozícii len základné nástroje — tie, ktoré by úlohu vyriešili za vás (napríklad Prienik objektov pri&nbsp;rezoch telies), sú zakázané."
],
"<svg></svg>Pokaždé jiné zadání": [
"<svg></svg>A different assignment every time",
"<svg></svg>Zakaždým iné zadanie"
],
"Zadání se generuje náhodně v&nbsp;rámci předem daných pravidel, takže je každá polohová úloha jedinečná a&nbsp;můžete ji řešit opakovaně.": [
"Assignments are generated randomly within&nbsp;predefined rules, so every positional task is unique and&nbsp;you can solve it again and again.",
"Zadanie sa generuje náhodne v&nbsp;rámci vopred daných pravidiel, takže je každá polohová úloha jedinečná a&nbsp;môžete ju riešiť opakovane."
],
"<svg></svg>Automatická kontrola": [
"<svg></svg>Automatic checking",
"<svg></svg>Automatická kontrola"
],
"Program průběžně sleduje výkres a&nbsp;sám pozná, když se v&nbsp;něm objeví správné řešení. U&nbsp;úloh s&nbsp;více řešeními ukazuje, kolik jich už máte.": [
"The program keeps watching the drawing and&nbsp;recognises on its own when a correct solution appears in&nbsp;it. For&nbsp;tasks with&nbsp;several solutions it shows how many you already have.",
"Program priebežne sleduje výkres a&nbsp;sám spozná, keď sa v&nbsp;ňom objaví správne riešenie. Pri&nbsp;úlohách s&nbsp;viacerými riešeniami ukazuje, koľko ich už máte."
],
"<svg></svg>Vzorové řešení": [
"<svg></svg>Sample solution",
"<svg></svg>Vzorové riešenie"
],
"Když si nevíte rady, nechte si ukázat řešení. Úlohu pak ale v&nbsp;tomto pokusu už nelze označit jako vyřešenou.": [
"If you get stuck, you can have the solution shown. The task can then no longer be marked as solved in&nbsp;that attempt.",
"Keď si neviete rady, nechajte si ukázať riešenie. Úlohu potom ale v&nbsp;tomto pokuse už nemožno označiť ako vyriešenú."
],
"<svg></svg>Body a&nbsp;tituly": [
"<svg></svg>Points and&nbsp;titles",
"<svg></svg>Body a&nbsp;tituly"
],
"Obtížnost a&nbsp;body": [
"Difficulty and&nbsp;points",
"Obtiažnosť a&nbsp;body"
],
"Každá úloha má úroveň vyjádřenou barvou a&nbsp;pracnost od jednoho do pěti koleček. Body za úlohu jsou počet koleček plus bonus za úroveň.": [
"Every task has a level shown by its colour and&nbsp;a workload from one to five dots. The points for a task are the number of dots plus the level bonus.",
"Každá úloha má úroveň vyjadrenú farbou a&nbsp;prácnosť od jedného do piatich koliesok. Body za úlohu sú počet koliesok plus bonus za úroveň."
],
"Základní": [
"Basic",
"Základná"
],
"stačí trocha teorie": [
"a little theory is enough",
"stačí trocha teórie"
],
"Pokročilá": [
"Advanced",
"Pokročilá"
],
"vyšší znalost, spíš pracná než složitá": [
"more knowledge, laborious rather than difficult",
"vyššie znalosti, skôr prácna než zložitá"
],
"Náročná": [
"Demanding",
"Náročná"
],
"pracná a&nbsp;zároveň náročná na znalosti": [
"laborious and&nbsp;demanding on knowledge at the same time",
"prácna a&nbsp;zároveň náročná na znalosti"
],
"Přehled úloh": [
"Tasks overview",
"Prehľad úloh"
],
"Rýsování v&nbsp;rovině <span class=\"learn-count\">59</span>": [
"Drawing in&nbsp;the plane <span class=\"learn-count\">59</span>",
"Rysovanie v&nbsp;rovine <span class=\"learn-count\">59</span>"
],
"Základní konstrukce, mnohoúhelníky, Thaletova věta, souměrnosti, stejnolehlost, afinita, kolineace, elipsa, parabola, hyperbola a&nbsp;Apolloniovy úlohy.": [
"Basic constructions, polygons, Thales's theorem, symmetries, homothety, affinity, collineation, ellipse, parabola, hyperbola and&nbsp;Apollonius's problems.",
"Základné konštrukcie, mnohouholníky, Tálesova veta, súmernosti, rovnoľahlosť, afinita, kolineácia, elipsa, parabola, hyperbola a&nbsp;Apolloniove úlohy."
],
"Mongeovo promítání <span class=\"learn-count\">36</span>": [
"Monge projection <span class=\"learn-count\">36</span>",
"Mongeovo premietanie <span class=\"learn-count\">36</span>"
],
"Zadání objektů, rovnoběžnost a&nbsp;kolmost, průsečíky přímky s&nbsp;rovinou i&nbsp;tělesy, řezy hranolů, jehlanů, kuželů, válců a&nbsp;kulové plochy, konstrukce těles, sklápění a&nbsp;otáčení rovin.": [
"Entering objects, parallelism and&nbsp;perpendicularity, intersections of a line with&nbsp;a plane and&nbsp;with solids, sections of prisms, pyramids, cones, cylinders and&nbsp;a sphere, constructing solids, folding and&nbsp;rotating planes.",
"Zadanie objektov, rovnobežnosť a&nbsp;kolmosť, priesečníky priamky s&nbsp;rovinou aj&nbsp;telesami, rezy hranolov, ihlanov, kužeľov, valcov a&nbsp;guľovej plochy, konštrukcie telies, sklápanie a&nbsp;otáčanie rovín."
],
"Axonometrie <span class=\"learn-count\">27</span>": [
"Axonometry <span class=\"learn-count\">27</span>",
"Axonometria <span class=\"learn-count\">27</span>"
],
"Kótované promítání <span class=\"learn-count\">10</span>": [
"Dimensioned projection <span class=\"learn-count\">10</span>",
"Kótované premietanie <span class=\"learn-count\">10</span>"
],
"Sklopení přímky a&nbsp;skutečná délka úsečky, průsečík přímky a&nbsp;roviny, otočení roviny, tělesa s&nbsp;podstavou v&nbsp;obecné rovině.": [
"Folding a line and&nbsp;the true length of a segment, intersection of a line and&nbsp;a plane, rotating a plane, solids with&nbsp;a base in&nbsp;a general plane.",
"Sklopenie priamky a&nbsp;skutočná dĺžka úsečky, priesečník priamky a&nbsp;roviny, otočenie roviny, telesá s&nbsp;podstavou vo&nbsp;všeobecnej rovine."
],
"Příklady zadání": [
"Sample assignments",
"Príklady zadaní"
],
"Rýsování v&nbsp;rovině": [
"Drawing in&nbsp;the plane",
"Rysovanie v&nbsp;rovine"
],
"Střed úsečky": [
"Midpoint of a segment",
"Stred úsečky"
],
"Je dána úsečka AB. Sestrojte její střed M.": [
"A segment AB is given. Construct its midpoint M.",
"Je daná úsečka AB. Zostrojte jej stred M."
],
"1 bod": [
"1 point",
"1 bod"
],
"Rytzova konstrukce": [
"Rytz's construction",
"Rytzova konštrukcia"
],
"Jsou dány sdružené průměry KL a&nbsp;MN elipsy se středem S. Rytzovou konstrukcí sestrojte osový kříž elipsy – její vrcholy A, B, C, D.": [
"Conjugate diameters KL and&nbsp;MN of an ellipse with centre S are given. Using Rytz's construction, construct the axes of the ellipse – its vertices A, B, C, D.",
"Sú dané združené priemery KL a&nbsp;MN elipsy so stredom S. Rytzovou konštrukciou zostrojte osový kríž elipsy – jej vrcholy A, B, C, D."
],
"9 bodů": [
"9 points",
"9 bodov"
],
"Kružnice dotýkající se tří kružnic": [
"Circles tangent to three circles",
"Kružnice dotýkajúce sa troch kružníc"
],
"Jsou dány tři kružnice k, l a&nbsp;m. Sestrojte všechny kružnice, které se dotýkají všech tří zadaných kružnic.": [
"Three circles k, l and&nbsp;m are given. Construct all circles tangent to all three given circles.",
"Sú dané tri kružnice k, l a&nbsp;m. Zostrojte všetky kružnice, ktoré sa dotýkajú všetkých troch zadaných kružníc."
],
"17 bodů": [
"17 points",
"17 bodov"
],
"Průsečík přímky a&nbsp;roviny": [
"Intersection of a line and&nbsp;a plane",
"Priesečník priamky a&nbsp;roviny"
],
"Je dána rovina σ a&nbsp;přímka l, která ji protíná. Sestrojte průsečík přímky l s&nbsp;rovinou σ a&nbsp;pojmenujte jej R.": [
"A plane σ and&nbsp;a line l intersecting it are given. Construct the intersection of the line l with&nbsp;the plane σ and&nbsp;name it R.",
"Je daná rovina σ a&nbsp;priamka l, ktorá ju pretína. Zostrojte priesečník priamky l s&nbsp;rovinou σ a&nbsp;pomenujte ho R."
],
"4 body": [
"4 points",
"4 body"
],
"Eliptický řez kužele": [
"Elliptic section of a cone",
"Eliptický rez kužeľa"
],
"Je dán rotační kužel s&nbsp;podstavou v&nbsp;půdorysně a&nbsp;rovina ρ, která protíná všechny povrchové přímky kužele. Sestrojte eliptický řez jako kuželosečku v&nbsp;rovině ρ. Nástroj Průnik objektů je zakázaný.": [
"A cone of revolution with&nbsp;its base in&nbsp;the horizontal plane and&nbsp;a plane ρ cutting all generators of the cone are given. Construct the elliptic section as a conic in&nbsp;the plane ρ. The Intersection of objects tool is disabled.",
"Je daný rotačný kužeľ s&nbsp;podstavou v&nbsp;pôdorysni a&nbsp;rovina ρ, ktorá pretína všetky povrchové priamky kužeľa. Zostrojte eliptický rez ako kužeľosečku v&nbsp;rovine ρ. Nástroj Prienik objektov je zakázaný."
],
"8 bodů": [
"8 points",
"8 bodov"
],
"Krychle": [
"Cube",
"Kocka"
],
"Je dán střed S a&nbsp;vrchol A podstavy ABCD v&nbsp;půdorysně. Sestrojte krychli ABCDEFGH, která leží nad půdorysnou. Body vyneste konstrukcí, souřadnicové zadání je zakázané.": [
"The centre S and&nbsp;the vertex A of the base ABCD in&nbsp;the horizontal plane are given. Construct the cube ABCDEFGH lying above the horizontal plane. Plot the points by construction; entering coordinates is disabled.",
"Je daný stred S a&nbsp;vrchol A podstavy ABCD v&nbsp;pôdorysni. Zostrojte kocku ABCDEFGH, ktorá leží nad pôdorysňou. Body vyneste konštrukciou, súradnicové zadanie je zakázané."
],
"Parabolický řez kužele": [
"Parabolic section of a cone",
"Parabolický rez kužeľa"
],
"Je dán rotační kužel s&nbsp;podstavou v&nbsp;půdorysně a&nbsp;rovina ρ rovnoběžná s&nbsp;jednou povrchovou přímkou kužele. Sestrojte parabolický řez jako kuželosečku v&nbsp;rovině ρ.": [
"A cone of revolution with&nbsp;its base in&nbsp;the horizontal plane and&nbsp;a plane ρ parallel to&nbsp;one generator of the cone are given. Construct the parabolic section as a conic in&nbsp;the plane ρ.",
"Je daný rotačný kužeľ s&nbsp;podstavou v&nbsp;pôdorysni a&nbsp;rovina ρ rovnobežná s&nbsp;jednou povrchovou priamkou kužeľa. Zostrojte parabolický rez ako kužeľosečku v&nbsp;rovine ρ."
],
"14 bodů": [
"14 points",
"14 bodov"
],
"Určení délky úsečky": [
"True length of a segment",
"Určenie dĺžky úsečky"
],
"Je dána úsečka AB okótovanými body. Sklopením do průmětny určete její skutečnou délku: sestrojte sklopené body (A), (B) a&nbsp;pomocnou úsečku (A)(B) pojmenujte |AB|.": [
"A segment AB is given by dimensioned points. Find its true length by folding it into the projection plane: construct the folded points (A), (B) and&nbsp;name the helper segment (A)(B) |AB|.",
"Je daná úsečka AB okótovanými bodmi. Sklopením do priemetne určte jej skutočnú dĺžku: zostrojte sklopené body (A), (B) a&nbsp;pomocnú úsečku (A)(B) pomenujte |AB|."
],
"2 body": [
"2 points",
"2 body"
],
"Návody i&nbsp;samostatné úlohy jsou součástí desktopové verze MongeCAD od verze 1.4.0. MongeCAD Web je zatím neobsahuje. Počet návodů i&nbsp;úloh budeme dál rozšiřovat.": [
"Tutorials and&nbsp;standalone tasks are part of the desktop version of MongeCAD from version 1.4.0. MongeCAD Web does not include them yet. We will keep adding more tutorials and&nbsp;tasks.",
"Návody aj&nbsp;samostatné úlohy sú súčasťou desktopovej verzie MongeCAD od verzie 1.4.0. MongeCAD Web ich zatiaľ neobsahuje. Počet návodov aj&nbsp;úloh budeme ďalej rozširovať."
],
"Kompletní Mongeovo promítání a&nbsp;rýsování v&nbsp;rovině": [
"Complete Monge projection and&nbsp;drawing in&nbsp;the plane",
"Kompletné Mongeovo premietanie a&nbsp;rysovanie v&nbsp;rovine"
],
"Bez tutoriálů": [
"No tutorials",
"Bez návodov"
],
"Bez samostatných úloh": [
"No standalone tasks",
"Bez samostatných úloh"
],
"<svg></svg>Průběžná kontrola": [
"<svg></svg>Continuous checking",
"<svg></svg>Priebežná kontrola"
],
"V případě chybného kroku vás aplikace sama navede a vysvětlí, co spravit.": [
"If you make a wrong step, the application guides you back and explains what to fix.",
"Ak urobíte chybný krok, aplikácia vás sama navedie a vysvetlí, čo opraviť."
],
"Návody na sebe navazují a další se odemkne po dokončení předchozího. Hotové návody jsou v nabídce označené a můžete je kdykoliv zopakovat.": [
"The tutorials build on each other and the next one unlocks once you finish the previous one. Completed tutorials are marked in the menu and you can repeat them at any time.",
"Návody na seba nadväzujú a ďalší sa odomkne po dokončení predchádzajúceho. Hotové návody sú v ponuke označené a môžete ich kedykoľvek zopakovať."
],
"Zadání bodu, přímky a&nbsp;roviny ručně i&nbsp;nástrojem": [
"Entering a point, line and&nbsp;plane by hand and&nbsp;with a tool",
"Zadanie bodu, priamky a&nbsp;roviny ručne aj&nbsp;nástrojom"
],
"Základní polohové i metrické úlohy (hlavní přímky, otáčení a sklápění rovin, krycí přímka)": [
"Basic positional and metric problems (principal lines, rotating and folding planes, covering line)",
"Základné polohové aj metrické úlohy (hlavné priamky, otáčanie a sklápanie rovín, krycia priamka)"
],
"Otočení roviny do průmětny a&nbsp;obrazec v&nbsp;rovině": [
"Rotating a plane into the projection plane and&nbsp;a figure in&nbsp;a plane",
"Otočenie roviny do priemetne a&nbsp;obrazec v&nbsp;rovine"
],
"Zvlášť návody pro kosoúhlé a zvlášť pro kolmé promítání": [
"Separate tutorials for oblique and for orthogonal projection",
"Osobitné návody pre kosouhlé a osobitné pre kolmé premietanie"
],
"Zadávání přímek a rovin": [
"Entering lines and planes",
"Zadávanie priamok a rovín"
],
"Základní metrické a polohové úlohy": [
"Basic metric and positional problems",
"Základné metrické a polohové úlohy"
],
"Za každou poprvé vyřešenou úlohu získáte body a&nbsp;postupně si budujete titul — od Nováčka přes Konstruktéra po Geometra a ještě dál.": [
"Every task you solve for the first time earns you points and&nbsp;you gradually build up your title — from Novice through Constructor to Geometer and even further.",
"Za každú prvýkrát vyriešenú úlohu získate body a&nbsp;postupne si budujete titul — od Nováčika cez Konštruktéra po Geometra a ešte ďalej."
],
"Vynášení bodů a&nbsp;rovin, průsečíky, rovnoběžnost, řezy a konstrukce těles (hranoly, jehlany, kužele, válce).": [
"Plotting points and&nbsp;planes, intersections, parallelism, sections and constructions of solids (prisms, pyramids, cones, cylinders).",
"Vynášanie bodov a&nbsp;rovín, priesečníky, rovnobežnosť, rezy a konštrukcie telies (hranoly, ihlany, kužele, valce)."
],
"<span class=\"release-version\"> <strong>Verze 1.5.0</strong> <time datetime=\"2026-11-28\"> - 28. listopadu 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.5.0</strong> <time datetime=\"2026-11-28\"> - 28 November 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.5.0</strong> <time datetime=\"2026-11-28\"> - 28. novembra 2026</time> </span>"
],
"Řezy těles (stereometrie)": [
"Sections of solids (stereometry)",
"Rezy telies (stereometria)"
],
"Přibyl nový režim Řezy těles určený pro stereometrii na střední škole. Rýsuje se ve volném rovnoběžném promítání bez průměten a os, přímo na tělese.": [
"A new mode, Sections of solids, designed for secondary-school stereometry. You draw in free parallel projection without projection planes and axes, directly on the solid.",
"Pribudol nový režim Rezy telies určený pre stereometriu na strednej škole. Rysuje sa vo voľnom rovnobežnom premietaní bez priemetní a osí, priamo na telese."
],
"Na úvodní kartě zvolíte pohled (pravý či levý nadhled nebo podhled), úhel hloubkové osy a zkrácení a také těleso: krychli, pravidelný hranol nebo jehlan s libovolným počtem stran podstavy a vlastními rozměry.": [
"On the start card you choose the view (right or left view from above or below), the angle and shortening of the depth axis, and the solid: a cube, a regular prism or a pyramid with any number of base sides and custom dimensions.",
"Na úvodnej karte zvolíte pohľad (pravý či ľavý nadhľad alebo podhľad), uhol hĺbkovej osi a skrátenie a tiež teleso: kocku, pravidelný hranol alebo ihlan s ľubovoľným počtom strán podstavy a vlastnými rozmermi."
],
"Body, přímky a úsečky se zadávají přímo do stěn tělesa – stačí kliknout do stěny. Překrývá-li se viditelná stěna se zakrytou, přepnete mezi nimi klávesou Tab nebo pravým tlačítkem.": [
"Points, lines and segments are entered directly into the faces of the solid – just click into a face. If a visible face overlaps a hidden one, switch between them with the Tab key or the right mouse button.",
"Body, priamky a úsečky sa zadávajú priamo do stien telesa – stačí kliknúť do steny. Ak sa viditeľná stena prekrýva so zakrytou, prepnete medzi nimi klávesom Tab alebo pravým tlačidlom."
],
"Rovinu řezu zadáte třemi body nebo přímkou a bodem. Zobrazí se jako poloprůhledný rovnoběžník a lze do ní zadávat další objekty stejně jako do stěn.": [
"A section plane is entered by three points or by a line and a point. It is displayed as a semi-transparent parallelogram, and further objects can be entered into it just like into the faces.",
"Rovinu rezu zadáte tromi bodmi alebo priamkou a bodom. Zobrazí sa ako polopriehľadný rovnobežník a dajú sa do nej zadávať ďalšie objekty rovnako ako do stien."
],
"K dispozici je průnik přímek, rovnoběžky a kolmice ve stěně či rovině, úsečka na přímce a styl Pomocná pro pomocné konstrukce.": [
"Available tools include the intersection of lines, parallels and perpendiculars in a face or plane, a segment on a line and the Auxiliary style for auxiliary constructions.",
"K dispozícii je priesečník priamok, rovnobežky a kolmice v stene či rovine, úsečka na priamke a štýl Pomocná pre pomocné konštrukcie."
],
"Mezi samostatnými úlohami přibyly úlohy na řezy krychle, hranolu a jehlanu s automatickou kontrolou řešení.": [
"The standalone tasks now include sections of a cube, a prism and a pyramid with automatic checking of the solution.",
"Medzi samostatnými úlohami pribudli úlohy na rezy kocky, hranola a ihlana s automatickou kontrolou riešenia."
],
"Výkres z Řezů těles lze převést do všech zbývajících promítání a exportovat do PDF.": [
"A drawing from Sections of solids can be converted to all other projections and exported to PDF.",
"Výkres z Rezov telies je možné previesť do všetkých ostatných premietaní a exportovať do PDF."
],
"Ve všech režimech nyní můžete vytvářet vlastní krokované návody. Jednotlivé kroky postupně představí průběh konstrukce podobně jako prezentace.": [
"In all modes you can now create your own step-by-step guides. The individual steps present the course of the construction one by one, similar to a presentation.",
"Vo všetkých režimoch teraz môžete vytvárať vlastné krokované návody. Jednotlivé kroky postupne predstavia priebeh konštrukcie podobne ako prezentácia."
],
"Návod se ukládá přímo do souboru .monge. Po otevření výkresu aplikace nabídne jeho přehrání.": [
"The guide is saved directly in the .monge file. When the drawing is opened, the application offers to play it.",
"Návod sa ukladá priamo do súboru .monge. Po otvorení výkresu aplikácia ponúkne jeho prehranie."
],
"Hotový návod lze exportovat do PDF jako sérii snímků, které můžete použít například při výuce nebo prezentaci postupu.": [
"A finished guide can be exported to PDF as a series of slides that you can use, for example, in teaching or to present the procedure.",
"Hotový návod je možné exportovať do PDF ako sériu snímok, ktoré môžete použiť napríklad pri výučbe alebo prezentácii postupu."
],
"Ke každému kroku lze pomocí textového editoru doplnit vysvětlení. Editor podporuje také matematické symboly.": [
"An explanation can be added to each step using the text editor. The editor also supports mathematical symbols.",
"Ku každému kroku je možné pomocou textového editora doplniť vysvetlenie. Editor podporuje aj matematické symboly."
],
"Vzhled objektů lze pro jednotlivé kroky návodu upravit bez změny samotného výkresu — například objekt zvýraznit nebo mu nastavit jinou barvu či styl čáry.": [
"The appearance of objects can be adjusted for individual steps of the guide without changing the drawing itself — for example, highlight an object or give it a different colour or line style.",
"Vzhľad objektov je možné pre jednotlivé kroky návodu upraviť bez zmeny samotného výkresu — napríklad objekt zvýrazniť alebo mu nastaviť inú farbu či štýl čiary."
],
"Při tvorbě návodu lze kroky přeskakovat, takže do výsledného postupu nemusíte zahrnout každou změnu ve výkresu.": [
"Steps can be skipped when creating a guide, so you do not have to include every change of the drawing in the final procedure.",
"Pri tvorbe návodu je možné kroky preskakovať, takže do výsledného postupu nemusíte zahrnúť každú zmenu vo výkrese."
],
"Nastavení": [
"Settings",
"Nastavenia"
],
"V nastavení si nyní můžete zvolit vlastní maximální počet kroků uchovávaných v historii změn.": [
"You can now set your own maximum number of steps kept in the change history.",
"V nastaveniach si teraz môžete zvoliť vlastný maximálny počet krokov uchovávaných v histórii zmien."
],
"Reset postupu v tutoriálech a v samostatných úlohách je nyní nutné potvrdit, aby postup nesmazalo nechtěné kliknutí.": [
"Resetting the progress in tutorials and standalone tasks now has to be confirmed, so that an accidental click does not delete your progress.",
"Reset postupu v tutoriáloch a v samostatných úlohách je teraz nutné potvrdiť, aby postup nezmazalo nechcené kliknutie."
],
"Vrcholy kliknutého n-úhelníku v axonometrii už odpovídají zvolené poloze kurzoru.": [
"The vertices of a clicked polygon in axonometry now match the chosen cursor position.",
"Vrcholy kliknutého n-uholníka v axonometrii už zodpovedajú zvolenej polohe kurzora."
],
"Vytvoření a následné pojmenování bodu se nyní uloží jako jediný krok historie.": [
"Creating a point and naming it is now saved as a single history step.",
"Vytvorenie a následné pomenovanie bodu sa teraz uloží ako jediný krok histórie."
],
"Změny tloušťky čar a velikosti bodů už do historie neukládají zbytečné mezikroky.": [
"Changes of line width and point size no longer save unnecessary intermediate steps to the history.",
"Zmeny hrúbky čiar a veľkosti bodov už do histórie neukladajú zbytočné medzikroky."
],
"Ve 3D náhledu se nyní zobrazují popisky vrcholů všech těles bez ohledu na způsob jejich vytvoření.": [
"The 3D preview now shows vertex labels of all solids, regardless of how they were created.",
"V 3D náhľade sa teraz zobrazujú popisy vrcholov všetkých telies bez ohľadu na spôsob ich vytvorenia."
],
"Do angličtiny a slovenštiny bylo přeloženo několik dříve nepřeložených textů.": [
"Several previously untranslated texts have been translated into English and Slovak.",
"Do angličtiny a slovenčiny bolo preložených niekoľko predtým nepreložených textov."
],
"Upraveno škálování UI na menších monitorech.": [
"Adjusted UI scaling on smaller monitors.",
"Upravené škálovanie UI na menších monitoroch."
],
"<span class=\"release-version\"> <strong>Verze 1.4.0</strong> <time datetime=\"2026-11-17\"> - 17. listopadu 2026</time> </span>": [
"<span class=\"release-version\"> <strong>Version 1.4.0</strong> <time datetime=\"2026-11-17\"> - 17 November 2026</time> </span>",
"<span class=\"release-version\"> <strong>Verzia 1.4.0</strong> <time datetime=\"2026-11-17\"> - 17. novembra 2026</time> </span>"
],
"Lokalizace": [
"Localization",
"Lokalizácia"
],
"MongeCAD je nyní možné používat v angličtině nebo slovenštině.": [
"MongeCAD can now be used in English or Slovak.",
"MongeCAD je teraz možné používať v angličtine alebo slovenčine."
],
"Usnadnění": [
"Usability",
"Uľahčenie práce"
],
"Nastavení aplikace je nyní přehlednější.": [
"The application settings are now clearer.",
"Nastavenia aplikácie sú teraz prehľadnejšie."
],
"Ořezávání přímek po vytvoření v axonometrii nebo Mongeově promítání lze nyní globálně vypnout v nastavení.": [
"Clipping of newly created lines in axonometry or Monge projection can now be turned off globally in the settings.",
"Orezávanie priamok po vytvorení v axonometrii alebo Mongeovom premietaní je teraz možné globálne vypnúť v nastaveniach."
],
"Nově lze vložit rovinu i pomocí osových úseků (souřadnicové zadání roviny).": [
"A plane can now also be entered by its axis intercepts (coordinate input of a plane).",
"Novo je možné zadať rovinu aj pomocou osových úsekov (súradnicové zadanie roviny)."
],
"V axonometrii přibyl sdružený mód pro body, přímky a úsečky. Funkčnost je shodná s kótovaným promítáním.": [
"Axonometry has a new associated mode for points, lines and segments. It works the same way as in dimensioned projection.",
"V axonometrii pribudol združený mód pre body, priamky a úsečky. Funguje rovnako ako v kótovanom premietaní."
],
"Veškeré kuželosečky mají teď ve výkresu interaktivní popisek stejně jako ostatní objekty.": [
"All conics now have an interactive label in the drawing, just like other objects.",
"Všetky kužeľosečky majú teraz vo výkrese interaktívny popis rovnako ako ostatné objekty."
],
"Nabídka speciálních znaků pro pojmenování objektů byla rozšířena.": [
"The selection of special characters for naming objects has been extended.",
"Ponuka špeciálnych znakov na pomenovanie objektov bola rozšírená."
],
"Přidána podpora uzávorkování názvů pomocných konstrukcí a indexy se nyní vepisují dovnitř závorek.": [
"Names of auxiliary constructions can now be put in brackets, and indices are now written inside the brackets.",
"Pridaná podpora zátvoriek v názvoch pomocných konštrukcií a indexy sa teraz vpisujú dovnútra zátvoriek."
],
"Aktualizace": [
"Updates",
"Aktualizácie"
],
"Aplikace se nově umí aktualizovat sama: při nové verzi stačí v dialogu kliknout na „Aktualizovat a restartovat“ (platí pro instalaci z instalátoru ve Windows a z balíčku .deb v Linuxu).": [
"The application can now update itself: when a new version is available, just click “Update and restart” in the dialog (applies to installations from the Windows installer and from the .deb package on Linux).",
"Aplikácia sa teraz vie aktualizovať sama: pri novej verzii stačí v dialógu kliknúť na „Aktualizovať a reštartovať“ (platí pre inštaláciu z inštalátora vo Windows a z balíčka .deb v Linuxe)."
],
"Přidána základní sada návodů pro Mongeovo promítání, kótované promítání, kosoúhlé promítání a kolmou axonometrii.": [
"Added a basic set of tutorials for Monge projection, dimensioned projection, oblique projection and orthogonal axonometry.",
"Pridaná základná sada návodov pre Mongeovo premietanie, kótované premietanie, kosouhlé premietanie a kolmú axonometriu."
],
"Návody slouží k nauce základních konstrukcí a osvojení si používání programu.": [
"The tutorials teach the basic constructions and how to use the program.",
"Návody slúžia na naučenie základných konštrukcií a osvojenie si používania programu."
],
"Počet návodů bude v budoucnu rozšiřován.": [
"More tutorials will be added in the future.",
"Počet návodov sa bude v budúcnosti rozširovať."
],
"Pro každý režim byla přidána sada úloh (celkem přes 120), na jejichž vypracování jsou dovoleny pouze základní nástroje.": [
"Each mode now has a set of tasks (over 120 in total) that may be solved with the basic tools only.",
"Pre každý režim bola pridaná sada úloh (celkovo viac ako 120), na ktorých vypracovanie sú dovolené iba základné nástroje."
],
"Program sám rozpozná, zda byl zadaný úkol v úloze splněn. Uživatel má možnost si řešení zobrazit, úlohu však v takovém pokusu nebude dále možno označit za splněnou.": [
"The program recognizes by itself whether the task has been completed. You can display the solution, but the task can then no longer be marked as completed in that attempt.",
"Program sám rozpozná, či bola zadaná úloha splnená. Používateľ si môže riešenie zobraziť, úlohu však v takom pokuse už nebude možné označiť za splnenú."
],
"Zadání jsou generována náhodně v rámci předem daných pravidel, takže je každá polohová úloha unikátní.": [
"Assignments are generated randomly within predefined rules, so every positional task is unique.",
"Zadania sa generujú náhodne v rámci vopred daných pravidiel, takže každá polohová úloha je jedinečná."
],
"Odměnou za každou vyřešenou úlohu jsou body, kterými si uživatel buduje svůj titul v aplikaci.": [
"Every solved task earns points with which you build up your title in the application.",
"Odmenou za každú vyriešenú úlohu sú body, ktorými si používateľ buduje svoj titul v aplikácii."
],
"Počet úloh bude v budoucnu rozšiřován.": [
"More tasks will be added in the future.",
"Počet úloh sa bude v budúcnosti rozširovať."
],
"Opraven pád aplikace při nešťastném načasování výběru rovnoběžné/kolmé úsečky a resetování konstrukce.": [
"Fixed a crash caused by unlucky timing between selecting a parallel/perpendicular segment and resetting the construction.",
"Opravený pád aplikácie pri nešťastnom načasovaní výberu rovnobežnej/kolmej úsečky a resetovania konštrukcie."
],
"Přímky sloužící jako vzor pro rovnoběžné nebo kolmé směry již indikují výběr podobně jako úsečky.": [
"Lines used as a reference for parallel or perpendicular directions now indicate the selection, just like segments.",
"Priamky slúžiace ako vzor pre rovnobežné alebo kolmé smery už indikujú výber podobne ako úsečky."
],
"Přepracována logika speciálního kurzoru, který se na některých strojích nevykresloval správně.": [
"Reworked the logic of the special cursor, which was not drawn correctly on some machines.",
"Prepracovaná logika špeciálneho kurzora, ktorý sa na niektorých počítačoch nevykresľoval správne."
],
"Aktualizovány popisky nástrojů, které zobrazovaly špatnou klávesovou zkratku.": [
"Updated tooltips of tools that showed a wrong keyboard shortcut.",
"Aktualizované popisy nástrojov, ktoré zobrazovali nesprávnu klávesovú skratku."
],
"V kótovaném promítání sdružené konstrukce pro přímky, roviny a úsečky již akceptují výběr bodů ze seznamu objektů (dříve jen kliknutí na výkresu).": [
"In dimensioned projection, associated constructions of lines, planes and segments now accept selecting points from the object list (previously only by clicking in the drawing).",
"V kótovanom premietaní združené konštrukcie pre priamky, roviny a úsečky už akceptujú výber bodov zo zoznamu objektov (predtým len kliknutím do výkresu)."
],
"U nástroje \"Přenést vzdálenost\" se již kurzor přichytává k průsečíkům, které leží v horizontálním či vertikálním směru od prvního bodu.": [
"With the “Transfer distance” tool, the cursor now snaps to intersections lying horizontally or vertically from the first point.",
"Pri nástroji „Preniesť vzdialenosť“ sa kurzor už prichytáva k priesečníkom, ktoré ležia vo vodorovnom či zvislom smere od prvého bodu."
],
"Detekce vytvořených mnohoúhelníků přepracována, aby rozpoznala i rozšíření na mnohoúhelník o více vrcholech než byl původní.": [
"Detection of created polygons has been reworked so that it also recognizes an extension to a polygon with more vertices than the original one.",
"Detekcia vytvorených mnohouholníkov bola prepracovaná, aby rozpoznala aj rozšírenie na mnohouholník s viacerými vrcholmi, než mal pôvodný."
],
"Pojmenování mnohoúhelníků, jehlanů a kvádrů bylo přepracováno, aby přejmenování vrcholů bylo přehlednější.": [
"Naming of polygons, pyramids and cuboids has been reworked to make renaming of vertices clearer.",
"Pomenovanie mnohouholníkov, ihlanov a kvádrov bolo prepracované, aby bolo premenovanie vrcholov prehľadnejšie."
],
"Sdílené popisky objektů, překrývají-li se, nově zahrnují i pomocné body a přímky.": [
"Shared labels of overlapping objects now include auxiliary points and lines as well.",
"Zdieľané popisy prekrývajúcich sa objektov teraz zahŕňajú aj pomocné body a priamky."
],
"Opravena chyba, kdy se horní indexy v názvu bodů v kótovaném promítání zobrazovaly za kótou.": [
"Fixed a bug where superscripts in point names in dimensioned projection were displayed after the elevation.",
"Opravená chyba, keď sa horné indexy v názve bodov v kótovanom premietaní zobrazovali za kótou."
],
"Popisky konstrukcí v PDF exportu jsou nyní konzistentnější s náhledem.": [
"Construction labels in the PDF export are now more consistent with the preview.",
"Popisy konštrukcií v PDF exporte sú teraz konzistentnejšie s náhľadom."
],
"Barvy průměten ve 3D náhledu se po zavření a opětovném otevření již neresetují.": [
"Colours of the projection planes in the 3D preview no longer reset after closing and reopening.",
"Farby priemetní v 3D náhľade sa po zatvorení a opätovnom otvorení už neresetujú."
],
"Horní indexy by již neměly zůstávat v nabídce pojmenování objektů z předchozích konstrukcí.": [
"Superscripts should no longer stay in the naming menu from previous constructions.",
"Horné indexy by už nemali zostávať v ponuke pomenovania objektov z predchádzajúcich konštrukcií."
],
"Hlavní menu aplikace si nyní drží rozpracovaný stav při přepínání mezi kartami výkresů a domovskou obrazovkou.": [
"The main menu now keeps its state when switching between drawing tabs and the home screen.",
"Hlavné menu aplikácie si teraz drží rozpracovaný stav pri prepínaní medzi kartami výkresov a domovskou obrazovkou."
],
"Spuštění vestavěného 3D okna nyní správně centruje výkres (zejména v Axonometrii).": [
"Opening the embedded 3D window now centres the drawing correctly (especially in axonometry).",
"Spustenie vstavaného 3D okna teraz správne centruje výkres (najmä v axonometrii)."
],
"Při převodu výkresu mezi režimy Mongeovo a Kótované promítání se nyní resetují veškeré pomocné konstrukce.": [
"Converting a drawing between Monge projection and dimensioned projection now resets all auxiliary constructions.",
"Pri prevode výkresu medzi Mongeovým a kótovaným premietaním sa teraz resetujú všetky pomocné konštrukcie."
],
"Okno aplikace nyní respektuje světlý/tmavý režim.": [
"The application window now respects the light/dark mode.",
"Okno aplikácie teraz rešpektuje svetlý/tmavý režim."
],
"Doplnění průmětů přímek v axonometrii již akceptuje jako vzor pro rovnoběžný a kolmý směr i axonometrický průmět jiné přímky.": [
"Completing line projections in axonometry now also accepts the axonometric projection of another line as a reference for the parallel and perpendicular direction.",
"Doplnenie priemetov priamok v axonometrii už akceptuje ako vzor pre rovnobežný a kolmý smer aj axonometrický priemet inej priamky."
],
"Dokončení přímek se zapnutou kolmostí nebo rovnoběžností nyní nepřeskakuje pojmenování (pokud bylo zapnuto).": [
"Completing lines with perpendicularity or parallelism turned on no longer skips naming (if naming is enabled).",
"Dokončenie priamok so zapnutou kolmosťou alebo rovnobežnosťou už nepreskakuje pomenovanie (ak je zapnuté)."
],
"U hyperbol v nárysu je opraveno přichytávání kurzoru a nastavování viditelnosti.": [
"Fixed cursor snapping and visibility settings of hyperbolas in the elevation.",
"Pri hyperbolách v náryse je opravené prichytávanie kurzora a nastavovanie viditeľnosti."
],
"Doplnění průmětu úsečky v Mongeově promítání už nebude duplikovat původní průmět při zapnuté kolmosti nebo rovnoběžnosti.": [
"Completing a segment projection in Monge projection no longer duplicates the original projection when perpendicularity or parallelism is turned on.",
"Doplnenie priemetu úsečky v Mongeovom premietaní už neduplikuje pôvodný priemet pri zapnutej kolmosti alebo rovnobežnosti."
]
};
var ATTR = {
"MongeCAD je program zdarma pro deskriptivní geometrii a rýsování: Mongeovo promítání, axonometrie, kótované promítání, řezy těles (stereometrie) a živá 3D vizualizace pro Windows a Linux. Mongeovo promítání a rýsování v rovině spustíte i online v prohlížeči, včetně 3D náhledu a bez instalace.": [
"MongeCAD is free software for descriptive geometry and technical drawing: Monge projection, axonometry, dimensioned projection, sections of solids (solid geometry) and live 3D visualization for Windows and Linux. Monge projection and drawing in the plane also run online in your browser, including the 3D preview and with no installation.",
"MongeCAD je program zadarmo na deskriptívnu geometriu a rysovanie: Mongeovo premietanie, axonometria, kótované premietanie, rezy telies (stereometria) a živá 3D vizualizácia pre Windows a Linux. Mongeovo premietanie a rysovanie v rovine spustíte aj online v prehliadači, vrátane 3D náhľadu a bez inštalácie."
],
"Průnik válce s jednodílným rotačním hyperboloidem — živý 3D pohled MongeCAD": [
"Intersection of a cylinder and a hyperboloid of one sheet — live 3D view in MongeCAD",
"Prienik valca s jednodielnym rotačným hyperboloidom — živý 3D pohľad MongeCAD"
],
"Hlavní okno MongeCAD v tmavém režimu: konstrukce řezu kužele rovinou ve sdružených průmětnách": [
"The main MongeCAD window in dark mode: construction of a plane section of a cone in associated projections",
"Hlavné okno MongeCAD v tmavom režime: konštrukcia rezu kužeľa rovinou v združených priemetniach"
],
"Okno 3D náhledu MongeCAD: průnik rotačního hyperboloidu a koule": [
"The MongeCAD 3D preview window: intersection of a hyperboloid of revolution and a sphere",
"Okno 3D náhľadu MongeCAD: prienik rotačného hyperboloidu a gule"
],
"Hlavní okno MongeCAD: eliptický řez kužele": [
"The main MongeCAD window: elliptic section of a cone",
"Hlavné okno MongeCAD: eliptický rez kužeľa"
],
"Vektorový výkres: axonometrické zobrazení průniku válce a jednodílného rotačního hyperboloidu": [
"Vector drawing: axonometric view of the intersection of a cylinder and a hyperboloid of one sheet",
"Vektorový výkres: axonometrické zobrazenie prieniku valca a jednodielneho rotačného hyperboloidu"
],
"Výkres: průsečnice dvou rovin v kótovaném promítání": [
"Drawing: intersection line of two planes in dimensioned projection",
"Výkres: priesečnica dvoch rovín v kótovanom premietaní"
],
"Vektorový výkres: řez anuloidu (torusu) tečnou rovinou": [
"Vector drawing: section of a torus by a tangent plane",
"Vektorový výkres: rez anuloidu (torusu) dotykovou rovinou"
],
"Vektorový výkres: řez kulové plochy rovinou v Mongeově promítání": [
"Vector drawing: plane section of a sphere in Monge projection",
"Vektorový výkres: rez guľovej plochy rovinou v Mongeovom premietaní"
],
"Vektorový výkres: řez válce rovinou v kolmé axonometrii": [
"Vector drawing: plane section of a cylinder in orthogonal axonometry",
"Vektorový výkres: rez valca rovinou v kolmej axonometrii"
],
"Řez válce v axonometrii (3D náhled)": [
"Section of a cylinder in axonometry (3D preview)",
"Rez valca v axonometrii (3D náhľad)"
],
"Stáhněte si MongeCAD 1.5.0 pro Windows (instalátor) nebo Linux (balíček .deb či portable ZIP). Zdarma.": [
"Download MongeCAD 1.5.0 for Windows (installer) or Linux (.deb package or portable ZIP). Free.",
"Stiahnite si MongeCAD 1.5.0 pre Windows (inštalátor) alebo Linux (balíček .deb či portable ZIP). Zadarmo."
],
"Jak MongeCAD vznikl, proč, a kdo za ním stojí — a jak můžete podpořit jeho další vývoj.": [
"How MongeCAD came to be, why, and who is behind it — and how you can support its further development.",
"Ako MongeCAD vznikol, prečo a kto zaň stojí — a ako môžete podporiť jeho ďalší vývoj."
],
"QR platba na podporu vývoje MongeCAD (Fio banka)": [
"QR payment to support the development of MongeCAD (Fio banka)",
"QR platba na podporu vývoja MongeCAD (Fio banka)"
],
"MongeCAD přímo v prohlížeči: Mongeovo promítání a rýsování v rovině bez instalace. Odlehčená verze desktopové aplikace pro deskriptivní geometrii.": [
"MongeCAD right in your browser: Monge projection and drawing in the plane with no installation. A lightweight version of the desktop application for descriptive geometry.",
"MongeCAD priamo v prehliadači: Mongeovo premietanie a rysovanie v rovine bez inštalácie. Odľahčená verzia desktopovej aplikácie pre deskriptívnu geometriu."
],
"Přehled novinek, oprav a úprav v jednotlivých verzích aplikace MongeCAD.": [
"Overview of new features, fixes and changes in individual versions of MongeCAD.",
"Prehľad noviniek, opráv a úprav v jednotlivých verziách aplikácie MongeCAD."
],
"Licenční podmínky MongeCADu a přehled licencí knihoven, písem a ikon, které aplikace používá.": [
"MongeCAD licence terms and an overview of the licences of the libraries, fonts and icons the application uses.",
"Licenčné podmienky MongeCADu a prehľad licencií knižníc, písiem a ikon, ktoré aplikácia používa."
],
"Interaktivní návody a více než 130 samostatných úloh s automatickou kontrolou řešení v aplikaci MongeCAD.": [
"Interactive tutorials and more than 130 standalone tasks with automatic solution checking in MongeCAD.",
"Interaktívne návody a viac ako 130 samostatných úloh s automatickou kontrolou riešenia v aplikácii MongeCAD."
]
};
var JS = {
"Prohlížeč přerušil vykreslování": [
"The browser interrupted rendering",
"Prehliadač prerušil vykresľovanie"
],
"Zkus zavřít náročné video na jiné kartě a obnovit aplikaci.": [
"Try closing a demanding video in another tab and reload the application.",
"Skús zavrieť náročné video na inej karte a obnoviť aplikáciu."
],
"Obnovit aplikaci": [
"Reload the application",
"Obnoviť aplikáciu"
],
"Načítání trvá déle než obvykle. Zkuste stránku obnovit.": [
"Loading is taking longer than usual. Try reloading the page.",
"Načítavanie trvá dlhšie ako zvyčajne. Skúste stránku obnoviť."
],
"Stahuji aplikaci… {0} z {1}": [
"Downloading the application… {0} of {1}",
"Sťahujem aplikáciu… {0} z {1}"
],
"Stahuji aplikaci… {0}": [
"Downloading the application… {0}",
"Sťahujem aplikáciu… {0}"
],
"Spouštím aplikaci…": [
"Starting the application…",
"Spúšťam aplikáciu…"
],
"Hotovo": [
"Done",
"Hotovo"
]
};


  var SVG_RE = /<svg[\s\S]*?<\/svg>/gi;
  var PLACEHOLDER = '<svg></svg>';
  var SKIP_TAGS = { SCRIPT: 1, STYLE: 1, SVG: 1, NOSCRIPT: 1, TEMPLATE: 1, CANVAS: 1 };
  var ATTRS = ['alt', 'title', 'aria-label'];

  function storedLanguage() {
    try {
      var s = localStorage.getItem(STORAGE_KEY);
      if (LANGS.indexOf(s) >= 0) return s;
    } catch (e) { /* localStorage může být zakázaný */ }
    return null;
  }

  function browserLanguage() {
    var list = (navigator.languages && navigator.languages.length) ? navigator.languages : [navigator.language || 'cs'];
    for (var i = 0; i < list.length; i++) {
      var code = String(list[i] || '').toLowerCase().slice(0, 2);
      if (code === 'cs' || code === 'sk') return code;
      if (code === 'en') return 'en';
    }
    return 'en';
  }

  function normalize(html) {
    return html.replace(SVG_RE, PLACEHOLDER).replace(/\s+/g, ' ').trim();
  }

  function normalizeText(text) {
    return String(text).replace(/\s+/g, ' ').trim();
  }

  // Klíče slovníku projdou stejnou serializací prohlížeče jako obsah stránky
  // (entity, uvozovky u atributů…), aby se porovnávalo jablko s jablkem.
  var canonical = null;
  function canonicalDict() {
    if (canonical) return canonical;
    canonical = {};
    var tpl = document.createElement('template');
    for (var key in DICT) {
      if (!Object.prototype.hasOwnProperty.call(DICT, key)) continue;
      tpl.innerHTML = key;
      canonical[normalize(tpl.innerHTML)] = DICT[key];
    }
    return canonical;
  }

  var attrDict = null;
  function canonicalAttrs() {
    if (attrDict) return attrDict;
    attrDict = {};
    for (var key in ATTR) {
      if (Object.prototype.hasOwnProperty.call(ATTR, key)) attrDict[normalizeText(key)] = ATTR[key];
    }
    return attrDict;
  }

  // Jednotky se hledají jen jednou, nad původním českým obsahem.
  var blocks = null;
  var titleUnit = null;
  var descriptionUnit = null;

  function collect() {
    if (blocks) return;
    blocks = [];
    var dict = canonicalDict();

    (function walk(el) {
      var children = el.children;
      for (var i = 0; i < children.length; i++) {
        var child = children[i];
        if (SKIP_TAGS[child.tagName.toUpperCase()] || child.hasAttribute('data-no-i18n')) continue;
        var html = child.innerHTML;
        var hit = html && dict[normalize(html)];
        if (hit) {
          blocks.push({ el: child, cs: html, svgs: html.match(SVG_RE) || [], tr: hit });
        } else {
          walk(child);
        }
      }
    })(document.body);

    var title = normalizeText(document.title);
    if (dict[title]) titleUnit = { cs: document.title, tr: dict[title] };
    var meta = document.querySelector('meta[name="description"]');
    var adict = canonicalAttrs();
    if (meta && adict[normalizeText(meta.content)]) {
      descriptionUnit = { el: meta, cs: meta.content, tr: adict[normalizeText(meta.content)] };
    }
  }

  function translated(unit, lang) {
    return lang === 'cs' ? unit.cs : unit.tr[COLUMN[lang]];
  }

  function withSvgs(html, svgs) {
    var i = 0;
    return html.replace(/<svg><\/svg>/g, function () { return svgs[i++] || ''; });
  }

  var current = 'cs';

  function apply(lang) {
    if (LANGS.indexOf(lang) < 0) lang = 'cs';
    collect();
    // Stránka je napsaná česky – při prvním použití češtiny není co vyměňovat.
    var untouched = current === 'cs' && lang === 'cs';
    for (var i = 0; !untouched && i < blocks.length; i++) {
      var b = blocks[i];
      // Prvky po přeložení nahradíme novými – uvnitř bloku se proto znovu zapojí odkazy.
      b.el.innerHTML = lang === 'cs' ? b.cs : withSvgs(translated(b, lang), b.svgs);
    }
    // Atributy uvnitř přeložených bloků se po výměně innerHTML vrátí do češtiny,
    // proto se aktualizují i na nově vytvořených prvcích.
    var adict = canonicalAttrs();
    var all = untouched ? [] : document.querySelectorAll('[alt],[title],[aria-label]');
    for (var j = 0; j < all.length; j++) {
      if (all[j].closest('[data-no-i18n]')) continue;
      for (var a = 0; a < ATTRS.length; a++) {
        var el = all[j];
        var name = ATTRS[a];
        var value = el.getAttribute(name);
        if (!value) continue;
        var origKey = 'data-i18n-cs-' + name;
        var cs = el.getAttribute(origKey) || value;
        var hit = adict[normalizeText(cs)];
        if (!hit) continue;
        if (!el.hasAttribute(origKey)) el.setAttribute(origKey, cs);
        el.setAttribute(name, lang === 'cs' ? cs : hit[COLUMN[lang]]);
      }
    }
    if (titleUnit) document.title = translated(titleUnit, lang);
    if (descriptionUnit) descriptionUnit.el.setAttribute('content', translated(descriptionUnit, lang));
    document.documentElement.setAttribute('lang', lang);
    current = lang;
    updateSwitcher();
    try {
      window.dispatchEvent(new CustomEvent('mongecad-lang', { detail: lang }));
    } catch (e) { /* starší prohlížeče */ }
  }

  function setLanguage(lang) {
    try { localStorage.setItem(STORAGE_KEY, lang); } catch (e) { /* bez úložiště jen pro tuto stránku */ }
    apply(lang);
  }

  var switcher = null;

  function buildSwitcher() {
    var host = document.querySelector('.site-top');
    if (!host) return;
    switcher = document.createElement('div');
    switcher.className = 'lang-switch';
    switcher.setAttribute('role', 'group');
    switcher.setAttribute('data-no-i18n', '');
    switcher.setAttribute('aria-label', 'Jazyk / Language');
    LANGS.forEach(function (lang) {
      var button = document.createElement('button');
      button.type = 'button';
      button.textContent = LABELS[lang];
      button.title = NAMES[lang];
      button.lang = lang;
      button.setAttribute('data-lang', lang);
      button.addEventListener('click', function () { setLanguage(lang); });
      switcher.appendChild(button);
    });
    var anchor = host.querySelector('.github-link');
    host.insertBefore(switcher, anchor || null);
  }

  function updateSwitcher() {
    if (!switcher) return;
    var buttons = switcher.querySelectorAll('button');
    for (var i = 0; i < buttons.length; i++) {
      var active = buttons[i].getAttribute('data-lang') === current;
      buttons[i].classList.toggle('active', active);
      buttons[i].setAttribute('aria-pressed', active ? 'true' : 'false');
    }
  }

  /** Překlad textů skládaných ve skriptech stránek: mcT("Stahuji… {0}", hodnota). */
  window.mcT = function (cs) {
    var text = cs;
    if (current !== 'cs' && JS[cs]) text = JS[cs][COLUMN[current]];
    for (var i = 1; i < arguments.length; i++) text = text.split('{' + (i - 1) + '}').join(String(arguments[i]));
    return text;
  };
  window.mcLanguage = function () { return current; };
  /** Volá MongeCAD Web, když uživatel změní jazyk v nastavení aplikace. */
  window.mcSetLanguage = function (lang) {
    if (LANGS.indexOf(lang) >= 0 && lang !== current) setLanguage(lang);
  };

  // Přeložené jsou jen stránky; tlačítka aplikace (MongeCAD Web) si jazyk řídí samy.
  buildSwitcher();
  // Roboti vyhledávačů (Googlebot vykresluje JS s anglickým prohlížečem) mají indexovat
  // původní český obsah stránky, ne automatický překlad podle jazyka prohlížeče.
  var isCrawler = /bot|crawl|spider|slurp|seznam|lighthouse|headlesschrome/i.test(navigator.userAgent || '');
  apply(isCrawler ? 'cs' : (storedLanguage() || browserLanguage()));
})();
