# JyotishVeda

An Android Vedic astrology companion built with Kotlin, Jetpack Compose, and Material Design 3.

## Key Features

- **Interactive Kundali Charts (North & South Indian)** — D1 (Rashi), D9 (Navamsha), and D10 (Dashamsha) charts with a deep house-tap inspection sheet covering lord placements, dispositor chains, Parivartana Yoga detection, planetary conjunctions (Yuti), mutual aspects (Paraspara Drishti), and outgoing aspect bridges.
- **Transit (Gochar) Chart & Alerts** — Live Lagna and Moon reference transits with classical Shubha/Vedha checks, Sade Sati, Dhaiya, Guru Bala, Saturn-Jupiter Double Transit tracking, upcoming planetary ingresses, and reboot-safe transit push notifications.
- **Guruji Chat** — Context-aware Vedic astrology chat powered by live chart and Gochar snapshots, 20 curated classical Jyotish skill packs (64+ public-domain classical canons), an animated typing indicator, and a 434-question masterlist.
- **Vedic Toolkit & Guidance** — 189 Jyotish calculators and tools alongside daily horoscopes, moon phases, Tarot, gemstone guidance, Kundali matching, and Oracle features.

## Download APK via GitHub Actions

This repository includes an automated workflow at `.github/workflows/build-apk.yml` that builds the Android APK on every push to `main` or `master` (or manually via **Run workflow**).

1. Open the **Actions** tab in your GitHub repository.
2. Select the latest **Build JyotishVeda APK** workflow run.
3. Wait for the build to complete with a green check mark.
4. Scroll to **Artifacts** and download **`JyotishVeda-APK`**.
5. Extract the downloaded ZIP file on your phone or PC to get `app-debug.apk`, then install it on Android.

## Build Locally

### Prerequisites

- **Android Studio** (or command-line Android SDK with **API 37** and **platform-tools**)
- **JDK 21**

### Steps

1. Clone the repository and open it in Android Studio.
2. Copy `.env.example` to `.env` if `.env` does not exist:
   ```bash
   cp .env.example .env
   ```
3. Restore the debug signing keystore if `debug.keystore` is not present:
   ```bash
   tr -d '\r\n' < debug.keystore.base64 | base64 -d > debug.keystore
   ```
4. Build the debug APK:
   ```bash
   chmod +x gradlew
   ./gradlew :app:assembleDebug
   ```
5. Find the generated APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Tech Stack

- **Language & UI:** Kotlin 2.4.21, Jetpack Compose, Material Design 3
- **Architecture:** MVVM with StateFlow and Coroutines
- **Backend & Cloud:** Firebase Authentication (Google Sign-In via Credential Manager), Cloud Firestore, Firebase AI Logic
- **Build System:** Gradle 9.3.1, Android Gradle Plugin 9.1.1, JDK 21
- **Android SDK:** `minSdk 24`, `targetSdk 37`, `compileSdk 37`
- **Package ID:** `com.aistudio.jyotishveda.vrxkpq`

## Notes

- Classical Jyotish references are curated as structured rules and skill packs inside the app rather than custom model-weight retraining.
- Astrological readings are provided for cultural exploration and personal reflection, not as medical, legal, or financial advice.
