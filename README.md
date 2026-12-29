# Berza Plastičara Srbije - Native Android & Zero-Bloat B2B PWA

Specijalizovana B2B digitalna berza sirovina (HDPE, LDPE, PP, PET regranulata, aditiva) i industrijskih mašina (ekstruderi, mlinovi, brizgaljke, hidraulične prese) za sektor prerade polimera u Srbiji i regionu.

Arhitektura spaja **Native Android aplikaciju (Kotlin + Jetpack Compose)** i izuzetno lagan **Zero-Bloat PWA veb portal (`< 55 KB`)** namenjen trenutnom radu na terenu i u proizvodnim pogonima.

---

## Arhitektura Sistema

1. **Native Android Klijent (`app/src/main/java/com/berzaplasticara/srbije`)**
   - Izgrađen u **Kotlinu** uz **Jetpack Compose**, **Material 3**, **Kotlin Coroutines** i **Hilt** injekciju zavisnosti.
   - Kategorizovan pregled industrijskih oglasa za sirovine i mašine, objava ponude/potražnje sa fotografijama i direktna komunikacija kupca i proizvođača.
2. **Zero-Bloat PWA Veb Portal (`web/`)**
   - Jednodatotečna progresivna veb aplikacija ispod `55 KB` bez teških eksternih JS paketa.
   - Klijentska kompresija fotografija preko HTML5 `Canvas` API-ja pre slanja na skladište radi uštede protoka.
   - Direktan B2B kontakt jednim dodirom (WhatsApp, Viber ili telefonski poziv) sa unapred popunjenim kontekstom oglasa.
3. **Bezbednosni Sloj (`firestore.rules`)**
   - Deklarativna kontrola pristupa nad dokumentima oglasa, korisničkim profilima i konverzacijama u Cloud Firestore bazi.

## Konfiguracija za Lokalni Build

1. Postavite sopstveni `google-services.json` u `app/google-services.json` za Android build.
2. U `web/index.html` unesite javne Firebase Web parametre vašeg testnog projekta (`YOUR_FIREBASE_WEB_API_KEY`).
3. Pokrenite Android build iz komandne linije:
   ```bash
   ./gradlew assembleDebug --no-daemon
   ```

## Autor
**Dušan Balešević** (GitHub handle: `Mark House` / `@MrHouse111`)
- Portfolio: https://dusan-balesevic.vercel.app