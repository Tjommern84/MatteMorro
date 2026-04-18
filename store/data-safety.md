# Google Play – Data Safety (Datasikkerhet)

Fyll inn slik i Play Console under "App content → Data safety":

---

## 1. Innsamler appen data fra brukerne?

**Nei** – Velg: "No, my app does not collect or share any user data with third parties"

> Begrunnelse: MatteMorro lagrer kun data lokalt på enheten via Android DataStore.
> Ingen data sendes til servere, og ingen tredjepartsbiblioteker brukes.

---

## 2. Deler appen data med tredjeparter?

**Nei**

---

## 3. Er appen kryptert under overføring?

**Ikke relevant** – ingen data overføres.

---

## 4. Kan brukere be om at data slettes?

**Ja** – Brukeren kan slette profilen sin direkte i appen, noe som fjerner alle lokalt lagrede data.

---

## 5. Er appen primært rettet mot barn?

**Ja** – Appen er designet for barn på 1.–7. trinn (ca. 6–13 år).

Velg i Play Console: "This app targets children (under 13) or a mixed audience"

---

## 6. Enkeltpunkter i Data Safety-skjemaet

| Spørsmål                                          | Svar |
|---------------------------------------------------|------|
| Samler appen personopplysninger?                  | Nei  |
| Samler appen lokasjonsdata?                       | Nei  |
| Samler appen personlig info (navn, e-post osv.)?  | Nei  |
| Samler appen finansiell info?                     | Nei  |
| Samler appen helseinfo?                           | Nei  |
| Samler appen meldinger/kommunikasjon?             | Nei  |
| Samler appen app-aktivitetsdata (analytics)?      | Nei  |
| Samler appen app-info og ytelse (crash logs)?     | Nei  |
| Samler appen enhets-ID-er?                        | Nei  |

---

## 7. Families Policy (Designed for Families)

For å søke om "Designed for Families"-programmet, bekreft:

- [x] Appen inneholder ikke reklame
- [x] Appen inneholder ikke kjøp i appen
- [x] Appen samler ikke persondata fra barn
- [x] Appen oppfyller Googles Families Policy
- [x] Appen er ikke avhengig av internettilkobling

---

## Oppsummering til revisor / Play Console

MatteMorro er en fullt offline norsk matteapp uten noen form for datainnsamling,
analyse, reklame eller tredjepartsbiblioteker. All brukerdata lagres utelukkende
lokalt på enheten via Android DataStore og slettes automatisk ved avinstallasjon.
Appen er utviklet med "privacy by design" som grunnprinsipp og er spesielt egnet
for barn på 1.–7. trinn.
