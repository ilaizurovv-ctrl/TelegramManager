# Telegram Manager

An independent Android messaging-app prototype inspired by familiar chat layouts. This project is not affiliated with Telegram.

## Current prototype

- Kotlin + Jetpack Compose
- Demo chat list and search
- Local in-memory demo conversations
- Bottom navigation placeholders
- Android APK build through GitHub Actions

## Build

Run the **Build Telegram Manager APK** workflow from the Actions tab. Download the `TelegramManager-debug-apk` artifact and extract `app-debug.apk`.

## Important

This first milestone is an offline UI prototype. It does not connect to Telegram, does not have user accounts, and does not send messages between devices. A backend, authentication, persistent storage, transport security, and abuse-prevention controls are required before real multi-user messaging.
