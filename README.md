# GuessUp! — Party Charades & Word Game

**GuessUp!** is a fast-paced, landscape-first Android charades and word-guessing party game built with Kotlin, Jetpack Compose, and Firebase. Gather friends, pick a deck, hold your phone up or pass it around, and race the clock to describe, act out, or tilt through 336 curated words across 6 themed decks.

---

## Features

- **3 Play Modes**
  - **Describe:** Give fast verbal clues without saying the word on screen.
  - **Tilt:** Hold the phone at your forehead and tilt forward for *Got It!* or tilt back to *Pass* (powered by device accelerometer + optional touch pads).
  - **Act Out:** Classic silent charades—mime without speaking.
- **6 Curated Decks (336 Words Total — 56 Words per Deck)**
  - **Everyday Life** — Daily scenes, transport, and household items (*Matatu, Boda Boda, Water Tank, Hair Salon, First Aid Kit*)
  - **Kenyan Table** — Popular foods and drinks (*Chapati, Nyama Choma, Ugali, Pilau, Mandazi*)
  - **Places & Landmarks** — Towns, parks, and iconic sights (*Nairobi, Mombasa, Kisumu, Mount Kenya*)
  - **Athletes & Icons** — Legends across sports, arts, and history
  - **Act It Out** — Pure motion and action prompts
  - **Wildlife & Nature** — Animals and the outdoors
- **Flexible Match Setup**
  - Supports **1 to 6 teams** with customizable team names.
  - Configurable **round timer** (10s–300s) and **rounds per team** (1–5).
  - Toggleable **quick clues**, **tilt gestures**, **touch controls**, **sound effects**, and **haptic feedback**.
- **Built for Live Party Play**
  - Landscape-locked active gameplay with **Keep Screen On** so the display never dims mid-round.
  - Post-round **card review** to adjust any missed or disputed calls before finalizing scores.
- **Global Leaderboard & Match History**
  - Sign in with Google via Jetpack Credential Manager to sync scores to the **Cloud Firestore** leaderboard and track past match results.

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
- Google Play Services & Firebase project configuration (`app/google-services.json`) for Sign-In and Leaderboard sync
