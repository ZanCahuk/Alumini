# Poročilo o testiranju zaledja

## 1. Uvod
V okviru naloge smo za zaledje aplikacije Alumini napisali unit teste z
ogrodjem JUnit 5 (pri nekaterih testih tudi z Mockito).

Zagon vseh testov: `.\mvnw.cmd test`
Zagon posameznega razreda: `.\mvnw.cmd test -Dtest=ImeRazredaTest`

Vsi testi so v mapi `src/test/java/com/example/alumini/`.

## 2. Člani skupine in odgovornosti

| Član | Testirani razred | Funkcionalnost | Št. testov |
|---|---|---|---|
| *Žiga Raus* | `JwtServiceTest` | Avtentikacija (JWT žetoni) | 5 |
| *Žan Čahuk* | `UrejanjeAlbumovTest`, `ObjavaAlbumovTest` | Urejanje albumov, objava albumov | 4 |
| *Uroš Kuhar* | _dopolniti_ | _dopolniti_ | _dopolniti_ |

## 3. Opis testov po članih

### 3.1 *Žiga Raus*: `JwtServiceTest`

**Testirani razred:** `JwtService` (avtentikacija).
Razred ustvarja podpisane JWT žetone ob prijavi in iz njih bere uporabniško
ime. Od njega je odvisen dostop do zaščitenih delov aplikacije.

**Lokacija:** `src/test/java/com/example/alumini/security/JwtServiceTest.java`
**Zagon:** `.\mvnw.cmd test -Dtest=JwtServiceTest`
**Uporabljene anotacije:** `@Test`, `@BeforeEach`, `@DisplayName`

Pred vsakim testom `@BeforeEach` ustvari nov `JwtService` z veljavnim ključem
(`VELJAVEN_KLJUC`) in veljavnostjo žetona 60 sekund. Za negativne scenarije
uporabljamo drug ključ (`FAKE_KLJUC`).

| # | Metoda | Vrsta | Kaj preverja | Zakaj je pomembno |
|---|---|---|---|---|
| 1 | `test1` | pozitiven | Iz ustvarjenega žetona dobimo isto uporabniško ime, kot smo ga vnesli. | Sistem mora pravilno prepoznati prijavljenega uporabnika. |
| 2 | `test2` | pozitiven | Žeton ima obliko JWT (glava.vsebina.podpis), tri dele, ločene s piko. | Žetoni morajo biti v standardni obliki. |
| 3 | `test3` | negativen | Naključen tekst vrže `JwtException`. | Popačeni vhodi morajo biti zavrnjeni. |
| 4 | `test4` | negativen | Žeton, podpisan z drugim ključem, je zavrnjen. | Varnostno kritično: preprečuje ponarejanje žetonov. |
| 5 | `test5` | negativen | Potekel žeton vrže `ExpiredJwtException`. | Potekli žetoni ne smejo dajati dostopa. |

**Rezultat zagona (9. 12. 2026):**

```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

**Analiza:** uspešnih 5 od 5 testov (100 %). S testi nismo odkrili nobene
napake v razredu `JwtService`, popravki kode niso bili potrebni. Testi
potrjujejo, da razred pravilno zavrača popačene, ponarejene in potekle žetone.

---
### 3.2 *Žan Čahuk*: `UrejanjeAlbumovTest` in `ObjavaAlbumovTest`

**Testirani razredi:** `AlbumiController` in `AlbumSlikeController` (urejanje
albumov) ter `JavniAlbumiController` (objava albumov).
Urejanje albuma shrani spremenjene podatke in postavitev slik na platnu.
Objavljen album (status `PUBLIC`) je javno viden vsem obiskovalcem.

**Lokacija:** `src/test/java/com/example/alumini/rest/`
**Zagon:** `.\mvnw.cmd test -Dtest=UrejanjeAlbumovTest,ObjavaAlbumovTest`
**Uporabljene anotacije:** `@Test`, `@BeforeEach`, `@DisplayName`,
`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`

Baza je nadomeščena z Mockito mocki, zato testi ne potrebujejo PostgreSQL.
Vsak test sledi vzorcu pripravi, izvedi, preveri.

| # | Razred in metoda | Vrsta | Kaj preverja | Zakaj je pomembno |
|---|---|---|---|---|
| 1 | `UrejanjeAlbumovTest.urejanjeObstojecegaAlbuma` | pozitiven | `PUT /albumi/{id}` shrani novo ime in opis, ID vzame iz poti (ne iz zahtevka), lastnik albuma ostane isti. | Urejanje ne sme zamenjati lastnika niti prepisati drugega albuma zaradi napačnega ID-ja v zahtevku. |
| 2 | `UrejanjeAlbumovTest.postavitevZaNeobstojecAlbum` | negativen | `PUT /albumi/{id}/slike` za neobstoječ album vrne 404, stara postavitev se ne izbriše in nič se ne shrani. | Napaka ne sme spremeniti podatkov. |
| 3 | `ObjavaAlbumovTest.ogledObjavljenegaAlbuma` | pozitiven | `GET /javno/albumi/{id}` vrne album s statusom `PUBLIC`. | Jedro objave: objavljen album mora biti viden vsem. |
| 4 | `ObjavaAlbumovTest.postavitevObjavljenegaAlbuma` | pozitiven | `GET /javno/albumi/{id}/slike` vrne slike s pravimi položaji, velikostmi in plastmi v pravem vrstnem redu. | Obiskovalec mora videti album tako, kot ga je uredil avtor. |

**Rezultat zagona (9. 12. 2026):**

```
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

**Analiza:** uspešnih 4 od 4 testov (100 %). S testi nismo odkrili nobene
napake, popravki kode niso bili potrebni. Testi uporabljajo mocke, zato ne
preverjajo prave baze, JPA poizvedb ali varnostne konfiguracije.

Opažanja pri pregledu kode (niso pokrita s testi in niso odpravljena):

1. `GET /albumi/{id}` uporablja `findById(id).get()`, zato neobstoječ album
   najverjetneje povzroči napako 500 namesto 404.
2. Urejanje, objava in shranjevanje postavitve albuma ne preverjajo prijave
   ali lastnika (`SecurityConfig` ima `anyRequest().permitAll()`).

---
### 3.3 *Uroš Kuhar*



## 4. Skupna analiza

- Žiga Raus: 5 testov, vsi uspešni.
- Žan Čahuk: 4 testi, vsi uspešni.
- Uroš Kuhar: _dopolniti_.

S testi, ki so jih napisali Žiga in Žan, nismo odkrili napak v kodi. Opažanji
iz razdelka 3.2 sta predlog za izboljšavo, ne napaka, ki bi jo odkril test.