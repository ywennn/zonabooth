---
name: testing-debugging
description: Diagnose Kotlin, Android, Gradle, build, runtime, and test failures and verify fixes.
---
# Testing and Debugging
Read `AGENTS.md`. Diagnose from the first meaningful failure in the actual output, not merely `BUILD FAILED`. Inspect wrapper, AGP, Kotlin, JDK, SDK, and plugin versions before suggesting upgrades. Distinguish configuration, dependency resolution, compilation, packaging, runtime, and hardware errors.
Use the narrowest safe reproduction. Explain cause/evidence before risky edits. Change one causal factor at a time and rerun the failing command. Never blindly upgrade toolchains or delete caches, project files, keystores, signing configs, or user data. Report root cause or ranked hypotheses, evidence, exact changes/commands, verification, and uncertainty.
