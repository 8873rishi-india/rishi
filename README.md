# RKRAJA Keyboard

A polished product website for RKRAJA Keyboard with an interactive QWERTY browser demo, responsive landing page, feature highlights, and installation CTA.

## Project layout

- `client/` — React/Vite website source
- `legacy/RKRAJAKeyboard/` — complete extracted Android project supplied for this build
- `server/` — starter server scaffold from the Manus web project

The native Android app now includes a settings screen, TXT import/check/remove, person-name sets, configurable `@` prefix, multiple-person `TAG ALL`, name/header controls, number-row and typing/paste toggles, 3–5 second tag delay, and a registered Android input method service.

## Run locally

```bash
pnpm install
pnpm dev:static
```

Then open `http://localhost:3000`.

To build the Android debug APK:

```bash
cd legacy/RKRAJAKeyboard
./gradlew assembleDebug
```

## Repository

This project is published to [github.com/8873rishi-india/rishi](https://github.com/8873rishi-india/rishi).
