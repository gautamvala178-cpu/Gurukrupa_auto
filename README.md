# Gurukrupa Auto Garage — Android Studio Project

English-only garage billing app with a white-and-blue dashboard and an invoice designed around the owner's screenshots.

## Build APK

- **Computer:** Open this `gkandroid` folder in Android Studio and build `app` → `assembleDebug`.
- **Android phone only:** Follow [BUILD-APK-ON-PHONE.md](BUILD-APK-ON-PHONE.md). The included GitHub Actions workflow builds a debug APK in the cloud and makes it available as a downloadable artifact.

## Features
- Home dashboard with revenue, pending bills, weekly revenue, recent bills and quick actions.
- Home, Bills, Customers, Inventory and Reports navigation.
- Customer and motorcycle details.
- Per-item inspection checkboxes; only checked items print on the invoice.
- Spare parts with per-invoice rates and quantities, separate labour charge, discount, paid amount and balance.
- English invoice with garage details, customer and vehicle cards, itemized table, totals, amount in words, payment summary, checked inspection items and notes.
- Garage Settings for logo, name, phone, email, Instagram and address.
- Android PDF creation and Share Sheet integration; choose WhatsApp and send manually.
- Local invoice history and monthly report.

## Important limitations
- Bills and settings are stored locally in the app. There is no cloud sync or automatic backup. Clearing app data or uninstalling may remove records.
- Background scheduled notifications and automatic WhatsApp reminders are not implemented.
- GST calculation/input has not been configured.
- Build and test the APK on the actual phone before daily use.
