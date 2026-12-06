# WA Fake Call 2026

An offline Android app for scheduling clearly simulated incoming-call screens.

## Build
This project is configured for GitHub Actions. Upload the project to a GitHub repository.
The workflow at `.github/workflows/build.yml` builds a debug APK on every push.
Download the APK from the Actions run's Artifacts section.

## Permissions
- Notifications: to show the incoming-call notification.
- Alarms & reminders: for more reliable scheduled calls.
- Full-screen notifications: to show the incoming-call screen over the lock screen where Android allows it.

Android may restrict full-screen notifications depending on OS version, device manufacturer, and user settings.
