# Math Drills

## How to install it on your Android phone or tablet

Math Drills isn't on the Play Store, so you install it straight from this page. It only takes a minute, and you don't need a computer.

1. **Download it.** On the phone or tablet, open the [latest release](https://github.com/yuggniiks/math-drills/releases/latest) and tap **MathDrills.apk** under *Assets*. If Chrome warns *"File might be harmful"*, tap **Download anyway**.
2. **Open it.** Tap **Open** when the download finishes (or find **MathDrills.apk** in the **Files** app under **Downloads**).
3. **Allow it.** The first time, Android asks to allow apps from "unknown sources". Tap **Settings**, turn on **Allow from this source**, and go back. (No developer mode needed.)
4. **Install.** Tap **Install**. If Google Play Protect warns about the app, tap **More details**, then **Install anyway**.

That's it: **Math Drills** is now in your apps. To update, just repeat these steps; players and scores are kept.

---

One-minute math fact drills for kids just learning addition, subtraction and multiplication, made for the Samsung Galaxy S9 (portrait).
Each player gets their own scores, so you can see which facts are solid and which need practice.

![Home screen](docs/screenshots/home.png)

## Features

- **Player profiles**: add a player for each child; scores and progress are kept separately.
- **Three modules**, each covering every fact from 0 to 10:

  | Module | Facts | Example |
  |---|---|---|
  | Addition | 0 + 0 to 10 + 10 (121) | 7 + 5 |
  | Subtraction | the addition facts backwards (121), never negative | 12 − 5 |
  | Multiplication | 0 × 0 to 10 × 10 (121) | 6 × 8 |

  Facts are shuffled, and none repeats until all 121 have come up.
- **1-minute time trial**: a 3-2-1 countdown, then one question at a time with a big on-screen keypad. Right or wrong shows instantly; a wrong answer shows the correct one and moves on.
- **Results** after every drill: number correct, percent correct, seconds per question, a personal-best trophy, and a list of the facts that were missed.
- **My progress** for each player and module: best score, accuracy over the last 5 drills, a bar chart of recent drills, a list of recent drills, and a colour-coded **fact map** (green = solid, yellow = slow or some misses, red = often missed, grey = not seen yet).

![A drill in progress](docs/screenshots/drill.png)

![Progress and fact map](docs/screenshots/progress.png)

## See it in action

Adding a player and starting an addition drill:

![Adding a player and starting a drill](docs/gifs/start.gif)

Answering questions on the keypad, including a wrong answer:

![Answering questions](docs/gifs/drill.gif)

The results screen, then the progress page and fact map:

![Results and progress](docs/gifs/progress.gif)

## How it works

- `Facts.kt`: builds every fact for a module (`MAX_NUM = 10` sets the range) and the shuffled deck.
- `DrillScreen.kt`: countdown, 60-second timer, question, keypad and instant feedback.
- `ResultsScreen.kt` / `ProgressScreen.kt`: the score summary, bar chart and fact map.
- `ProfilesScreen.kt`: player list and the home screen.
- `Db.kt`: SQLite storage of players, drills and every single answer (fact, answer given, right or wrong, time taken).

Kotlin with Jetpack Compose, no third-party libraries. Minimum Android 8.

## Building it yourself

Open the folder in Android Studio and press Run, or run `./gradlew installDebug` with a phone connected over USB (USB debugging on). Every push to `main` builds the APK on GitHub Actions and publishes it as a new release.
