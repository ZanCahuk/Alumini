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

Album trenutno vsebuje eno platno, na katero uporabnik razporeja slike. Zgodba album razširi s poglavji in podpoglavji. Vsako ima naslov, neobvezen opis, neobvezno obdobje in svoje platno s slikami. Časovnica prikaže poglavja in podpoglavja z datumom v kronološkem vrstnem redu.

**Obseg:** največ dve ravni (poglavje in podpoglavje). »Druge vsebine« so v tej različici besedilni opisi. Video in zvok nista vključena.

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

### AC-06: Slike po poglavjih
- **Given:** Album ima vsaj dve poglavji s shranjenimi slikami.
- **When:** Uporabnik v enem poglavju doda, premakne ali odstrani sliko in shrani.
- **Then:** Spremeni se samo postavitev tega poglavja, postavitve drugih poglavij ostanejo enake.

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
- **Then:** Slike so na platnu »Uvod« na enakih položajih kot prej.

### AC-10: Dostop in javni ogled
- **Given:** Album pripada uporabniku A.
- **When:** Uporabnik B (ki ni administrator) poskuša spremeniti njegova poglavja.
- **Then:** Sistem spremembo zavrne (`403 Forbidden`). Če je album objavljen, vsi vidijo njegova poglavja in časovnico samo za branje, poglavja zasebnega albuma pa javno niso dostopna (`404`).

## Ocena specifikacije po okvirju EPIC

> Ta del se izpolni ročno (zahteva naloge).

Kriterije prepišite s priložene slike. Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti niti, 4 – strinjam se, 5 – popolnoma se strinjam.

**Ocenjevalec:** ______

### Dimenzija 1: ______

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| | | |

### Dimenzija 2: ______

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|---|---|
| | | |

## GitHub Issues

**Tabla (GitHub Project):** _povezava še manjka_

Zahtevnost je podana v točkah (1, 2, 3, 5, 8).

| Naloga | Issue | Odgovorni član | Zahtevnost | Odvisna od |
|---|---|---|---|---|
| TASK-01: Model in API za poglavja | _povezava_ | Žiga | 5 | – |
| TASK-02: Postavitev slik po poglavjih | _povezava_ | Žan | 5 | TASK-01 |
| TASK-03: Vmesnik za poglavja in podpoglavja | _povezava_ | Žan | 5 | TASK-01 |
| TASK-04: Časovnica | _povezava_ | Žiga | 3 | TASK-01 |
| TASK-05: Javni ogled strukture | _povezava_ | Uroš | 3 | TASK-02, TASK-04 |
| TASK-06: Unit testi in dokumentacija | _povezava_ | Uroš | 3 | TASK-01 do TASK-05 |

## Podrobnosti implementacije

### TASK-01: Model in API za poglavja
- Nova entiteta `Poglavje`: `id`, `album`, `nadrejeno` (neobvezno), `naslov`, `opis`, `datumOd`, `datumDo`, `vrstniRed`.
- `PoglavjeDao` in `PoglavjeController`: `GET` in `POST /albumi/{id}/poglavja`, `PUT` in `DELETE /albumi/{id}/poglavja/{poglavjeId}`.
- Preverjanje naslova, datumov, globine in pripadnosti nadrejenega poglavja istemu albumu.
- Dostop preverja obstoječi `Pravice.preveriUrejanjeAlbuma`.

### TASK-02: Postavitev slik po poglavjih
- `AlbumSlike` dobi neobvezno polje `poglavje`. Vrednost `null` pomeni »Uvod«, zato obstoječih podatkov ni treba seliti.
- `GET` in `PUT /albumi/{id}/slike` dobita parameter `poglavjeId`.
- `PUT` trenutno izbriše vse postavitve albuma (`deleteByAlbumId`). Brisati mora samo postavitve izbranega poglavja.
- Preverjanje, katere slike smejo ostati v albumu, še naprej upošteva celoten album.

### TASK-03: Vmesnik za poglavja in podpoglavja
- V `UrediAlbum.jsx` seznam poglavij z dodajanjem, urejanjem, razvrščanjem (gor/dol) in brisanjem s potrditvijo.
- Izbira poglavja zamenja platno. Ob neshranjenih spremembah vmesnik uporabnika opozori.

### TASK-04: Časovnica
- Nova komponenta `Casovnica.jsx` uporabi podatke iz `GET /albumi/{id}/poglavja` in jih razvrsti po `datumOd`.

### TASK-05: Javni ogled strukture
- `JavniAlbumiController`: `GET /javno/albumi/{id}/poglavja` in parameter `poglavjeId` za slike, samo za objavljene albume.
- `ObjavljenAlbum.jsx` prikaže poglavja in časovnico samo za branje.

### TASK-06: Unit testi in dokumentacija
- Testi za neveljaven naslov, datume, tretjo raven, tuj album in ohranitev postavitev drugih poglavij.
- Posodobitev `README.md`.
