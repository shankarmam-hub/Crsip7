# My Ledger — Android app

This is an offline Income & Expense ledger for Android. Entries are saved on the phone, so the app works with no internet.

## Way 1: Build the APK on GitHub (no computer software needed)
1. Sign in at github.com and create a new **private** repository, for example `my-ledger`.
2. Choose **"uploading an existing file"**. Drag in **everything inside this folder**, including the hidden `.github` folder. Then click **Commit changes**.
   - If the `.github` folder doesn't upload, create the file `.github/workflows/build-apk.yml` by hand on GitHub and paste in its contents.
3. Open the **Actions** tab. The "Build APK" run starts on its own and takes about 3–5 minutes.
4. When it shows a green tick, open the run and download **MyLedger-apk** at the bottom. That download is a zip file, and `app-debug.apk` is inside it.
5. Copy `app-debug.apk` to your phone and tap it. Allow **"Install unknown apps"** for your file manager or Chrome when Android asks.

## Way 2: Build the APK with Android Studio (on a computer)
1. Install Android Studio, then choose **Open** and pick this folder. Wait for the Gradle sync to finish.
2. Choose **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. Click **locate**. The file is `app/build/outputs/apk/debug/app-debug.apk`. Copy it to your phone and install it.

## Good to know
- **Backup:** Use **Share all (CSV)** to send your data to WhatsApp, Gmail or Drive. Do this regularly, because uninstalling the app deletes its data.
- **Restore:** To restore entries, or to move them from the web version, paste the CSV into **Restore** and tap **Restore entries**.
- **Making changes:** To change categories, edit `CATS` near the top of the script in `app/src/main/assets/index.html`.
