# hotel-no-wifi-checkin

![arm64](https://img.shields.io/badge/ABI-arm64--v8a-lightgrey) ![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF) ![MIT](https://img.shields.io/badge/license-MIT-green)

## Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Policy reference](#policy-reference)
- [Build and run](#build-and-run)
- [See also](#see-also)

## Overview

Works with no signal at the lobby tablet and syncs decision results to your server whenever a connection appears.

Each decision goes into a small SQLite outbox. A WorkManager `CoroutineWorker` posts pending rows to your endpoint when the network is available, backs off on failure, and deletes rows only after a 2xx. Only the result and ids are sent, never an image.

## Architecture

```
  identify --> Outbox (SQLite) --> SyncWorker (WorkManager) --> your endpoint
                                          |
                              retry with backoff, delete only after 2xx
```

Files:

- `App.kt`
- `FaceSdk.kt`
- `MainActivity.kt`
- `Outbox.kt`
- `Policy.kt`
- `SyncWorker.kt`
- `Ui.kt`

## Policy reference

| Setting | Value | What it does |
|---|---|---|
| `Policy.MATCH` | 0.80 | similarity needed to count as the same guest |
| `Policy.LIVENESS` | 0.55 | liveness score needed before a match is even tried |
| `Policy.COOLDOWN_SEC` | 15 | seconds before the same guest can trigger again |
| `Policy.MAX_FAILS` | 3 | failed tries before it hands over to a person |

## Build and run

- **SDK:** Download the Android SDK from the FaceOnLive repo (https://github.com/FaceOnLive/Face-Recognition-SDK-Android) and copy the aar files into `app/libs/`.
- **Licence:** Copy `local.properties.example` to `local.properties` and set `face.license`. Licences are issued against a machine code (see `FaceSdk.machineCode`).
- **Build:** Android Studio Hedgehog or newer with JDK 17. Open the project and wait for the sync.
- **Device:** Run it on a real arm64 phone. The emulator camera is not good enough for liveness.
- **Try it:** Identify a photo with airplane mode on, then turn it off and watch the queue drain.

## See also

- Uses the FaceOnLive Android SDK for detection, templates, liveness and the on-device gallery. SDK repo: https://github.com/FaceOnLive/Face-Recognition-SDK-Android
- This app only does the face. For a full ID verification flow, take a look at https://github.com/faceonlive/idv-agent.
