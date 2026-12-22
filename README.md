# Docrat Group VW — Android Customer App

A native Android customer-facing mobile application built in **Kotlin** and **Jetpack Compose (Material 3)** for **Newcastle Volkswagen Motor Group** (covering Newcastle VW, Ermelo VW, Vryheid VW, and any additional active branches loaded dynamically from Firestore).

> **Scope:** This application is 100% customer-facing. It does not contain admin portals, staff authentication, or internal dashboards, and connects directly to production Firebase security rules.

---

## Features

- **Dynamic Branch Selector:** Switch between active dealership branches (`Newcastle VW`, `Ermelo VW`, `Vryheid VW`, and any newly added active branches) via the persistent header pill. Selection is persisted locally with Jetpack DataStore.
- **Home Hub:** Architectural hero banner, 4-tile quick action grid (Browse Stock, Book Test Drive, Book Service, 24/7 Roadside), Featured Master Group Stock carousel, Latest Specials preview, and active branch quick-contact card (one-tap Call, WhatsApp, and Google Maps directions).
- **Master Group Stock Showroom & Vehicle Detail:**
  - Live inventory search, category tabs (`All`, `New`, `Demo`, `MasterCars`, `Used`), body style chips (`Hatchbacks & Sedans`, `SUVs`, `Commercial`), home-branch filter, and sorting (Year, Price Low–High, Price High–Low, Lowest Mileage).
  - Vehicle Detail screen with swipeable photo gallery, full specification grid, home-branch badge, interactive **Finance & Balloon Payment Calculator** (deposit %, term 24–72 months, balloon %, interest rate %), and pre-filled actions (`Enquire About Vehicle`, `Book Test Drive`, `Apply for Finance`).
- **Specials, Events & Competitions:** Filterable promotions auto-scoped to `MASTER` + the selected dealership branch, with direct offer inquiry, event RSVP, and competition entry sheets.
- **Service & Parts + AI Licence Disc Scanner:**
  - Toggle between `Book a Service` and `Parts Inquiry`.
  - Capture a licence disc photo via Camera or select from Photo Picker, automatically compressed and sent to `POST /api/extract-licence-disc` to auto-fill Registration, VIN, Engine Number, Make, Model, Year, and Colour.
- **24/7 VW Alert Roadside:** Always-accessible emergency screen displaying national toll-free and cross-border VW Alert numbers alongside selected branch roadside, reception, WhatsApp, and map directions.
- **Spotter Program ("Refer & Earn"):** Referral submission flow capturing referrer and prospective buyer details (`leadType = "spotter"`).
- **Standalone Finance Calculator:** Interactive monthly instalment and balloon estimator with direct pre-approval lead submission.
- **News & Careers:**
  - Category-filterable news feed with full article reader.
  - Open vacancies filterable by branch, supporting both external apply links and in-app job applications with PDF/image uploads (CV/Resume, Qualification, ID Copy, Driver's Licence) via Storage Access Framework.
- **Branch Directory, Contact & POPIA Compliance:** Full branch hours and contact directory, FSP disclosure, Contact Us form, and mandatory POPIA consent across all customer submissions.
- **Customer Profile, My Garage & Loyalty Discounts (Guest or Google Sign-In):**
  - Browse and submit requests freely as a **Guest**, or sign in with **Google (Credential Manager)** to save your profile and vehicles.
  - Add, edit (including registration plate changes with automatic plate history), delete, and set a primary vehicle in **My Garage**, or save a car directly from a licence disc scan.
  - One-tap **"Choose from My Garage"** auto-fill inside Service & Parts bookings, plus loyalty tier tracking (`Member`, `Silver`, `Gold`, `Platinum`) where points are verified server-side.
  - Full POPIA controls including marketing opt-in toggle and **"Delete My Saved Data"**.

---

## Backend & API Configuration

### Firebase Firestore
- **Firebase Project ID:** `optimal-tributary-l4mm2`
- **Named Firestore Database ID:** `ai-studio-newcastlevolkswa-7e685877-dc66-4567-a29a-930dffb60f11`
- **Public Reads:** `groupSettings/main`, `dealerships`, `vehicles`, `promotions`, `news`, `careersJobs`
- **Public Writes:** `leads/{leadId}` (validated 11-key schema with `FieldValue.serverTimestamp()`), `jobApplications/{applicationId}`

### Web API Base URL (`https://vw-docrat.vercel.app`)
Relative media paths returned from Firestore (starting with `/`) are automatically resolved against `https://vw-docrat.vercel.app`.

- `POST /api/notify-lead` — Triggers email notification to the target dealership branch immediately after writing to `leads` or `jobApplications`.
- `POST /api/extract-licence-disc` — Extracts South African vehicle licence disc fields from compressed image bytes (`image/jpeg`, max 10 MB).
- `POST /api/upload-career-doc` — Uploads career application documents (`application/pdf`, `image/jpeg`, `image/png`, max 10 MB).

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3, adaptive `NavigationBar` / `NavigationRail`
- **Typography:** Bundled Google Fonts (`Plus Jakarta Sans`, `DM Sans`, `JetBrains Mono` with tabular numerals `tnum`)
- **State & Navigation:** `AndroidViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, Navigation Compose
- **Persistence & Media:** Jetpack DataStore Preferences, Coil Compose, Android Photo Picker, Storage Access Framework, `FileProvider`
- **Networking & Serialization:** OkHttp, Moshi

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   ├── AppConfig.kt              # Base URL, Firestore DB ID, ZAR/finance math, external intents
│   ├── BranchPreferences.kt      # DataStore persistence for active branch selection
│   ├── DealershipRepository.kt   # Live Firestore listeners & validated write/upload operations
│   ├── FirestoreModels.kt        # Domain models, LeadTypes, and DocumentSnapshot mappers
│   └── VwApiClient.kt            # OkHttp + Moshi client & EXIF-aware image compression
└── ui/
    ├── VwAppShell.kt             # Adaptive NavigationBar/Rail & NavHost routing
    ├── VwViewModel.kt            # Reactive UI state & async submission state
    ├── components/
    │   └── CommonComponents.kt   # TopBar, BranchSelectorSheet, LeadInquirySheet, POPIA dialogs
    ├── screens/
    │   ├── HomeScreen.kt
    │   ├── ShowroomScreen.kt
    │   ├── VehicleDetailScreen.kt
    │   ├── SpecialsScreen.kt
    │   ├── ServiceScreen.kt
    │   ├── MoreAndRoadsideScreens.kt
    │   ├── SpotterAndFinanceScreens.kt
    │   ├── NewsAndCareersScreens.kt
    │   └── ContactScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## Build & Test

- **Build Debug APK:**
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Unit Tests:**
  ```bash
  ./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest
  ```
