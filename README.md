# 🌸 Matru-Sneh Health (માતૃ-સ્નેહ હેલ્થ)

### *Rural Maternal Health Tracking App – 100% Offline-First, Private & Zero-Firebase*

**Matru-Sneh Health** is a modern, lightweight, and offline-first Android application designed specifically to empower expectant mothers in rural and underserved areas. In regions where access to stable internet is limited and physical maternal health tracking cards are frequently lost or damaged, **Matru-Sneh Health** provides a secure, digital, and premium tracking solution that operates fully offline on the user's phone.

Developed in **Kotlin** with a highly responsive **Jetpack Compose** UI, this application follows the clean **MVVM architecture**, using a local **Room Database** for persistent offline storage and **Android WorkManager** to deliver daily health checkup and nutrition alerts without relying on any external cloud or Firebase services.

---

## 🚀 Key Features

### 👶 1. Interactive Kick Counter
*   **Purpose:** Fetal movement tracking is crucial in the late stages of pregnancy to identify fetal distress.
*   **UI Experience:** A beautiful, glowing radial heart button with a pulsing scale animation.
*   **Logic:** Mothers can start a local tracking session to count baby kicks. The app displays an active timer and tracks the kick count.
*   **Offline Storage:** Save finished sessions with dynamic session summaries in the local database to review history.

### 🥦 2. Rural Nutrition Tracker
*   **Purpose:** Helps expectant mothers meet daily dietary guidelines.
*   **Budgeting:** Track three primary nutritional categories: **Water (Liters)**, **Iron (mg/tablets)**, and **Lentils/Protein (g)**.
*   **Local Persistence:** Log daily intake with incremental counters. Displays beautiful horizontal progress bars that fill up toward targets.
*   **Trimester Insights:** Provides custom, trimester-specific guidelines in a dedicated banner for targeted health guidance.

### 📅 3. Smart Checkup Scheduler & Reminders
*   **Purpose:** Prevents mothers from missing their critical antenatal checkups.
*   **Features:** Add upcoming checkups with the doctor's name, planned date, gestational week, and custom notes.
*   **Quick Updates:** Mark checkups completed with a single tap. The system automatically highlights the next upcoming checkup on the main dashboard.
*   **ASHA Integration:** Store notes and track comments for local healthcare and ASHA workers.

### ⚠️ 4. Emergency Health Alert System
*   **108 Emergency Dial:** Instantly pre-fill the default device dialer with India's emergency services (**108**) for immediate rural ambulance support.
*   **ASHA Worker Contact:** Save the personal contact number of the village ASHA or Anganwadi worker for direct, localized help.
*   **One-Tap Family Broadcast:** Instantly compose a pre-formatted distress SMS ("Emergency! Please contact me immediately. I am using Matru-Sneh Health.") to send to family members in one tap without needing internet.

### 📶 5. 100% Offline-First & Privacy Preserved
*   **Zero Firebase / No Cloud Sync:** Private and secure, ensuring no medical data leaves the mother's phone.
*   **Local WorkManager Workers:** Runs background checks to trigger system notifications for scheduled checkups and daily hydration targets without internet.
*   **Lightweight & Fast:** Starts instantly and consumes minimal battery, crucial for rural mobile phones.

---

## 🛠️ Technical Stack & Architecture

The app is built using modern, production-grade Android development patterns:

*   **Language:** Kotlin (100% static, type-safe development)
*   **UI Framework:** Jetpack Compose (Modern declarative UI)
*   **Architecture Pattern:** MVVM (Model-View-ViewModel) with Clean Architecture separation
*   **Database:** SQLite via Android Room Database (Offline persistent storage)
*   **Background Jobs:** Android WorkManager (Offline periodic triggers for maternal notifications)
*   **Annotation Processing:** Google KSP2 (Kotlin Symbol Processing for rapid builds)
*   **Build System:** Gradle (using state-of-the-art Version Catalog `libs.versions.toml`)

---

## 🎨 Premium UI/UX Design Assets

To ensure absolute visual excellence and a premium experience, the app incorporates high-fidelity design standards:
*   **Warm & Empathetic Color Palette:** Crafted with custom-tailored colors like **Rose Primary**, **Teal Secondary**, **Peach Tertiary**, and **Alert Crimson**.
*   **Bouncing Micro-Animations:** Custom `.bounceClick { ... }` Modifier for tactile feedback on interactive buttons and tabs.
*   **Dynamic Progress Bars:** Premium linear progress bars to visually display pregnancy progress (0-40 weeks) and daily nutrient targets.
*   **Glassmorphism Cards:** Semi-transparent cards with elevation shadows on a smooth gradient background.

---

## 💻 How to Open and Run in Android Studio

1.  **Clone the Repository:**
    ```bash
    git clone <your-repository-url>
    ```
2.  **Open in Android Studio:**
    *   Launch Android Studio (Ladybug or newer recommended).
    *   Select **File > Open** and choose the `Matru-Sneh Health` directory.
    *   Let Android Studio sync the Gradle dependencies using the version catalog.
3.  **Run the Project:**
    *   Select your connected device or an Android Virtual Device (AVD).
    *   Click the **Run (Green Play Button)** in the top toolbar or press `Shift + F10`.
    *   The application will build successfully and launch on your device/emulator.

---

## 🏆 Project Integrity & Build Status

*   **Gradle Build:** `SUCCESSFUL` ✅
*   **Kotlin Compiler:** 100% Error-Free under Kotlin `2.2.10` ✅
*   **KSP2 Processing:** Validated with Room `2.7.2` ✅
*   **Offline Notifications:** Configured for Android API 33+ (`POST_NOTIFICATIONS` runtime permissions handled) ✅
*   **Firebase Dependencies:** **None** (100% cloud-free) ✅

Developed with 🌸 for rural maternal health and safety.
