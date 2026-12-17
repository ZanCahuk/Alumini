# Scrum v1

## US-07 – Strukturirani albumi (poglavja, podpoglavja, časovnica)

| Atribut | Vrednost |
|---|---|
| ID | US-07 |
| Odgovorni član | Žan |
| Vloga | Registriran uporabnik |

### Uporabniška zgodba

Kot uporabnik želim ustvariti album z možnostjo določanja strukture (npr. poglavja, podpoglavja in časovnice), da lahko fotografije in druge vsebine organiziram glede na posamezne dogodke ali obdobja.

### Opis

Album trenutno vsebuje eno platno, na katero uporabnik razporeja slike. Zgodba album razdeli na strani, vsaka ima svoje platno s slikami, in ga razširi s poglavji in podpoglavji. Poglavje ima naslov, neobvezen opis in neobvezno obdobje. Začne se na eni strani albuma in obsega vse naslednje strani, dokler se ne začne naslednje poglavje. Strani pred prvim poglavjem spadajo v »Uvod«. Časovnica prikaže poglavja in podpoglavja z datumom v kronološkem vrstnem redu.

**Obseg:** največ dve ravni (poglavje in podpoglavje). Album ima vsaj eno stran. »Druge vsebine« so v tej različici besedilni opisi. Video in zvok nista vključena.

## Sprejemni kriteriji

### AC-01: Ustvarjanje poglavja
- **Given:** Prijavljen uporabnik ima odprt svoj album.
- **When:** Doda poglavje z naslovom (1–100 znakov).
- **Then:** Sistem poglavje shrani in ga prikaže na koncu seznama poglavij, tudi po ponovnem odprtju albuma.

### AC-02: Neveljaven naslov
- **Given:** Uporabnik dodaja ali ureja poglavje.
- **When:** Shrani prazen naslov ali naslov, daljši od 100 znakov.
- **Then:** Zaledje vrne `400 Bad Request`, poglavje se ne shrani, vmesnik prikaže sporočilo o napaki.

### AC-03: Ustvarjanje podpoglavja
- **Given:** V albumu obstaja poglavje.
- **When:** Uporabnik mu doda podpoglavje z naslovom.
- **Then:** Podpoglavje se prikaže zamaknjeno pod izbranim poglavjem. Podpoglavju ni mogoče dodati nove ravni (`400 Bad Request`).

### AC-04: Obdobje in časovnica
- **Given:** Album ima poglavja z vnesenim začetnim in neobveznim končnim datumom.
- **When:** Uporabnik odpre pogled »Časovnica«.
- **Then:** Poglavja in podpoglavja z datumom so razvrščena od najstarejšega začetnega datuma naprej. Tista brez datuma so navedena na koncu pod »Brez datuma«.

### AC-05: Neveljavno obdobje
- **Given:** Uporabnik ureja poglavje.
- **When:** Vnese končni datum pred začetnim.
- **Then:** Zaledje vrne `400 Bad Request` in obdobje se ne shrani.

### AC-06: Slike po straneh
- **Given:** Album ima vsaj dve strani s shranjenimi slikami.
- **When:** Uporabnik na eni strani doda, premakne ali odstrani sliko in shrani.
- **Then:** Spremeni se samo postavitev te strani, postavitve drugih strani ostanejo enake.

### AC-07: Urejanje in vrstni red
- **Given:** Album ima vsaj dve poglavji na isti ravni.
- **When:** Uporabnik spremeni naslov, opis, obdobje ali vrstni red.
- **Then:** Spremembe so vidne po ponovnem odprtju albuma.

### AC-08: Brisanje poglavja
- **Given:** Poglavje ima slike ali podpoglavja.
- **When:** Uporabnik izbere brisanje in ga potrdi.
- **Then:** Izbrišejo se poglavje, njegova podpoglavja in postavitve slik v njih. Same slike ostanejo med uporabnikovimi slikami.

### AC-09: Obstoječi albumi
- **Given:** Album je bil ustvarjen pred uvedbo poglavij in vsebuje slike.
- **When:** Lastnik ga odpre.
- **Then:** Slike so na prvi strani na enakih položajih kot prej. Stran pred prvim poglavjem spada v »Uvod«.

### AC-10: Dostop in javni ogled
- **Given:** Album pripada uporabniku A.
- **When:** Uporabnik B (ki ni administrator) poskuša spremeniti njegova poglavja.
- **Then:** Sistem spremembo zavrne (`403 Forbidden`). Če je album objavljen, vsi vidijo njegove strani, poglavja in časovnico samo za branje, strani in poglavja zasebnega albuma pa javno niso dostopna (`404`).

### AC-11: Strani albuma
- **Given:** Prijavljen uporabnik ima odprt svoj album.
- **When:** Doda stran, spremeni vrstni red strani ali izbriše stran.
- **Then:** Nova stran se doda na konec in je prazna. Vrstni red je viden po ponovnem odprtju albuma. Ob brisanju se izbrišejo postavitve slik na tej strani, same slike ostanejo med uporabnikovimi slikami. Zadnje strani albuma ni mogoče izbrisati (`400 Bad Request`).

### AC-12: Začetek poglavja na strani
- **Given:** Album ima vsaj eno poglavje in vsaj eno stran.
- **When:** Uporabnik izbere, da se poglavje začne na določeni strani.
- **Then:** Stran in vse naslednje strani do začetka naslednjega poglavja spadajo v to poglavje. Poglavje se začne na največ eni strani, zato se ob izbiri nove strani premakne z stare. Ob brisanju poglavja strani ostanejo.

## Ocena specifikacije po okvirju EPIC

Ocenjena je specifikacija zgodbe US-07 (opis, sprejemni kriteriji, naloge in podrobnosti implementacije v tem dokumentu). Izbrani dimenziji: Precise (P) in Compartmentalized (C). Kriteriji so prepisani s priložene slike okvira EPIC (*The EPIC Framework for Spec-Driven Development*, arXiv:2610.07534). Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti niti, 4 – strinjam se, 5 – popolnoma se strinjam.

**Ocenjevalec:** VSI Člani

### Dimenzija 1: Precise (P)

Natančnost, popolnost in opredeljenost zahtev: ali je kaj predpostavljeno ali manjka in ali so vse odvisnosti navedene.

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| P1.1 Declared Assumptions & Dependencies | 4 | Stolpec »Odvisna od« navaja odvisnosti med nalogami, v »Given« je navedeno, da je uporabnik prijavljen in lastnik albuma. Odvisnosti od obstoječih delov (prijava z JWT, `Pravice.preveriUrejanjeAlbuma`) so omenjene samo v podrobnostih TASK-01, ne kot predpostavka zgodbe. |
| P1.2 Explicit Constraint & Scope Boundaries | 4 | »Obseg« določa največ dve ravni, samo besedilne vsebine, brez videa in zvoka, album ima vsaj eno stran, naslov ima 1–100 znakov. Manjkajo omejitve, ki so v kodi (npr. največja dolžina opisa), in število strani ali poglavij. |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | 3 | Odvisnosti so zapisane na ravni nalog (stolpec »Odvisna od«), ne pa na ravni posameznih kriterijev. Tveganja (npr. prenos obstoječih albumov na prvo stran, brisanje poglavja, ki se začne na strani) niso zapisana in niso povezana s kriteriji ali nalogami. |
| P1.4 Dependency Verification & Failure-Mode Handling | 3 | Napake so opredeljene za neveljaven naslov (AC-02), obdobje (AC-05), tretjo raven (AC-03), tujega uporabnika in zasebni album (AC-10) ter zadnjo stran (AC-11). Ni opredeljeno, kaj se zgodi, če shranjevanje ne uspe, če poglavje ali stran ne obstaja ali če album urejata dva uporabnika hkrati. |
| P2.1 Functional and User Requirement Coverage | 4 | Kriteriji pokrivajo ustvarjanje, urejanje, vrstni red in brisanje poglavij, podpoglavja, obdobje, časovnico, slike po straneh, strani, začetek poglavja na strani, obstoječe albume in javni ogled. Ni opredeljeno premikanje podpoglavja pod drugo poglavje. |
| P2.2 Exceptional Behavior & Scope Definition | 3 | Obravnavane so napačne vrednosti in prepovedan dostop, ne pa robni primeri: album brez poglavij pri časovnici, neprijavljen uporabnik (`401`), brisanje poglavja s podpoglavji (AC-08 se ne ujema s trenutno kodo). |
| P2.3 Technical, Operational & Quality Constraints | 2 | Ni nefunkcionalnih zahtev (odzivnost, število slik ali strani, dostopnost vmesnika, delovanje na mobilnih napravah). Tehnične omejitve so samo mimogrede v podrobnostih (npr. platno 1200 x 800 se ne omenja). |
| P2.4 Dependency & Delivery Planning | 4 | Tabela nalog ima odgovorne člane, točke zahtevnosti, odvisnosti in povezave na GitHub Issues. Manjkajo roki, prioriteta in povezava do table. |
| P2.5 Specification Completeness Management | 2 | Ni seznama odprtih vprašanj, sledenja spremembam ali statusa kriterijev. Znana neskladja (AC-08 proti kodi, 100 proti 150 znakov za naslov) niso zapisana. |

### Dimenzija 2: Compartmentalized (C)

Ustrezna razmejitev obsega in ločevanje vidikov: kaj (specifikacija) je ločeno od kako (načrt) in dela (naloge).

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| C1.1 Behavioral Product Specification | 4 | Sprejemni kriteriji so zapisani kot Given/When/Then in opisujejo vedenje, ki ga uporabnik vidi. Nekateri vsebujejo tehnične podrobnosti (`400 Bad Request`, `403 Forbidden`, `404`). |
| C1.2 Separation of Product & Project Concerns | 4 | Zgodba in kriteriji so ločeni od razdelkov »GitHub Issues« in »Podrobnosti implementacije«. Točke, odgovorni člani in odvisnosti niso pomešani s kriteriji. |
| C1.3 Traceable Transition to Implementation | 3 | Podrobnosti nalog nadaljujejo opis in kriterije (entitete, končne točke, komponente), vendar nobena naloga ne navaja ID-jev kriterijev (AC-xx), ki jih izpolnjuje. |
| C2.1 Technical Context & Implementation Foundations | 4 | Podrobnosti se sklicujejo na obstoječo kodo: `AlbumSlike`, `deleteByAlbumId`, `Pravice.preveriUrejanjeAlbuma`, `UrediAlbum.jsx`, `JavniAlbumiController`. Tehnološki sklad (Spring Boot, React, PostgreSQL) ni naveden v dokumentu. |
| C2.2 Implementation Planning & Task Organization | 4 | Naloge so dobro organizirane: tabela ima odgovornega člana, točke, odvisnosti in povezavo na Issue, podrobnosti pa za vsako nalogo naštejejo, kaj nastane (entitete, končne točke, komponente, testi). Manjkajo pogoji, kdaj je naloga končana, in vrstni red po sprintih. |
| C2.3 Requirements-to-Implementation Traceability | 2 | Povezava med kriteriji in nalogami ni zapisana. Iz besedila je razvidno le, da TASK-07 ustreza AC-11 in AC-12, TASK-04 pa AC-04, ostalo je treba uganiti. |
| C2.4 Implementation Data Models & Evolution Planning | 4 | TASK-01 in TASK-07 našteta polja entitet `Poglavje` in `Stran`. Obstoječi podatki se prenesejo na prvo stran brez ročne selitve, ob brisanju poglavja se polje strani samo izprazni. Tipi in omejitve polj niso zapisani. |

## GitHub Issues

**Tabla (GitHub Project):**[tabela](https://github.com/users/ZanCahuk/projects/1)

Zahtevnost je podana v točkah (1, 2, 3, 5, 8, 13, ...).

| Naloga | Issue | Odgovorni član | Zahtevnost | Odvisna od |
|---|---|---|---|---|
| TASK-01: Model in API za poglavja | [#24](https://github.com/ZanCahuk/Alumini/issues/24) | Žiga | 8 | – |
| TASK-02: Postavitev slik po poglavjih | [#25](https://github.com/ZanCahuk/Alumini/issues/25) | Žan | 5 | TASK-01, TASK-07 |
| TASK-03: Vmesnik za poglavja in podpoglavja | [#26](https://github.com/ZanCahuk/Alumini/issues/26) | Žan | 5 | TASK-01, TASK-02, TASK-07 |
| TASK-04: Časovnica | [#27](https://github.com/ZanCahuk/Alumini/issues/27) | Žiga | 3 | TASK-01 |
| TASK-05: Javni ogled strukture | [#28](https://github.com/ZanCahuk/Alumini/issues/28) | Uroš | 3 | TASK-02, TASK-04, TASK-07 |
| TASK-06: Unit testi in dokumentacija | [#29](https://github.com/ZanCahuk/Alumini/issues/29) | Uroš | 3 | TASK-01 do TASK-05, TASK-07 |
| TASK-07: Več strani v albumu | [#30](https://github.com/ZanCahuk/Alumini/issues/30) | Žan | 13 | TASK-01 |

## Podrobnosti implementacije

### TASK-01: Model in API za poglavja
- Nova entiteta `Poglavje`: `id`, `album`, `nadrejeno` (neobvezno), `naslov`, `opis`, `datumOd`, `datumDo`, `vrstniRed`.
- `PoglavjeDao` in `PoglavjeController`: `GET` in `POST /albumi/{id}/poglavja`, `PUT` in `DELETE /albumi/{id}/poglavja/{poglavjeId}`.
- Preverjanje naslova, datumov, globine in pripadnosti nadrejenega poglavja istemu albumu.
- Dostop preverja obstoječi `Pravice.preveriUrejanjeAlbuma`.

### TASK-02: Postavitev slik po poglavjih
- `AlbumSlike` dobi polje `stran` (TASK-07). Postavitev slik je vezana na stran, poglavje pa se začne na strani, zato je postavitev vedno »po poglavjih« prek strani.
- `GET` in `PUT /albumi/{id}/slike` dobita neobvezen parameter `stranId` (brez njega: prva stran).
- `PUT` trenutno izbriše vse postavitve albuma (`deleteByAlbumId`). Brisati mora samo postavitve izbrane strani (`deleteByStranId`).
- Preverjanje, katere slike smejo ostati v albumu, še naprej upošteva celoten album.

### TASK-03: Vmesnik za poglavja in podpoglavja
- V `UrediAlbum.jsx` seznam poglavij z dodajanjem, urejanjem, razvrščanjem (gor/dol) in brisanjem s potrditvijo. Poglavje prikaže številko strani, na kateri se začne, klik nanj odpre to stran.
- Vrstica s stranmi: izbira strani, dodajanje, premik nazaj/naprej, brisanje s potrditvijo in izbira poglavja, ki se začne na strani.
- Izbira strani zamenja platno. Ob neshranjenih spremembah vmesnik uporabnika opozori.

### TASK-04: Časovnica
- Nova komponenta `Casovnica.jsx` uporabi podatke iz `GET /albumi/{id}/poglavja` in jih razvrsti po `datumOd`.

### TASK-05: Javni ogled strukture
- `JavniAlbumiController`: `GET /javno/albumi/{id}/poglavja`, `GET /javno/albumi/{id}/strani` in parameter `stranId` za slike, samo za objavljene albume.
- `ObjavljenAlbum.jsx` prikaže strani (s tipkama naprej in nazaj), poglavje trenutne strani in časovnico samo za branje.

### TASK-07: Več strani v albumu
- Nova entiteta `Stran`: `id`, `album`, `poglavje` (neobvezno, poglavje, ki se začne na tej strani), `vrstniRed`. Ob brisanju poglavja se polje `poglavje` samo izprazni (`ON DELETE SET NULL`), ob brisanju albuma se izbrišejo tudi strani.
- Albumi brez strani dobijo ob prvem odpiranju prvo stran, nanjo pa se prenesejo vse obstoječe postavitve na enakih položajih, zato podatkov ni treba seliti ročno (`StraniService`).
- `StranController` (`/albumi/{id}/strani`): `GET` seznam, `POST` nova stran na koncu, `PUT /{stranId}` nastavi poglavje, ki se začne na strani (poglavje je začetek največ ene strani), `PUT /vrstni-red` nov vrstni red (seznam ID-jev vseh strani), `DELETE /{stranId}`. Zadnje strani ni mogoče izbrisati (`400`), tuje ali neobstoječe `404`. Dostop preverja `Pravice.preveriUrejanjeAlbuma`.

### TASK-06: Unit testi in dokumentacija
- Testi za neveljaven naslov, datume, tretjo raven, tuj album, ohranitev postavitev drugih strani, brisanje zadnje strani in prenos obstoječih postavitev na prvo stran.
- Posodobitev `README.md`.
