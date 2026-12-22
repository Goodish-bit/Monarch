# Monarch Chess — Android Signing Fingerprints

Use these exact SHA-1 and SHA-256 certificate fingerprints when registering the Android app in **Firebase Console → Project Settings → Your apps → Monarch Chess (`com.aistudio.monarchchess.qkvtrm`)** or Google Cloud OAuth credentials.

| Field | Value |
| --- | --- |
| **App Name** | Monarch Chess |
| **Application ID** | `com.aistudio.monarchchess.qkvtrm` |
| **SHA-1** | `55:2F:EB:BB:9D:0A:C0:F6:FD:43:08:F1:96:DB:2E:70:B7:C9:D5:29` |
| **SHA-256** | `9C:7E:AA:1E:4E:12:84:26:96:55:CB:2B:7D:33:E6:EF:51:2F:34:3A:6A:CD:C5:28:6D:7F:03:D5:82:2B:49:A2` |

## GitHub Actions Setup
- Ensure repository secrets `DEBUG_KEYSTORE_BASE64` and `GOOGLE_SERVICES_JSON` are configured before triggering `.github/workflows/build-apk.yml`.
- Artifact builds automatically print and summarize these fingerprints in `GITHUB_STEP_SUMMARY`.
