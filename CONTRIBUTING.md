Thanks for your interest in contributing to Exa!

Exa is based on [Mihon](https://github.com/mihonapp/mihon) but is a separate project, so please don't report its problems to
Mihon. A problem that also happens in Mihon is best fixed there, so that both apps get the fix.

# Code contributions

Pull requests are welcome. You need to know basic [Android development](https://developer.android.com/) and
[Kotlin](https://kotlinlang.org/), and have:

- [Android Studio](https://developer.android.com/studio)
- An emulator or a phone with developer options enabled to test changes

Before you commit, run `./gradlew check` and fix what fails.

# Translations

Translations come from Mihon, so please [contribute them there](https://mihon.app/docs/contribute#translation).

# Forks

Forks are allowed so long as they abide by [the license](./LICENSE). To avoid confusion and conflicts with Exa, change the
app's name, its icon, the `applicationId` in [`build.gradle.kts`](./app/build.gradle.kts) and the repository in the
[app update checker](./app/src/main/java/eu/kanade/tachiyomi/data/updater/AppUpdateChecker.kt).
