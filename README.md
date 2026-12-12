# Shift Rhythm TV

[Shift Rhythm](https://github.com/ShadyKadry/shift-rhythm)'s TV view as an app on your Fire TV: an icon on the home screen, full screen, no browser bars, and the screen stays on.

It's a small wrapper: a full-screen WebView that shows `https://shadykadry.github.io/shift-rhythm/` and nothing else. All the content comes from the web app, so it updates whenever Shift Rhythm does.

**Honest note:** opening the TV link in the Fire TV's Silk browser and bookmarking it does most of this already. The app adds a home-screen icon, full screen and keep-screen-on. It isn't in the Amazon Appstore, so you install it yourself (sideload), which takes about 5 minutes once.

## Install on a Fire TV

1. On the Fire TV: **Settings → My Fire TV → Developer options** → turn on **Install unknown apps** for **Downloader** (install the free *Downloader* app from the Appstore first). If you don't see Developer options: **Settings → My Fire TV → About**, click the device name 7 times.
2. Open **Downloader** and enter the APK link from the [latest release](https://github.com/ShadyKadry/fire-tv-rhythm/releases/latest):
   `https://github.com/ShadyKadry/fire-tv-rhythm/releases/latest/download/shift-rhythm-tv.apk`
3. Install, then open **Shift Rhythm TV**.
4. On the setup screen, enter your **TV link** from Shift Rhythm → Settings → Sync on your phone (the Fire TV app on your phone has a keyboard, which is easier than the remote), or pick **No sync: just the TV view**.

Press the remote's **☰ Menu** button any time to change the link.

## What it does and doesn't do

- Only opens pages on the Shift Rhythm site. Other links are blocked, so it can't turn into a general browser.
- Stores the TV link on the Fire TV only (app storage). An encrypted-sync TV link contains your passphrase after the `#`; anyone with access to the Fire TV could read it, same as a browser bookmark.
- Keeps the screen on while it's open. Press Home to leave.
- No tracking, no ads, no permissions beyond internet access.

## Build it yourself

GitHub Actions builds the APK on every push (download it from the run's artifacts) and attaches it to a release for `v*` tags. Locally, with JDK 17, the Android SDK and Gradle 8.11:

```
gradle assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
node scripts/make-icons.mjs   # regenerate icon and banner
```

Plain Java, no libraries, minimum Android 5.1 (Fire OS 5, Fire TV Stick 2nd gen and newer). The APK is signed with a debug key, which is fine for sideloading but not for an app store.

## License

MIT
