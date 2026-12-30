# Prebuilt APK Release Artifacts

- **`PY-Operations-v1.0-debug.apk`** — Built locally with **Gradle 9.9.4** and Kotlin **2.4.21** for quick sideload testing of the **PY Operations** teaching demo (`com.aistudio.pyoperations.mrvkqp`, `versionCode 1`, `versionName 1.0`).
- **`SHA256SUMS.txt`** — SHA-256 checksum for verifying file integrity.

> **Signing note:** This prebuilt APK is signed with the debug keystore because no private release keystore is committed to the repository. To publish a signed production release APK/AAB via GitHub Actions, configure `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in your repository's **Settings → Secrets and variables → Actions** and push a version tag (e.g. `v1.0.0`).
>
> **Demo disclaimer:** All ridership, revenue, and fault figures inside the app are **simulated**, and fares are **demo fare, not official**.
