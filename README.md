# SakayBudget for Android

A small Android app that wraps the SakayBudget web page (`app/src/main/assets/index.html`) in a WebView.
Your budget, trips and settings are stored on the phone and work offline (fonts are bundled, so no connection is needed).

Package: `com.sakaybudget.app`, minimum Android 8.0 (API 26), target API 34.

## Option A: Android Studio
1. Install Android Studio, choose **Open**, and select this folder.
2. Let Gradle sync finish.
3. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The file is at `app/build/outputs/apk/debug/app-debug.apk`. Copy it to your phone and open it
   (allow "Install unknown apps" for your file manager when asked).

## Option B: GitHub, no installs
1. Create a new GitHub repository and upload everything in this folder, including the `.github` folder.
2. Open the **Actions** tab, pick **Build APK**, and press **Run workflow**.
3. When it finishes, download **SakayBudget-debug-apk** from the run page and unzip it.

## Updating the app
Replace `app/src/main/assets/index.html` with the new page, raise `versionCode` in `app/build.gradle`, and build again.

## Looks (new in 1.8)
Settings > Theme and colors > **Look** switches between **Signage** (bold condensed type, flat black and yellow), **Ticket** (paper, monospace, dotted lines, stamps) and **Classic** (the earlier Material design with the colour palettes). Signage is the default. The fonts are embedded, so everything works offline.

## Native features (since 1.7)
- **Daily reminder:** Settings > Fares and profile > Reminders. It posts a local notification ("Plan tomorrow's fare") at the time you pick, with no server. On Android 13 and newer the app asks for notification permission when you switch it on. Tapping the notification opens the Planner.
- **Share plan:** the Planner's Share plan button sends the next seven days through any app (Messages, Viber, Messenger and so on).
- **Home-screen widget:** long-press the home screen, choose Widgets, and add **Money left today**. It shows today's budget minus what you planned or spent. The app updates it whenever your numbers change, and the widget shows your full budget again on a new day until you open the app.

## Notes
- This is a debug-signed APK, fine for your own phone. For the Play Store you need a release build signed with your own key.
- The Android back button moves between tabs, and the status bar follows the theme you pick in Settings.
