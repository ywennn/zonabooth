---
name: image-processing
description: Implement photobooth photo composition, frame templates, crop rules, JPEG export, GIF, or video processing.
---
# Image Processing
Read `AGENTS.md` and inspect the current pipeline. Verify requirements for print dimensions/DPI, pixel dimensions, aspect ratio, frame alpha, photo slots, crop/fill rules, EXIF orientation, color profile, JPEG quality, and tablet memory limits. Do not invent unspecified production values.
Preserve the original camera file unchanged. Use a deterministic pipeline (decode, orient, crop/fit, compose layers, render, encode, save). Avoid unnecessary full-resolution bitmap copies. Make output writes recoverable. GIF/video are derivatives; their failure must not invalidate the final still image. Test orientations, crop behavior, transparent overlays, output dimensions, and failure paths.
