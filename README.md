# Daybook

While working with my peers, I kept losing track of what to do next. We got distracted a lot, so I built a simple Android planner that works offline.

[Download Daybook 1.2](downloads/Daybook-1.2.apk) for Android 8 or later.

Pick a date and add a task. Each day, week and month has its own list. Finish a list to unlock a surprise.

The monthly report shows completed tasks by day, your daily average and a chart for each task. You can also rate your motivation from 1 to 5.

The free Premium preview includes themes, notes, routines, task carryover, a seven-day report and custom rewards. Purchases are disabled.

Your data stays on your phone. Uninstalling the app clears it.

## Build

Use JDK 17, Android SDK 34, Build Tools 34.0.0, Bash and zip. Set `ANDROID_HOME` and run `bash build.sh`. This runs the calendar tests and creates `build/Daybook-debug.apk` with a local test key.
