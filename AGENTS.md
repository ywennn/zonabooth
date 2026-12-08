# AGENTS.md — Photobooth Android Native

## Project
Android-native photobooth application in Kotlin for event use: DSLR capture(Sony, Cannon, Fuji, DLL), photo composition, printing, local session storage, and cloud/QR delivery.

## Source of truth
Inspect the existing repository, Gradle files, requirements, and tests before editing. Do not assume dependencies, hardware capabilities, APIs, or features exist. Preserve unrelated user changes. Ask one focused question when a missing detail blocks a correct implementation.

## Architecture
- Separate presentation, domain, data, hardware adapters, and image processing.
- Keep business rules out of UI classes.
- Use interfaces at camera and printer boundaries.
- Keep vendor SDK types out of domain and UI layers.
- Follow the repository's existing module structure; do not introduce multi-module complexity without a reason.

## Product and reliability rules
- Keep operator/admin workflows distinct from visitor capture workflows.
- Save the original capture locally before processing, printing, or uploading.
- Print/upload/GIF/video failure must not invalidate the saved final photo.
- Treat live-view preview and full-resolution capture transfer as separate capabilities.
- Make sessions recoverable after app restart/process death.
- Design local-first; queue remote synchronization when offline.
- Never put service-role keys, private credentials, or secrets in the APK.

## DSLR compatibility — critical
- Never assume CameraX/Camera2 controls an arbitrary DSLR.
- Never assume USB OTG/PTP support guarantees shutter, live view, settings, or image transfer.
- Do not invent SDK methods, endpoints, supported models, or licensing terms.
- Before a real adapter, verify exact camera brand/model, firmware if relevant, tablet/Android version, connection type, official API/SDK, and Android compatibility.
- If the model is unknown, implement only vendor-neutral interfaces, capability reporting, fakes, and tests. Mark real integration as blocked pending model verification.

## Printer compatibility
Verify exact printer brand/model, connection, Android support, official SDK/protocol, and media size. Do not assume ESC/POS or Android Print Framework works. Use an interface and fake adapter until verified.

## Engineering
- Idiomatic Kotlin, null safety, cohesive classes, immutable state where practical.
- Explicit error handling; do not swallow exceptions.
- Explain dependencies before adding them.
- Do not casually change Gradle, AGP, Kotlin, JDK, or SDK versions.
- Never delete user data, keystores, signing files, or local configuration.
- Add/update tests for changed business logic and hardware contracts.
- Do not commit secrets or machine-specific paths.

## Required workflow
1. Inspect repository structure and git status.
2. Read nearby code and tests; search for existing implementations.
3. State intended change and affected files.
4. Implement the smallest complete change.
5. Run relevant tests/build checks when possible.
6. Report files changed, commands run, actual results, and unverified behavior.

## Definition of done
Affected code compiles or the blocker is stated; relevant tests are updated; hardware is not claimed verified unless tested on the actual device.
