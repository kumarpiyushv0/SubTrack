# SubTrack Privacy Policy

**Effective Date:** November 30, 2026  
**Package ID:** `io.github.kumarpiyushv0.subtrack`

SubTrack is built as an **offline-first, privacy-preserving subscription tracker**. Your financial records belong solely to you and remain on your device.

## 1. Data Collection and Storage
- **No Personal Accounts:** SubTrack does not require sign-up, login, or an email address.
- **100% Local Storage:** All subscriptions, categories, reminders, and settings are stored locally on your device using Android Room (SQLite) and Jetpack DataStore.
- **No Network Access:** SubTrack does not request the Android `INTERNET` permission and does not transmit, sync, upload, or sell any user data to external servers or third parties.
- **No Sensitive Credentials:** SubTrack never requests SMS, email, call-log, accessibility, or bank/card credentials (such as card numbers, CVVs, or UPI PINs). Payment labels are optional user-entered text descriptions only.

## 2. Analytics and Advertising
- SubTrack contains **no third-party analytics SDKs**, **no crash telemetry trackers**, and **no advertisements**.

## 3. Permissions
- **Notifications (`POST_NOTIFICATIONS`, Android 13+):** Requested only if you choose to enable renewal or trial-end reminders. Notifications are scheduled locally via Android `WorkManager` on a best-effort basis and can be revoked anytime in system settings.

## 4. Backups and Data Deletion
- **Manual Backups:** You may export or restore a JSON backup file to a destination of your choice using Android's Storage Access Framework (`CreateDocument` / `OpenDocument`). You control where backup files are saved and stored.
- **Cloud Auto Backup:** Android cloud backup is disabled (`android:allowBackup="false"`) so your local subscription database is never automatically uploaded to third-party cloud storage.
- **Deletion:** You can delete individual records or use **Settings → Delete All Local Data** at any time to permanently erase all local records and pending reminders from your device.

## 5. Disclaimers
- SubTrack helps you track manually entered subscriptions and reminders. It does not connect to merchants, process payments, guarantee billing dates, or automatically cancel subscriptions with third-party providers.

## 6. Contact
For questions or feedback regarding this Privacy Policy, please open an issue at:  
https://github.com/kumarpiyushv0/SubTrack/issues
