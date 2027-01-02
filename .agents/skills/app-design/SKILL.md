---
name: app-design
description: Owner-selected native-host design for app-specific declutter patches. Preserve target UI resource tokens and security-sensitive surfaces.
---

Source: owner-selected native host style.

# Native host design

Owner-selected native host design for app-specific declutter patches. Each target's existing design resources remain authoritative rather than importing an unrelated visual theme.

- Preserve host typography, spacing, colors, shape resources, icons and accessibility semantics.
- Hide only positively identified optional display components. Preserve unknown content and core navigation.
- Keep existing sign-in, account verification, payment, consent, safety and security flows untouched.
- Reuse existing components without new UI assets or runtime libraries for decluttering.
- A new theme or screen requires a project-specific design decision and documented tokens before implementation.
