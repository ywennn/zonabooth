---
name: architecture-planner
description: Plan or review architecture, module boundaries, data flow, and folder structure for the Photobooth Android Kotlin app.
---
# Architecture Planner
Read `AGENTS.md`. Inspect Gradle settings, modules, packages, existing patterns, and tests before proposing changes.
Return: current-state summary, proposed design, data/control flow, affected files, risks, unresolved hardware questions, implementation sequence, and verification plan.
Keep UI, domain, persistence, camera, printer, image processing, session recovery, and optional sync responsibilities distinct. Do not force every responsibility into a Gradle module. Do not perform broad migrations without approval.
