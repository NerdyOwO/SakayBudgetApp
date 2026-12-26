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

## 3.0 highlights
- **Fare rates you can edit** (Settings > Fare rates), including the discount percentage.
- **My places**: add your own stops (by nearby stop, coordinates or a pasted map link) and your own jeepney or bus routes.
- **Landmark search** in the place picker, and **voice input** ("Malaria to Quiapo" or "mula sa Tala papuntang Amparo"). Voice uses the phone's own speech recogniser, so no extra permission is needed.
- **Philippine holidays and suspensions** in the Planner (2026 and 2027 proclamations).
- **Travel time**, **streaks and badges**, a **printed receipt** when you save a trip, and a **daily tip**.
- **Picture cards**: share a saved trip or your month as an image (uses a FileProvider, so the app needs `androidx.core`).
- **Notebook look**, the Pasko, Tag-init and Tag-ulan color themes, left-handed mode, and a side rail on tablets and in landscape.
- **Alternate app icons**: five launcher icons (Sunny, Night, Paper, Teal, Sunset) are switched with activity aliases. MainActivity no longer has its own launcher entry.
- Planned for 3.1: Google sign-in sync through a hidden file in the person's own Google Drive (needs a Google Cloud OAuth client and a fixed signing key).

## Simple view (new in 2.1)
Screens now show only the main path by default: the Dashboard has just today's allowance and the total, Fares shows Jeepney, Modern jeep and Aircon bus plus a "More vehicles" link, and passengers, change calculator, distance and "Check or save a fare" sit under **More options**. Settings > Layout and display > **Screens** switches back to **Detailed** to show everything as before.

## Animations
Some Android phones report "reduce motion" to every app (Settings > Accessibility > Remove animations, and some battery savers), which used to switch SakayBudget's animations off. Settings > Layout and display > Animations now has **Full** (the default, always animates), **Follow phone** and **Off**.

## App icon and logo (new in 1.9)
The launcher icon is a new S-shaped route mark (an origin ring at one end, a destination square at the other). It is an adaptive icon with a separate single-colour layer for Android 13 themed icons. `sakaybudget-logo.svg` and `sakaybudget-logo.png` are included for the store listing. The header wordmark and the opening animation now change with the Look: a split-flap departures board for Signage, a printed ticket with a stamp for Ticket, and the original bus on the road for Classic.

## Looks (new in 1.8)
Settings > Theme and colors > **Look** switches between **Signage** (bold condensed type, flat black and yellow), **Ticket** (paper, monospace, dotted lines, stamps) and **Classic** (the earlier Material design with the colour palettes). Signage is the default. The fonts are embedded, so everything works offline.

## Native features (since 1.7)
- **Daily reminder:** Settings > Fares and profile > Reminders. It posts a local notification ("Plan tomorrow's fare") at the time you pick, with no server. On Android 13 and newer the app asks for notification permission when you switch it on. Tapping the notification opens the Planner.
- **Share plan:** the Planner's Share plan button sends the next seven days through any app (Messages, Viber, Messenger and so on).
- **Home-screen widgets:** long-press the home screen, choose Widgets, and add **Money left today** (3x1, with a quick + Fare button) or **Week plan** (4x3, the planned fare for the next seven days). You can also add them from Settings > Fares and profile > Widgets. Both match your current Look and color theme, switch to Tagalog with the app, and tap through to the Dashboard, Fares or Planner. The widgets show your full budget again on a new day until you open the app.

## Notes
- This is a debug-signed APK, fine for your own phone. For the Play Store you need a release build signed with your own key.
- The Android back button moves between tabs, and the status bar follows the theme you pick in Settings.
