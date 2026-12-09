# Poročilo o testiranju zaledja

## 1. Uvod
V okviru naloge smo za zaledje aplikacije Alumini napisali unit teste z
ogrodjem JUnit 5.

Zagon vseh testov: `.\mvnw.cmd test`
Zagon posameznega razreda: `.\mvnw.cmd test -Dtest=ImeRazredaTest`

Vsi testi so v mapi `src/test/java/com/example/alumini/`.

## 2. Člani skupine in odgovornosti

| Član | Testirani razred | Funkcionalnost | Št. testov |
|---|---|---|---|
| *Žiga Raus* | `JwtServiceTest` | Avtentikacija (JWT žetoni) | 5 |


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
### 3.2 Žan

### 3.3 Uroš

## 4. Skupna analiza

vse dela ez
