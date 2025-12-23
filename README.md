## Loan Calculator Test Task

Android implementation of a loan calculator screen using **Kotlin + Jetpack Compose** and a **Redux/UDF-style** architecture.

### Features

- Loan amount slider: **5,000 – 50,000 USD** with formatted numbers (e.g. `5,000`).
- Loan period slider with discrete values: **7, 14, 21, 28 days**.
- Automatic calculation of:
  - Interest rate (fixed 15% for demo).
  - Total amount to repay.
  - Due date.
- **Submit application** button:
  - Sends POST request to `https://jsonplaceholder.typicode.com/posts`.
  - Shows loading indicator while sending.
  - Shows success/error via snackbars.
- Validation before sending (amount range and valid period).
- Persists last selected amount and period in `SharedPreferences`.
- Light and dark theme support via Material 3.
- Basic unit tests for reducer logic.

### Tech Stack

- Kotlin, Jetpack Compose, Material 3.
- Redux/UDF-style modules:
  - `LoanCalculatorState`, `LoanCalculatorAction`, `LoanCalculatorReducer`, `LoanCalculatorStore`.
- Coroutines for async work.
- `HttpURLConnection` for network (no external libs).

### Running the project

1. Open the project in **Android Studio (Hedgehog or newer)**.
2. Sync Gradle.
3. Run the **`app`** configuration on an emulator or device with **API 34+** (minSdk/target in the project).

The main screen (`MainActivity`) directly opens the **Loan Calculator** UI.

[Screen_recording_20251223_122719.webm](https://github.com/user-attachments/assets/07c7833b-778e-48c0-b4f1-1223cc0f7384)
[Screen_recording_20251223_122651.webm](https://github.com/user-attachments/assets/6b7ae782-ca9d-4949-aa08-fb3e4567b29f)

