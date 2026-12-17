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

Ocenjena je specifikacija zgodbe US-07. Izbrani dimenziji: Precise (P) in Compartmentalized (C). Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti niti, 4 – strinjam se, 5 – popolnoma se strinjam.

<!-- **Ocenjevalec:** Vsi clani -->

### Dimenzija 1: Precise (P)

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| P1.1 Declared Assumptions & Dependencies | 4 | Odvisnosti med nalogami so v stolpcu »Odvisna od«, predpostavke (prijava, lastnik albuma) v »Given«. Odvisnost od obstoječe prijave in pravic je le v podrobnostih. |
| P1.2 Explicit Constraint & Scope Boundaries | 4 | »Obseg« določa dve ravni, samo besedilo in najmanj eno stran, naslov ima 1–100 znakov. Manjkajo omejitve števila poglavij in strani. |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | 3 | Odvisnosti so samo na ravni nalog, tveganja niso zapisana. |
| P1.4 Dependency Verification & Failure-Mode Handling | 3 | Napačni podatki in prepovedan dostop so opredeljeni, neuspešno shranjevanje in hkratno urejanje pa ne. |
| P2.1 Functional and User Requirement Coverage | 4 | Kriteriji pokrivajo poglavja, strani, časovnico, slike in javni ogled. Manjka premik podpoglavja k drugemu poglavju. |
| P2.2 Exceptional Behavior & Scope Definition | 3 | Robni primeri (album brez poglavij, neprijavljen uporabnik, brisanje poglavja s podpoglavji) niso obravnavani. |
| P2.3 Technical, Operational & Quality Constraints | 2 | Ni nefunkcionalnih zahtev (odzivnost, število slik, dostopnost). |
| P2.4 Dependency & Delivery Planning | 4 | Tabela nalog ima odgovorne člane, točke, odvisnosti in Issue-e. Manjkajo roki in povezava do table. |
| P2.5 Specification Completeness Management | 2 | Ni seznama odprtih vprašanj ali sledenja neskladjem. |

### Dimenzija 2: Compartmentalized (C)

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| C1.1 Behavioral Product Specification | 4 | Kriteriji so zapisani kot Given/When/Then in opisujejo vedenje. Nekateri vsebujejo HTTP kode. |
| C1.2 Separation of Product & Project Concerns | 4 | Zgodba in kriteriji so ločeni od razdelkov »GitHub Issues« in »Podrobnosti implementacije«. |
| C1.3 Traceable Transition to Implementation | 3 | Podrobnosti nadaljujejo kriterije, vendar naloge ne navajajo ID-jev kriterijev (AC-xx). |
| C2.1 Technical Context & Implementation Foundations | 4 | Podrobnosti se sklicujejo na obstoječo kodo (`AlbumSlike`, `Pravice`, `UrediAlbum.jsx`). Tehnološki sklad ni naveden. |
| C2.2 Implementation Planning & Task Organization | 4 | Naloge imajo člane, točke, odvisnosti in rezultate. Manjkajo pogoji, kdaj je naloga končana. |
| C2.3 Requirements-to-Implementation Traceability | 2 | Povezava med kriteriji in nalogami ni zapisana. |
| C2.4 Implementation Data Models & Evolution Planning | 4 | Polja `Poglavje` in `Stran` so našteta, obstoječi albumi se prenesejo na prvo stran. Tipi polj niso zapisani. |

## GitHub Issues

**Tabla (GitHub Project):** _povezava še manjka_

Zahtevnost je podana v točkah (1, 2, 3, 5, 8).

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