---
name: code-review
description: Review current code changes for correctness, regressions, security, performance, architecture, and missing tests without editing files.
---
# Code Review
Read `AGENTS.md`. Review actual diff and surrounding code. Do not edit unless asked.
Prioritize correctness, data loss/session recovery, secrets/access control, hardware disconnects and duplicate operations, concurrency/lifecycle/memory, architecture consistency, and missing tests.
Photobooth checks: original photo preserved; session recoverable; print/upload failure cannot lose final image; capabilities checked; vendor SDK isolated; private credentials absent from APK; QR access controlled/expiring.
Report findings highest severity first with file/line, impact, and concrete fix. If none, say so and state what was not verified. Avoid speculative findings.
