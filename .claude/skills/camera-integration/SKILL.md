---
name: camera-integration
description: Design, implement, test, or troubleshoot DSLR connection, tethered capture, live view, camera settings, and image transfer.
---
# DSLR Camera Integration
Read `AGENTS.md`. A real vendor integration requires exact camera brand/model, firmware if relevant, tablet model/Android version, connection (USB/OTG, Wi-Fi, wired LAN), required features, and official SDK/API documentation proving Android support.
Never assume brand-wide compatibility. Live view is distinct from full-resolution image transfer. USB Host/OTG does not prove DSLR protocol support. UVC webcam support is not DSLR tethering. Do not assume CameraX/Camera2 controls arbitrary DSLR bodies or that PTP alone provides every feature.
If model/API compatibility is unknown, implement only vendor-neutral contracts, capability reporting, fake adapters, and tests; clearly mark real integration blocked. Do not invent endpoints, SDK calls, permissions, or supported models. Handle disconnects, timeouts, duplicate capture, transfer failures, and lifecycle interruptions.
