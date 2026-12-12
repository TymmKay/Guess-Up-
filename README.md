<p align="center">
  <img src="public/assets/aistudio/1797069210491_f6b775d0.jpg" alt="GuessUp! Party Game Logo" width="220" />
</p>

# GuessUp! — Party Charades & Word Game

**GuessUp!** is a fast-paced, landscape-first Android charades and word-guessing party game built with Kotlin, Jetpack Compose, and Firebase. Play offline as a Guest or sign in with Google, pick any themed deck or jump into the **336-word Party Mix**, and race the clock to describe, tilt, or act out cards with friends.

---

## Screenshots

### Decks, Party Mix & Quick Launch
| Everyday Life & Quick Launch | Party Mix (All 336 Words) | All Curated Decks |
| :---: | :---: | :---: |
| ![Home - Everyday Life](public/assets/aistudio/screenshot_1_a3f3f438.png) | ![Home - Party Mix](public/assets/aistudio/screenshot_4_9b4067b8.png) | ![Home - Wildlife & Nature](public/assets/aistudio/screenshot_5_c05585ba.png) |

### In-Gameplay Rounds
| Describe Mode — Everyday Life | Live Scoring — Kenyan Table |
| :---: | :---: |
| ![In-Gameplay - Ironing Clothes](public/assets/aistudio/screenshot_2_84100ba2.png) | ![In-Gameplay - Pilau](public/assets/aistudio/screenshot_3_7d0ab59f.png) |

| Wildlife & Nature Round | Fast Streak HUD |
| :---: | :---: |
| ![In-Gameplay - Zebra](public/assets/aistudio/screenshot_6_c1799100.png) | ![In-Gameplay - Eagle](public/assets/aistudio/screenshot_7_6f63db09.png) |

### Match & Game Setup
![GuessUp! Game Setup](public/assets/aistudio/screenshot_8_2b282fa5.png)

---

## Features

- **3 Play Modes with Live Card Cues**
  - **Describe (`DESCRIBE • DON'T SAY THE WORD`):** Give fast verbal clues without saying the word on screen.
  - **Tilt:** Hold the phone at your forehead and tilt forward for *Got It!* or tilt back to *Pass* (powered by the device accelerometer with configurable sensitivity + optional touch pads).
  - **Act Out:** Classic silent charades—mime without speaking.
- **Party Mix + 6 Curated Decks (336 Words Total)**
  - **Party Mix (All 336)** — Combines every deck into one mega-deck with unseen-first shuffling across consecutive matches.
  - **Everyday Life** (56 words) — Daily scenes, transport, and household items (*Matatu, Boda Boda, M-Pesa, Ironing Clothes*)
  - **Kenyan Table** (56 words) — Popular foods and drinks (*Chapati, Nyama Choma, Ugali, Pilau*)
  - **Places & Landmarks** (56 words) — Towns, parks, and iconic sights (*Nairobi, Mombasa, Kisumu, Mount Kenya*)
  - **Athletes & Icons** (56 words) — Legends across sports, arts, and history (*Eliud Kipchoge, Faith Kipyegon*)
  - **Act It Out** (56 words) — Motion and action prompts (*Driving a Car, Cooking, Swimming*)
  - **Wildlife & Nature** (56 words) — Animals and the outdoors (*Lion, Elephant, Giraffe, Zebra, Eagle*)
- **Flexible Match & Game Setup**
  - **1 to 6 teams** with customizable team names and **1–5 rounds per team**.
  - Configurable **round timer** (10s–300s with quick presets for 30s, 60s, 90s, 120s, and 180s).
  - Configurable **Tilt Sensitivity** (*Gentle*, *Standard*, *Firm*), **Passes Per Turn** (*Unlimited*, *3 Max*, *5 Max*), and optional **Pass Penalty (-1 pt)**.
  - Toggleable **quick clues**, **tilt gestures**, **touch controls**, **sound effects**, and **haptic feedback**.
- **Built for Live Party Play**
  - Landscape-locked active gameplay with **Keep Screen On** and an animated **final-5-second timer pulse**.
  - Post-round **card review** to flip any missed or disputed call before confirming team points.
  - **Match Finale** with Android share sheet export for final standings, quick **Play Again**, and **Switch Deck** navigation.
- **Guest Offline Play & Global Leaderboard**
  - Jump straight into offline matches with **Play Offline as Guest**—no sign-in required.
  - Sign in with Google via Jetpack Credential Manager to sync scores to the **Cloud Firestore** global leaderboard and view past match history.

---

## Download & Release (`v1.0.0`)

1. Open the repository's **Releases** page on the right sidebar and download **`GuessUp-v1.0.0.apk`**.
2. Open the `.apk` file on your Android device (Android 7.0+) and allow installation from your browser/files app if prompted.

See [CHANGELOG.md](CHANGELOG.md) for the full **GuessUp! v1.0.0** release notes.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines, and `StateFlow`
- **Navigation:** Jetpack Navigation Compose
- **Backend & Auth:** Firebase Authentication (Google Sign-In via Credential Manager), Cloud Firestore
- **Local Preferences:** Jetpack DataStore
- **Sensors & Audio:** Android `SensorManager` accelerometer tilt detection, `SoundPool` / `ToneGenerator`, haptic feedback

---

## Requirements

- Android 7.0 (API 24) or higher (`targetSdk` 36)
- Google Play Services & Firebase project configuration (`app/google-services.json`) for optional Google Sign-In and Cloud Leaderboard sync
