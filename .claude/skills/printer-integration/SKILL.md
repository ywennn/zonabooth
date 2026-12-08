---
name: printer-integration
description: Design, implement, test, or troubleshoot event photo printer connectivity, media settings, print jobs, and status.
---
# Printer Integration
Read `AGENTS.md`. Verify exact printer brand/model, connection, Android compatibility, official SDK/protocol, paper/media size, and required print format before real integration. Do not assume ESC/POS, Bluetooth printing, or Android Print Framework works.
Keep printer operations behind an interface. Model connection/capabilities/job status/errors. Provide a fake printer for development. Keep vendor SDK types inside adapter. Prevent accidental duplicate jobs where feasible. A print failure must not delete the saved final photo. State clearly what is simulated versus physically tested.
