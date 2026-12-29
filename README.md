# Serbian Plastics Exchange (Berza Plasticara Srbije) - Native Android & Zero-Bloat B2B PWA

Vertical B2B industrial marketplace engineered for polymer processors, recycling plants, raw-material suppliers, and plastics machinery dealers across Serbia and Southeastern Europe.

The repository unifies two complementary client surfaces backed by **Cloud Firestore**, **Firebase Storage**, and declarative document-level security rules:
1. A full **Native Android client** written in **Kotlin**, **Jetpack Compose**, and **Material 3** (`app/`).
2. A dependency-free **Zero-Bloat Progressive Web App (`< 55 KB` total payload)** engineered for instant loading on factory-floor phones and desktop browsers (`web/`).

---

## 1. Domain Problem & Architectural Choices

In the regional polymer manufacturing sector, trading virgin granules, post-industrial regranulates (`LDPE`, `HDPE`, `PP`, `PET`, `PVC`), masterbatches, and heavy processing equipment (single/twin-screw extruders, injection molding presses, granulators, chillers) traditionally happens across scattered phone calls and unindexed messaging groups.

Building a vertical exchange for factory owners and plant managers imposed specific technical constraints:

- **Instant Field Usability (`< 55 KB` Web Payload):** Plant managers frequently open shared listing links over weak mobile connections inside industrial zones. Instead of shipping a multi-megabyte SPA bundle, `web/index.html` implements a standalone, installable **Zero-Bloat PWA** with zero external UI framework overhead.
- **Client-Side Image Compression (`HTML5 Canvas`):** Machinery and material photos captured on modern smartphones average `4 MB to 9 MB`. Before uploading to storage, the client resizes and compresses images via an offscreen `Canvas` pipeline, cutting bandwidth and storage consumption by over 85%.
- **Frictionless B2B Closing:** Industrial buyers rarely use shopping-cart checkouts for multi-ton polymer batches. Both clients generate pre-formatted 1-click negotiation intents directly into **WhatsApp**, **Viber**, or direct **GSM phone calls** carrying the exact material grade, quantity, and listing ID.
- **Native Mobile Experience (`Jetpack Compose`):** Regular traders get a dedicated native Android application featuring real-time buyer-seller messaging, saved favorites, demand/forum boards, and seller rating histories.

---

## 2. System Architecture

```text
+----------------------------------+       +----------------------------------+
|      NATIVE ANDROID CLIENT       |       |      ZERO-BLOAT B2B WEB PWA      |
|  Kotlin + Jetpack Compose + M3   |       |  Vanilla ES2024 + HTML5 Canvas   |
|                                  |       |  Payload Budget: < 55 KB         |
|  - Listing Feed & Polymer Filter |       |  - Instant Category Filtering    |
|  - In-App Buyer/Seller Chat      |       |  - Client Canvas Photo Downscale |
|  - Demand Forum & User Reviews   |       |  - 1-Click WhatsApp/Viber/Call   |
|  - Favorites & Profile Manager   |       |  - Installable Service/Manifest  |
+----------------+-----------------+       +-----------------+----------------+
                 |                                           |
                 |  Firebase Android SDK                     |  REST / Web SDK
                 +---------------------+---------------------+
                                       |
                                       v
                 +-------------------------------------------+
                 |     FIREBASE BACKEND & SECURITY LAYER     |
                 |                                           |
                 |  - Authentication (Verified B2B Accounts) |
                 |  - Cloud Firestore (Listings, Forum, DM)  |
                 |  - firestore.rules (RBAC & Field Checks)  |
                 |  - Cloud Storage (Compressed Media)       |
                 +-------------------------------------------+
```

---

## 3. Repository Layout

```text
berza-plasticara-srbije/
|-- README.md                                              # Architecture & build documentation
|-- build.gradle.kts                                       # Root Gradle build configuration
|-- settings.gradle.kts                                    # Module & repository definitions
|-- gradle.properties                                      # JVM & AndroidX build flags
|-- firebase.json                                          # Hosting & Firestore rules target config
|-- firestore.rules                                        # Document-level authorization & validation rules
|-- web/
|   |-- index.html                                         # Zero-Bloat B2B PWA (< 55 KB single-file app)
|   `-- manifest.json                                      # Web App Manifest for homescreen installation
`-- app/
    |-- build.gradle.kts                                   # Android app module dependencies (Compose, Hilt, Firebase)
    |-- proguard-rules.pro                                 # R8 / ProGuard shrinking & obfuscation rules
    `-- src/
        |-- main/
        |   |-- AndroidManifest.xml                        # App permissions, intents & activity declarations
        |   |-- java/com/berzaplasticara/srbije/
        |   |   |-- MainActivity.kt                        # Compose host activity & navigation root
        |   |   |-- data/
        |   |   |   |-- model/
        |   |   |   |   |-- Oglas.kt                       # Polymer / machinery listing data model
        |   |   |   |   |-- User.kt                        # Company / trader profile model
        |   |   |   |   |-- Message.kt                     # Direct B2B chat message entity
        |   |   |   |   |-- ForumPost.kt                   # Material demand & industry forum entity
        |   |   |   |   `-- Review.kt                      # Counterparty trade rating model
        |   |   |   `-- repository/
        |   |   |       |-- AuthRepository.kt              # Session lifecycle & account management
        |   |   |       |-- OglasiRepository.kt            # Listing CRUD, category queries & media upload
        |   |   |       |-- ChatRepository.kt              # Real-time buyer-seller thread synchronization
        |   |   |       |-- ForumRepository.kt             # Demand board & technical discussion queries
        |   |   |       `-- FavoritesRepository.kt         # Bookmarked listings persistence
        |   |   `-- ui/
        |   |       `-- theme/                             # Material 3 color tokens & typography
        |   `-- res/                                       # Vector drawables, adaptive icons & string tables
        |-- test/                                          # JVM unit test suite
        `-- androidTest/                                   # Instrumented Android test suite
```

---

## 4. Security & Credential Hygiene

- **No Tracked Service Credentials:** `app/google-services.json`, `local.properties`, and `.firebaserc` are excluded via `.gitignore`. The web client (`web/index.html`) uses a `YOUR_FIREBASE_WEB_API_KEY` placeholder so forks and public clones remain completely decoupled from production project identifiers.
- **Declarative Firestore Rules (`firestore.rules`):** Enforces authenticated authorship checks (`request.auth.uid == resource.data.ownerId`) on listing updates/deletions, restricts chat thread reads strictly to conversation participants, and validates required schema fields on writes.

---

## 5. Local Build & Verification Instructions

### Prerequisites

- **JDK 17**
- **Android SDK** (`compileSdk 34+`)
- A Firebase test project with **Authentication**, **Cloud Firestore**, and **Storage** enabled

### Building the Native Android Client

1. Clone the repository:
   ```bash
   git clone https://github.com/MrHouse111/berza-plasticara-srbije.git
   cd berza-plasticara-srbije
   ```
2. Download `google-services.json` from your Firebase Console for package `com.berzaplasticara.srbije` and place it at `app/google-services.json`.
3. Run a single-shot Gradle debug build (using `--no-daemon` to conserve workstation RAM):
   ```bash
   ./gradlew assembleDebug --no-daemon
   ```

### Running the Zero-Bloat Web PWA

1. Open `web/index.html` and replace `YOUR_FIREBASE_WEB_API_KEY` (and accompanying Firebase config fields) with your test project's public web configuration.
2. Serve `web/` with any static HTTP server or deploy via Firebase CLI:
   ```bash
   npx firebase-tools deploy --only hosting,firestore:rules --non-interactive
   ```

---

## Author

**Dusan Balesevic**  
AI & Security Systems Engineer | Former Head of Polymer Extrusion Production  
Developer & Security Handle: `Mark House` / `@MrHouse111`  
- Portfolio: [https://dusan-balesevic.vercel.app](https://dusan-balesevic.vercel.app)  
- Contact: [dusanbalesevic7@gmail.com](mailto:dusanbalesevic7@gmail.com)
