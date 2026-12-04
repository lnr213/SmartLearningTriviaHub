<img width="237.5" height="475.5" alt="image" src="https://github.com/user-attachments/assets/dad30425-bb72-46d3-99e9-2a28c999e6fa" />

Smart Learning & Trivia Assessment Hub (Cybersecurity Quiz)

An interactive 3-screen Android mobile application built in Kotlin for the SPG 0562 Android Programming Mini Project at the German-Malaysian Institute. The app allows students to register their academic details, answer live and offline cybersecurity trivia questions with instant feedback, and review an itemized score breakdown.

---

Key Features

- User Registration & Validation (MainActivity): Validates full name, student ID, and programme inputs with inline error messages and lets users choose a difficulty level (`Mixed`, `Easy`, `Medium`, `Hard`).

- Live API + Offline Fallback (`QuizActivity`): Uses Volley (`JsonObjectRequest`) to fetch trivia questions from the Open Trivia Database and automatically tops up or falls back offline to 42 built-in cybersecurity questions (`CyberBank.kt`).

- Real-Time Feedback: Updates a progress bar, feedback `ImageView` (question mark, green tick, or red cross), color-coded answer buttons, and `Toast`/`Snackbar` alerts on every question.

- Performance Analytics (`ResultActivity`): Calculates the final percentage score inside a circular gauge and displays a scrollable question-by-question breakdown (`ItemBreakdownBinding`).

- Responsive & Rotation-Safe UI:** Built with `ConstraintLayout`, `ScrollView`, and `values-land/dimens.xml` for portrait and landscape modes, plus `onSaveInstanceState` to preserve quiz progress during screen rotation.

- Lifecycle Tracking: Overrides and logs all 7 Android Activity lifecycle callbacks (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`) via `Log.d()`.

---
Tech Stack

Language: Kotlin
UI & Architecture: XML (`ConstraintLayout`, `ScrollView`), Material Design 3, Android Data Binding
Networking & API: Android Volley, Open Trivia Database REST API
IDE: Android Studio
