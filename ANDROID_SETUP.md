# Split-It Android Setup

## Open In Android Studio

1. Open `D:\Mouli Code\Split-It` as a project.
2. Let Gradle sync complete.
3. Use the `app` run configuration.

## Firebase Configuration

This project intentionally does not include mock data or a fake Firebase config.

Before login and cloud sync will work:

1. Create an Android app in Firebase with package name `com.mouli.splitit`.
2. Enable:
   - Firebase Authentication: Email/Password and Google
   - Cloud Firestore
   - Firebase Storage
3. Download `google-services.json`.
4. Place it at:
   - `D:\Mouli Code\Split-It\app\google-services.json`
5. Sync the project again in Android Studio.

Until that file exists, the app launches into a setup screen instead of fake/demo content.

## USB Debugging

1. Enable Developer Options on the Android phone.
2. Enable USB debugging.
3. Connect the device over USB.
4. Verify the device with:

```powershell
C:\Users\rmoul\AppData\Local\Android\Sdk\platform-tools\adb.exe devices
```

5. Run the app from Android Studio, or install manually:

```powershell
C:\Users\rmoul\AppData\Local\Android\Sdk\platform-tools\adb.exe install -r D:\Mouli Code\Split-It\app\build\outputs\apk\debug\app-debug.apk
```

## Verified Outputs

- Debug APK:
  - `D:\Mouli Code\Split-It\app\build\outputs\apk\debug\app-debug.apk`
- Verified install target during build validation:
  - `emulator-5554`

