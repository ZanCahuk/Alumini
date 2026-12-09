
# Uporabniške zgodbe (User Stories)

## US-01 – Ustvarjanje in urejanje albumov

- **ID:** US-01
- **Odgovorni član:** Žan
- **Vloga:** Registriran uporabnik

### Uporabniška zgodba

Kot registriran uporabnik želim ustvarjati albume in vanje dodajati ter urejati slike, da lahko svoje slike organiziram in jih prilagodim po svojih željah.

---

## Sprejemni kriteriji (Acceptance Criteria)

### AC-01: Ustvarjanje albuma

- **Given:** Uporabnik je prijavljen v sistem.
- **When:** Uporabnik izbere možnost za ustvarjanje albuma in vnese njegovo ime.
- **Then:** Sistem ustvari nov album z izbranim imenom in ga prikaže na seznamu albumov.

### AC-02: Neveljavno ime albuma

- **Given:** Uporabnik je na obrazcu za ustvarjanje albuma.
- **When:** Uporabnik poskuša ustvariti album brez imena.
- **Then:** Sistem albuma ne ustvari in uporabniku prikaže obvestilo, da mora vnesti ime.

### AC-03: Dodajanje slik v album

- **Given:** Uporabnik ima ustvarjen album.
- **When:** Uporabnik izbere eno ali več slik za dodajanje v album.
- **Then:** Sistem doda izbrane slike v album in jih prikaže v njegovem delovnem prostoru.

### AC-04: Premikanje slik

- **Given:** Uporabnik ima odprt album, ki vsebuje vsaj eno sliko.
- **When:** Uporabnik premakne sliko na drugo mesto v albumu.
- **Then:** Slika se prikaže na novi izbrani lokaciji.

### AC-05: Spreminjanje velikosti slik

- **Given:** Uporabnik ima odprt album z vsaj eno sliko.
- **When:** Uporabnik spremeni velikost izbrane slike.
- **Then:** Sistem prikaže sliko v novi velikosti, ne da bi spremenil njeno vsebino.

### AC-06: Shranjevanje sprememb

- **Given:** Uporabnik je v albumu premaknil ali spremenil velikost ene ali več slik.
- **When:** Uporabnik shrani spremembe in ponovno odpre album.
- **Then:** Sistem prikaže slike na zadnjih shranjenih lokacijah in v zadnjih shranjenih velikostih.

---

## Podrobnosti implementacije

### Ustvarjanje albumov

- Uporabnik bo lahko ustvaril nov album z vnosom imena.
- Vsak album bo imel svoje ime in seznam slik.
- Ustvarjeni albumi bodo prikazani v seznamu albumov.

### Dodajanje slik

- Uporabnik bo lahko v album dodal eno ali več slik.
- Slike bodo prikazane v delovnem prostoru albuma.
- Vsaka slika bo predstavljena kot samostojen element, ki ga je mogoče urejati.

### Urejanje slik

- Slike bo mogoče premikati po delovnem prostoru z uporabo funkcije drag-and-drop.
- Velikost slik bo mogoče spreminjati z vlečenjem robov oziroma vogalov slike.
- Pri spreminjanju velikosti se bo ohranilo razmerje stranic slike.
- Slike se bodo lahko med seboj prekrivale.

### Shranjevanje

- Položaj in velikost vsake slike se bosta shranila.
- Ob ponovnem odprtju albuma se bo obnovila zadnja shranjena postavitev.

---

#### (Sub-issues)

### TASK-01 – Ustvarjanje albumov

**Odgovorni član:** Žan

- Implementacija ustvarjanja novega albuma.
- Vnos in preverjanje imena albuma.
- Prikaz ustvarjenih albumov.

### TASK-02 – Dodajanje slik v albume

**Odgovorni član:** Žan

- Omogočiti izbiro in dodajanje slik.
- Prikaz slik v delovnem prostoru albuma.
- Povezovanje slik z ustreznim albumom.

### TASK-03 – Premikanje in spreminjanje velikosti slik

**Odgovorni član:** Žan

- Implementacija premikanja slik z drag-and-drop.
- Omogočiti spreminjanje velikosti slik.
- Ohraniti razmerje stranic pri spreminjanju velikosti.

### TASK-04 – Shranjevanje postavitve albuma

**Odgovorni član:** Žan

- Shranjevanje položaja in velikosti slik.
- Obnovitev postavitve ob ponovnem odprtju albuma.


# US-02


## Uporabniška zgodba

Kot uporabnik želim na domači strani videti svoje naložene slike in z njimi upravljati (naložiti novo, urediti ime, izbrisati), da imam vse svoje slike na enem mestu in jih lahko uporabim v albumih.

## Sprejemni kriteriji

### AC-01: Prikaz slik

- **Given:** V sistemu je naloženih 8 slik.
- **When:** Uporabnik odpre domačo stran.
- **Then:** Sistem prikaže 6 slik v obliki kartic z miniaturo, imenom, velikostjo in tipom, pod seznamom pa strani 1 in 2 za pregledovanje.

### AC-02: Iskanje slik

- **Given:** Uporabnik je na domači strani in v sistemu so slike z različnimi imeni.
- **When:** Uporabnik v iskalno polje vpiše del imena ali tipa slike.
- **Then:** Sistem prikaže samo slike, katerih ime ali tip vsebuje vpisani niz, neodvisno od velikosti črk.

### AC-03: Ni zadetkov

- **Given:** Uporabnik je na domači strani.
- **When:** Uporabnik vpiše niz, ki ga ne vsebuje nobena slika, ali v sistemu ni nobene slike.
- **Then:** Sistem prikaže sporočilo »Ni najdenih slik« namesto seznama.

### AC-04: Strežnik ni dosegljiv

- **Given:** Strežnik ni dosegljiv.
- **When:** Uporabnik odpre domačo stran.
- **Then:** Sistem prikaže sporočilo »Slik ni bilo mogoče naložiti« in ne prikaže praznega seznama brez pojasnila.

## Podrobnosti implementacije

### Prikaz slik

- Domača stran (`/` in `/slike`) prikaže slike v mreži kartic v enakem slogu kot seznam albumov (isti CSS razredi iz `Albumi.css`).
- Naslovnica kartice je slika, ki jo vrne `GET /slike/prejmi/{id}`.
- Klik na kartico odpre sliko v povečavi, meni s tremi pikami ponuja Odpri, Uredi in Izbriši.

### Iskanje in paginacija

- `GET /slike/iskanje?q=&page=&size=` vrne stran zadetkov, velikost strani je 6.
- Iskanje poteka po polju `name` ali `type` brez upoštevanja velikosti črk (`SlikeDao.findByNameContainingIgnoreCaseOrTypeContainingIgnoreCase`).

### Podatkovni model

- Entiteta `Slike`: `id`, `name`, `type`, `size`, `datumNalaganja`, `podatkiSlike`.
- Polje `podatkiSlike` je `byte[]` (v PostgreSQL `bytea`) z `@JsonIgnore`, zato se ne vrača v seznamih.
- Podatki se hranijo v PostgreSQL v Dockerju.

## Naloge

- TASK-01: Nalaganje slike
- TASK-02: Urejanje slike
- TASK-03: Brisanje slike


| Polje | Vrednost |
|---|---|
| ID | US-02 |
| Odgovorni član | Žiga |
| Vloga | Uporabnik |

# US-03 – Registracija uporabnika

| Atribut | Vrednost |
| :--- | :--- |
| **ID** | US-03 |
| **Odgovorni član** | Žiga |
| **Vloga** | Neregistriran uporabnik (Gost) |

### Uporabniška zgodba
Kot neregistriran uporabnik se želim registrirati v sistem z uporabniškim imenom, e-poštnim naslovom in geslom, da si ustvarim uporabniški račun in pridobim takojšen dostop do aplikacije.

### Sprejemni kriteriji (Acceptance Criteria)

* **AC-01: Uspešna registracija**
  * **Given:** Uporabnik je na registracijskem obrazcu (`Register.jsx` ali preklop *"Registracija"* v `Login.jsx`) in vnese veljavne, še nezasedene podatke (uporabniško ime 3–30 znakov, veljaven e-poštni naslov, geslo 6–100 znakov).
  * **When:** Uporabnik potrdi registracijo (`POST /api/auth/register`).
  * **Then:** Zaledni sistem ustvari uporabnika v tabeli `users`, geslo šifrira z algoritmom BCrypt, zapiše `casKreiranja` ter vrne status `201 Created` z žetonom JWT in podatki `UserDto`. Frontend shrani `token` v `localStorage`, posodobi `AuthContext` in uporabnika preusmeri v aplikacijo (`/profil` oziroma `/slike`).

* **AC-02: Zasedeno uporabniško ime ali e-poštni naslov**
  * **Given:** Uporabnik vnese uporabniško ime ali e-pošto, ki že obstaja v bazi (`existsByUsername` ali `existsByEmail` vrne `true`).
  * **When:** Uporabnik potrdi registracijo.
  * **Then:** Zaledni sistem vrne status `409 Conflict`, čelni del pa prikaže sporočilo o napaki (*"Uporabniško ime je že zasedeno"* ali *"E-pošta je že registrirana"*).

* **AC-03: Neveljaven format vhodnih podatkov**
  * **Given:** Uporabnik izpolnjuje registracijski obrazec.
  * **When:** Uporabnik pusti obvezna polja prazna ali krši omejitve (`@Size`, `@Email`, `@NotBlank`).
  * **Then:** Sistem zavrne zahtevek (`400 Bad Request`) in uporabniku prikaže opozorilo *"Registracija ni uspela (preveri vnos)"*.

### Podrobnosti implementacije
* **Backend (`AuthController`, `User`, `UserDao`, `RegisterRequest`):** Javna končna točka `POST /api/auth/register` preveri unikatnost uporabniškega imena in e-pošte, šifrira geslo z `BCryptPasswordEncoder` in prek `JwtService` ustvari JWT žeton.
* **Frontend (`Register.jsx`, `Login.jsx`, `AuthContext.jsx`):** Funkcija `register(username, email, password)` iz `AuthContext` pošlje zahtevek na `/api/auth/register`, shrani prejeti JWT žeton v `localStorage` in nastavi prijavljenega uporabnika. Na voljo sta samostojna komponenta `Register.jsx` in preklopni način v `Login.jsx`.

### Podnaloge (Sub-issues)

| ID | Naziv podnaloge | Odgovorni član | Opis |
| :--- | :--- | :--- | :--- |
| **TASK-01** | Podatkovni sloj in validacijski DTO-ji | Žiga | Implementacija entitete `User`, vmesnika `UserDao` ter razredov `RegisterRequest`, `UserDto` in `AuthResponse`. |
| **TASK-02** | Registracijska API pot in varnost | Žiga | Implementacija `POST /api/auth/register` v `AuthController`, BCrypt kodiranje gesel in generiranje JWT žetona v `JwtService`. |
| **TASK-03** | Obrazci za registracijo | Žiga | Implementacija funkcije `register` v `AuthContext.jsx` ter obrazcev `Register.jsx` in `Login.jsx` s prikazom validacijskih napak. |

---

# US-04 – Prijava uporabnika

| Atribut | Vrednost |
| :--- | :--- |
| **ID** | US-04 |
| **Odgovorni član** | Žiga |
| **Vloga** | Registriran uporabnik |

### Uporabniška zgodba
Kot registriran uporabnik se želim prijaviti v sistem s svojim uporabniškim imenom in geslom, da lahko dostopam do svojega profila in vsebin aplikacije.

### Sprejemni kriteriji (Acceptance Criteria)

* **AC-01: Uspešna prijava**
  * **Given:** Uporabnik ima registriran račun in se nahaja na strani `/prijava`.
  * **When:** Uporabnik vnese pravilno uporabniško ime in geslo ter potrdi obrazec (`POST /api/auth/login`).
  * **Then:** Zaledni sistem preveri geslo (`passwordEncoder.matches`), vrne `200 OK` z žetonom JWT in `UserDto`. Frontend shrani `token` v `localStorage`, nastavi stanje `user` in uporabnika preusmeri na `/slike`, v zgornji vrstici (`AuthTopbar`) pa se namesto gumba *"Prijava"* prikaže gumb z uporabniškim imenom.

* **AC-02: Napačno uporabniško ime ali geslo**
  * **Given:** Uporabnik je na prijavnem obrazcu.
  * **When:** Uporabnik vnese neobstoječe uporabniško ime ali napačno geslo.
  * **Then:** Zaledni sistem vrne `401 Unauthorized`, čelni del pa prikaže rdeče obvestilo `Alert` (*"Napačno uporabniško ime ali geslo"* oziroma *"Prijava ni uspela"*).

* **AC-03: Prazna prijavna polja**
  * **Given:** Uporabnik je na prijavnem obrazcu.
  * **When:** Uporabnik poskuša oddati prazen obrazec.
  * **Then:** Atribut `required` na poljih in anotacija `@NotBlank` preprečita oddajo brez vnesenih podatkov.

### Podrobnosti implementacije
* **Backend (`AuthController`, `SecurityConfig`, `JwtService`):** Brezstanjska (`STATELESS`) avtentikacija na poti `POST /api/auth/login` preveri geslo z BCrypt in izda JWT žeton.
* **Frontend (`AuthContext.jsx`, `Login.jsx`, `AuthButton.jsx`):** `AuthProvider` hrani stanje `user` in `loading`. Komponenta `AuthButton` v zgornji navigaciji (`AuthTopbar`) dinamično preklaplja med povezavo na `/prijava` in povezavo na `/profil` z ikono `PersonOutlineIcon` ter imenom prijavljenega uporabnika.

### Podnaloge (Sub-issues)

| ID | Naziv podnaloge | Odgovorni član | Opis |
| :--- | :--- | :--- | :--- |
| **TASK-01** | Zaledna avtentikacija in JWT filter | Žiga | Implementacija `POST /api/auth/login`, `SecurityConfig`, `JwtService` in `JwtAuthFilter`. |
| **TASK-02** | Prijavni vmesnik in `AuthContext` | Žiga | Izdelava `AuthProvider`, komponente `Login.jsx` in dinamičnega gumba `AuthButton.jsx` v `AuthTopbar.jsx`. |

---

# US-05 – Ogled uporabniškega profila in odjava

| Atribut | Vrednost |
| :--- | :--- |
| **ID** | US-05 |
| **Odgovorni član** | Žiga |
| **Vloga** | Registriran uporabnik |

### Uporabniška zgodba
Kot prijavljen uporabnik želim pregledati svoj uporabniški profil in imeti možnost odjave, da imam vpogled v svoje osnovne podatke o računu ter nadzor nad svojo sejo.

### Sprejemni kriteriji (Acceptance Criteria)

* **AC-01: Prikaz podatkov profila in ohranitev seje**
  * **Given:** Uporabnik je prijavljen in ima v `localStorage` shranjen veljaven JWT žeton.
  * **When:** Uporabnik odpre stran `/profil` ali osveži spletno stran.
  * **Then:** `AuthProvider` ob zagonu pokliče `GET /api/auth/me` z glavo `Authorization: Bearer <token>`, `JwtAuthFilter` potrdi žeton, komponenta `Profile.jsx` pa prikaže uporabniško ime (`user.username`), e-pošto (`user.email`) ter datum registracije (`user.casKreiranja`), oblikovan v slovenskem formatu (`sl-SI`).

* **AC-02: Dostop neprijavljenega uporabnika**
  * **Given:** Uporabnik ni prijavljen (`user` je `null`) ali je njegov žeton v `localStorage` potekel/neveljaven (`401 Unauthorized`).
  * **When:** Uporabnik poskuša odpreti `/profil`.
  * **Then:** Frontend odstrani neveljaven `token` iz `localStorage`, komponenta `Profile.jsx` pa uporabnika prek `<Navigate to="/prijava" replace />` samodejno preusmeri na prijavno stran.

* **AC-03: Odjava uporabnika**
  * **Given:** Uporabnik se nahaja na strani svojega profila (`/profil`).
  * **When:** Uporabnik klikne rdeči gumb *"Odjava"* (`LogoutIcon`).
  * **Then:** Funkcija `logout()` izbriše `token` iz `localStorage` in nastavi `user` na `null`, kar samodejno sproži preusmeritev na `/prijava`.

### Podrobnosti implementacije
* **Backend (`AuthController`, `JwtAuthFilter`, `SecurityConfig`):** Zaščitena pot `GET /api/auth/me` (`.authenticated()`) uporablja `JwtAuthFilter` za branje glave `Authorization: Bearer ` in vrača izključno varen objekt `UserDto` brez gesla.
* **Frontend (`AuthContext.jsx` & `Profile.jsx`):** `useEffect` v `AuthProvider` ob vsakem nalaganju aplikacije sinhronizira stanje uporabnika prek `/api/auth/me`. Komponenta `Profile.jsx` počaka na konec nalaganja (`if (loading) return null`), preusmeri neprijavljene uporabnike (`Navigate`), izpiše podatke računa in omogoča odjavo prek `logout()`.

### Podnaloge (Sub-issues)

| ID | Naziv podnaloge | Odgovorni član | Opis |
| :--- | :--- | :--- | :--- |
| **TASK-01** | Zaščitena končna točka `/api/auth/me` | Žiga | Implementacija metode `me` v `AuthController`, zaščita poti v `SecurityConfig` in preslikava `User` -> `UserDto`. |
| **TASK-02** | Stran profila, ohranitev seje in odjava | Žiga | Implementacija `useEffect` preverjanja seje in `logout()` v `AuthContext.jsx` ter izdelava komponente `Profile.jsx` z zaščito poti (`Navigate`). |


# US-06 – Objava albuma

| Atribut | Vrednost |
| :--- | :--- |
| **ID** | US-06 |
| **Odgovorni član** | Žan |
| **Vloga** | Uporabnik (lastnik albuma); javni ogled: kdorkoli, tudi gost |
| **Povezani primeri uporabe** | PU10 Objava albuma, PU11 Feed, PU12 Iskanje albuma, PU13 Ogled albuma |

### Uporabniška zgodba
Kot uporabnik želim svoj album objaviti (in objavo preklicati), da ga lahko vidijo tudi drugi v zavihku »Objavljeni«, album, ki ga ne objavim, pa ostane zaseben.

### Sprejemni kriteriji (Acceptance Criteria)

* **AC-01: Uspešna objava albuma**
  * **Given:** Uporabnik ima odprt zaseben album (status `PRIVATE`, oznaka »Zaseben«).
  * **When:** Uporabnik klikne »Objavi« in v pogovornem oknu potrdi objavo.
  * **Then:** Frontend pošlje `PUT /albumi/{id}` s statusom `PUBLIC`, album dobi oznako »Objavljen« in gumb »Prekliči objavo«, prikaže se povezava na javni ogled, album pa se pojavi na seznamu `/objavljeni`.

* **AC-02: Uporabnik objavo prekliče v pogovornem oknu**
  * **Given:** Uporabnik je kliknil »Objavi« na zasebnem albumu in se prikaže potrditev »Album bo viden vsem v zavihku »Objavljeni«, tudi neprijavljenim. Ga objavim?«.
  * **When:** Uporabnik potrditev zavrne.
  * **Then:** Zahtevek ni poslan, album ostane `PRIVATE` in se ne pojavi v zavihku »Objavljeni«.

* **AC-03: Napaka pri objavi (strežnik ni dosegljiv)**
  * **Given:** Uporabnik je potrdil objavo, strežnik pa ni dosegljiv ali vrne napako.
  * **When:** Zahtevek `PUT /albumi/{id}` ne uspe.
  * **Then:** Frontend prikaže sporočilo »Stanja objave ni bilo mogoče spremeniti.«, album v vmesniku ostane zaseben.

* **AC-04: Preklic objave**
  * **Given:** Uporabnik ima objavljen album (status `PUBLIC`).
  * **When:** Uporabnik klikne »Prekliči objavo« (ali v meniju »Naredi zasebnega«).
  * **Then:** Status albuma postane `PRIVATE`, album izgine iz zavihka »Objavljeni«, `GET /javno/albumi/{id}` pa zanj vrne `404 Not Found`.

* **AC-05: Javni ogled objavljenega in zasebnega albuma**
  * **Given:** Obiskovalec (tudi neprijavljen) obstaja in v sistemu je objavljen album A ter zaseben album B.
  * **When:** Obiskovalec odpre `/objavljeni/{id}` za album A, nato za album B (ali za neobstoječ id).
  * **Then:** Za A prikaže ime, opis, oznako »Objavljen« in postavitev slik samo za branje (`GET /javno/albumi/{id}` in `/{id}/slike` vrneta `200 OK`). Za B in neobstoječ id vrne `404 Not Found`, vmesnik pa prikaže »Album ni na voljo«, tako da se obstoj zasebnega albuma ne razkrije.

* **AC-06: Iskanje po objavljenih albumih**
  * **Given:** Obiskovalec je na zavihku »Objavljeni« in obstaja več kot 6 objavljenih albumov.
  * **When:** Obiskovalec vpiše del imena ali opisa albuma (`GET /javno/albumi?q=...&page=0&size=6`).
  * **Then:** Prikazani so samo objavljeni albumi, katerih ime ali opis vsebuje niz (neodvisno od velikosti črk), največ 6 na stran, najnovejši prvi. Če ni zadetka, se prikaže »Ni najdenih albumov«, če sploh ni objavljenih albumov, pa »Še ni objavljenih albumov«.

### Podrobnosti implementacije
* **Backend (`JavniAlbumiController`, `AlbumiDao`, `Albumi`):** Status albuma je niz `PUBLIC` ali `PRIVATE`. Javni del (`/javno/albumi`, `/{id}`, `/{id}/slike`) vrača samo albume s statusom `PUBLIC`, ostale obravnava kot neobstoječe (`404`). Iskanje poteka z `AlbumiDao.iskanjeObjavljenih`. `SecurityConfig` dovoli `GET /javno/**` brez prijave.
* **Frontend (`Albumi.jsx`, `Objavljeni.jsx`, `ObjavljenAlbum.jsx`):** Gumb »Objavi« / »Prekliči objavo« (`preklopiObjavo`) pošlje `PUT /albumi/{id}` z novim statusom. `Objavljeni.jsx` prikaže mrežo kartic z iskanjem in paginacijo, `ObjavljenAlbum.jsx` pa javni ogled samo za branje.

### Podnaloge (Sub-issues)

| ID | Naziv podnaloge | Odgovorni član | Opis |
| :--- | :--- | :--- | :--- |
| **TASK-01** | Javni API za objavljene albume | Žan | `JavniAlbumiController` (`/javno/albumi`), iskanje `iskanjeObjavljenih` v `AlbumiDao`, `404` za zasebne albume. |
| **TASK-02** | Gumb za objavo in preklic objave | Žan | `preklopiObjavo` v `Albumi.jsx` s potrditvenim oknom, oznaka »Objavljen« / »Zaseben«, sporočilo ob napaki. |
| **TASK-03** | Zavihek »Objavljeni« in javni ogled | Žan | `Objavljeni.jsx` (iskanje, paginacija, prazna stanja) in `ObjavljenAlbum.jsx` (ogled samo za branje). |