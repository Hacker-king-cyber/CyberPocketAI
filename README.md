# CyberPocketAI

Cyber Pocket AI Android Security Toolkit (Kotlin + Jetpack Compose).

## Current features
- Native dashboard and dark cybersecurity UI with edge-to-edge system bar handling
- Current Wi-Fi connection information where Android permissions/device restrictions allow
- Permission request scaffolding for Wi-Fi and Bluetooth (tracked separately)
- Defensive security checklist
- UI placeholders for BLE scanning, authorized local-network discovery, and reports

## Important limitations
This starter is not yet a full penetration-testing toolkit. BLE scanning, network discovery, and report export are not implemented in this initial version. Wi-Fi scan results and some identifiers are restricted by Android version, device policy, and permissions. Only use future scanning features on devices/networks you own or are authorized to test.

## Build
Open this folder in Android Studio, allow Gradle sync, then choose:
**Build > Build Bundle(s) / APK(s) > Build APK(s)**, or run:

```bash
gradle assembleDebug
```

Application ID: `com.cyberpocket.ai`
