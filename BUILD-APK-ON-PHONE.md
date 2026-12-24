# Build the APK using only an Android phone

This project includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`.
GitHub's cloud runner builds the APK; the phone is only used to upload the project and download the result.

1. Create/sign in to a GitHub account in Chrome.
2. Create a new **Private** repository named `gurukrupa-auto-garage`.
3. On the repository page choose **Add file → Upload files**. Extract this ZIP first using the phone's Files app, then upload the *contents* of the `gkandroid` folder, including the hidden `.github` folder. If GitHub mobile does not show hidden folders or upload folders, use Chrome's **Desktop site** option.
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab, select **Build Android APK**, tap **Run workflow**, then confirm **Run workflow**.
6. Wait for the workflow to finish with a green check. Open that run, scroll to **Artifacts**, and download `Gurukrupa-Auto-Garage-debug-apk`.
7. Extract the downloaded artifact ZIP. Tap `app-debug.apk` to install. If Android asks, allow Chrome/Files to install unknown apps for this installation, then install.

Notes:
- This creates a **debug APK** for testing, not a Play Store release.
- Keep the repository Private because it contains your garage app source.
- Do not uninstall an older app or clear app storage before backing up bills/settings; local app data may be lost.
- Test creating and sharing a PDF before using it for customer billing.
