# Publiser personvernerklæring via GitHub Pages

Slik får du en gratis offentlig URL til `privacy-policy.html`:

## Steg 1 – Opprett et nytt repo på GitHub

1. Gå til https://github.com/new
2. Gi det et navn, f.eks. `mattemorro-privacy`
3. Sett det til **Public**
4. Klikk "Create repository"

## Steg 2 – Last opp privacy-policy.html

```bash
# I dette repoet:
cd mattemorro-privacy
cp /sti/til/MatteMorro/store/privacy-policy.html index.html
git add index.html
git commit -m "Add privacy policy"
git push
```

(Husk å gi filen navnet `index.html` i repoet, ikke `privacy-policy.html`)

## Steg 3 – Aktiver GitHub Pages

1. Gå til repoet på GitHub
2. Settings → Pages
3. Under "Source": velg `Deploy from a branch`
4. Branch: `main` / `(root)`
5. Klikk Save

## Steg 4 – Din URL

Etter noen minutter er personvernerklæringen tilgjengelig på:

```
https://[ditt-brukernavn].github.io/mattemorro-privacy/
```

Lim inn denne URL-en i:
- Google Play Console → App content → Privacy policy
- App-butikk-oppføringen

---

## Alternativ: Bruk GitHub Gist

Hvis du ikke vil opprette et eget repo, kan du:
1. Gå til https://gist.github.com
2. Lim inn innholdet fra `privacy-policy.html`
3. Gi filen navn `index.html`
4. Opprett "Public gist"
5. URL-en til raw-filen kan brukes direkte
