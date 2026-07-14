# Expense Tracker — Setup Guide (for total beginners)

This is a real, working Android app. Everything used here is 100% free.

## What it does
- Add expenses (amount, category, note)
- See this month's total and spending by category (with a bar per category)
- Set a monthly budget per category, and get warned when you go over
- Export your expenses to a CSV file (opens in Excel/Sheets) — you can also email/share it straight from the app
- Everything is stored locally on the phone — no server, no signup, no cost

## Step 1 — Install Android Studio (free)
1. Go to https://developer.android.com/studio
2. Download and install it (works on Windows, Mac, Linux)
3. Open it, click through the default setup wizard (it downloads the Android SDK — needs internet once, ~2-3 GB)

## Step 2 — Open this project
1. Unzip the file you downloaded from me (`ExpenseTracker.zip`)
2. In Android Studio: **File → Open** → select the unzipped `ExpenseTracker` folder
3. Wait for "Gradle Sync" to finish (bottom status bar) — first time can take several minutes
   - If it asks about the Gradle wrapper, just click **OK / Use default**
   - If it asks to update Kotlin/AGP versions, you can say **Don't remind me** or accept — either is fine

## Step 3 — Run it (no physical phone needed)
1. In Android Studio, open **Tools → Device Manager**
2. Click **Create Device**, pick any phone (e.g. Pixel 6), pick a system image (choose one marked "Recommended"), finish
3. Click the green **Run ▶** button at the top — it'll boot the emulator and install the app
   (First boot of the emulator is slow, be patient)

*(If you have an Android phone, you can instead plug it in via USB with "Developer Options → USB debugging" turned on, and run onto the real device — also free.)*

## Project structure — what each file does
```
app/src/main/java/com/aro/expensetracker/
├── MainActivity.kt          → the whole screen/UI
├── data/
│   ├── Expense.kt            → defines what an "expense" record looks like
│   ├── CategoryBudget.kt     → defines what a "budget" record looks like
│   ├── ExpenseDao.kt         → the database queries (add/delete/list/totals)
│   ├── AppDatabase.kt        → wires the database together (Room/SQLite)
│   ├── CsvExporter.kt        → writes expenses out as a .csv file
│   └── Categories.kt         → the fixed list of categories
└── ui/
    └── ExpenseViewModel.kt   → connects the database to the screen
```

This uses **MVVM architecture** (Model-View-ViewModel) — this is worth mentioning
in your Chapter 3 methodology, it's a standard, examinable pattern.

## Tech stack (for your report)
- **Language:** Kotlin (official Android language)
- **UI:** Jetpack Compose (modern declarative UI toolkit)
- **Database:** Room (a wrapper around SQLite, stores data locally on-device)
- **Architecture:** MVVM
- **Cost:** ₦0 — Android Studio, Kotlin, Room and the emulator are all free and open-source/free-tier

## What's implemented vs. what's "future work" in your report
Implemented now: manual expense logging, categorization, budgets with alerts,
spending analytics/reports, CSV export.
Not implemented (mention as future work in Ch.5, matching your literature review):
bank API integration, AI-based auto-categorization, cloud sync — these need paid
third-party services (Plaid/Yodlee, Firebase billing at scale) which isn't
necessary for a working, demonstrable project.
