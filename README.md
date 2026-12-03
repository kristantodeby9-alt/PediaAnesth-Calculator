# PediaAnesth Calculator

Android Studio project for an offline pediatric anesthesia calculation aid.

## Build APK
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Allow Gradle sync to complete.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK is normally generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Included calculations
- Age-based rough weight estimate:
  - 1–12 months: (age in months + 9) / 2
  - >1–5 years: (2 × age in years) + 8
  - >5–12 years: (3 × age in years) + 7
  - Neonates and >12 years: actual weight required
- EBV factors used as reference estimates:
  - Neonate: 85–90 mL/kg (calculator midpoint 87.5)
  - Infant <12 months: 75–80 mL/kg (calculator midpoint 80)
  - Child 1–<12 years: 70–75 mL/kg (calculator midpoint 75)
  - Adolescent >=12 years: 65–70 mL/kg (calculator midpoint 70)
- Percent EBV blood-loss estimates.
- MABL: EBV × (initial Hb − target Hb) / initial Hb.

## Clinical safety
This tool is an educational calculation aid, not a medical device or clinical decision-maker. Age-based weight formulas are rough population estimates and may be inaccurate for an individual child. Use measured weight whenever possible. EBV factors vary by source, gestational age, age, and clinical context. MABL is an estimate, not a transfusion trigger or a guarantee of safe blood loss. Verify inputs, units, local pediatric anesthesia/transfusion guidance, and the patient's full clinical condition.


## Build APK using only an Android phone (GitHub Actions)
This project includes `.github/workflows/build-apk.yml` for a cloud build.

1. On your phone, create/sign in to a GitHub account at https://github.com.
2. In a browser, create a **new public or private repository**.
3. Upload the contents of this ZIP to the repository (upload the files/folders inside the ZIP, not the ZIP itself).
4. Open the repository's **Actions** tab and allow Actions if GitHub asks.
5. Select **Build Android APK**, then tap **Run workflow**.
6. Wait for the run to finish successfully. Open that run and download the `PediaAnesth-debug-APK` artifact.
7. Extract the downloaded artifact ZIP on your phone. Install `app-debug.apk`. Android may ask you to allow installation from that browser/file manager.

The workflow builds a **debug APK** for testing. It is not a Play Store release-signed APK.
