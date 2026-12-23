# StayOn

A small Android utility that keeps the display awake system-wide using a foreground service and `SCREEN_BRIGHT_WAKE_LOCK`.

## Build
- Android Studio: open this folder and build the `app` debug APK.
- Or push this project to a GitHub repository. The included GitHub Actions workflow builds an APK on every push to `main` and can also be run manually. Download `StayOn-debug-apk` from the workflow run's Artifacts section.

## Important behavior
- Activate the feature inside StayOn; a persistent notification appears with a Turn off action.
- The lock prevents automatic screen timeout while active, including while switching apps.
- Pressing the phone's power button still turns the display off.
- The app uses a foreground service to reduce the chance Android kills it.
- Android/OEM battery management can still stop background services. If that happens, set StayOn battery usage to Unrestricted / Don't optimize in system settings.
- `SCREEN_BRIGHT_WAKE_LOCK` is deprecated by Android but remains available for this personal utility. The project targets API 29 for a personal sideload build; publishing to Google Play would require updating target SDK and reviewing current foreground-service policy.
