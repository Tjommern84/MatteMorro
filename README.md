# MatteMorro 🧮

En matematikkapp for barn på 1.–7. trinn, bygget med Kotlin og Jetpack Compose.

---

## Bakgrunnen

Yngstemann slet med å pugge gangetabellen og synes det var kjedelig å øve. Jeg lagde derfor denne appen slik at han kunne trene på sin egen måte, i sitt eget tempo – med stjerner, poeng og en vanskelighetsgrad som tilpasser seg ham.

Det vi ikke hadde planlagt var at **Battle-modus** (⚔️ 2-spiller duell) skulle bli den aller største favoritten. To spillere på samme nettbrett, og første til 5 vunne runder vinner. Det ble fort heftig konkurranse rundt kjøkkenbordet – og plutselig var gangetabellen ikke kjedelig lenger.

---

## Om appen

MatteMorro er en frittstående Android-app som hjelper barneskolebarn å øve på matematikk gjennom ulike spillmoduser. All data lagres lokalt på enheten — appen krever ikke internett og sender ingenting til eksterne servere.

---

## Funksjoner

### Spillmoduser

| Modus | Beskrivelse |
|---|---|
| 📚 Klassisk | 10 oppgaver i eget tempo, med hint |
| ✖️ Gangetabell | Øv på én tabell om gangen, lås opp neste med alle riktige |
| ⚡ Lynrunde | 20 oppgaver på 60 sekunder, bonuspoeng for ubrukt tid |
| ❤️ Overlevelse | 3 liv, vanskelighetsgraden øker automatisk |
| ⏱️ Nedtelling | 10 sekunder per oppgave, 3 liv |
| 🎯 Feiltrening | Øv spesifikt på oppgaver du har svart feil på |
| ⚔️ 2-spiller duell | To spillere på samme nettbrett, første til 5 vunne runder |
| 🌟 Dagsutfordring | Én ny utfordring per dag, felles for alle profiler |
| 📖 Pensum | Strukturert gjennomgang av LK20-pensum, trinn 1–7 |

### Andre funksjoner

- **Flerspillerprofiler** — opp til flere brukere på én enhet, med egne poeng og fremgang
- **Adaptiv vanskelighetsgrad** — justeres automatisk basert på resultater
- **LK20-pensum** — 27 kapitler fordelt på 7 klassetrinn, med kompetansemål fra læreplanen
- **Daglige påminnelser** — lokal push-varsling kl. 17:00 (valgfritt)
- **Ingen reklame, ingen kjøp i appen**

---

## Teknisk

| Egenskap | Verdi |
|---|---|
| Platform | Android |
| Minimum SDK | API 26 (Android 8.0) |
| Target SDK | API 35 (Android 15) |
| Språk | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Datalagring | Android DataStore Preferences (lokalt) |
| Bakgrunnsoppgaver | WorkManager |
| Arkitektur | ViewModel + StateFlow |

---

## Personvern

MatteMorro samler ingen personopplysninger.

- Ingen internettilgang
- Ingen tredjeparts-SDK-er (ingen Firebase, ingen Google Analytics, ingen annonsenettverk)
- All brukerdata (navn, poeng, fremgang) lagres kun lokalt på enheten via Android DataStore
- Data slettes automatisk ved avinstallering, eller manuelt inne i appen
- Daglige varsler er lokalt planlagte — ingen data sendes eksternt

Appen følger prinsippet om «privacy by design» og er utformet i tråd med Datatilsynets retningslinjer for tjenester rettet mot barn (jf. MAT01-05 / GDPR artikkel 8).

Fullstendig personvernerklæring er tilgjengelig inne i appen under **Hjem → 🔒 Personvern**.

---

## Bygg

### Forutsetninger

- Android Studio Hedgehog eller nyere
- JDK 11

### Debug-bygg

```bash
./gradlew assembleDebug
```

### Release-bygg

Opprett `local.properties` i prosjektets rotmappe (denne filen skal **ikke** sjekkes inn i git):

```properties
storeFile=../mattemorro.jks
storePassword=ditt_passord
keyAlias=mattemorro
keyPassword=ditt_passord
```

Lag keystore (én gang):

```bash
keytool -genkey -v -keystore mattemorro.jks -alias mattemorro \
  -keyalg RSA -keysize 2048 -validity 10000
```

Bygg signert AAB for Play Store:

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

---

## Struktur

```
app/src/main/java/no/morromatte/app/
├── data/          # DataStore-repositories (score, brukere, pensum, osv.)
├── engine/        # Ren spillogikk (GameEngine, DifficultyCalculator)
├── model/         # Dataklasser (UserProfile, GameMode, Curriculum)
├── notification/  # WorkManager, NotificationHelper, BootReceiver
├── ui/
│   ├── screens/   # Alle Compose-skjermbilder
│   └── theme/     # Farger, typografi, tema
├── util/          # QuestionGenerator, SoundManager
├── viewmodel/     # GameViewModel, CurriculumViewModel, DuelViewModel
└── MainActivity.kt
```

---

## Lisens

Privat prosjekt. All rights reserved.
