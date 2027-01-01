---
name: app-design
description: Owner-selected native-host design for app-specific declutter patches. Preserve target UI resource tokens and security-sensitive surfaces.
---

Source: MyJio 8.0.53 resources and owner-selected custom style.

# Native host design

Owner-selected custom style for the MyJio Lite patch: preserve the original MyJio interface and remove optional non-telecom surfaces. The patch collection targets several independent Android apps, so each target's existing design resources remain authoritative rather than importing an unrelated visual theme.

## MyJio 8.0.53

- Preserve existing native typography, styles, colors and shape resources. The inspected APK defines `@color/white` (`#FFFFFF`), `@color/black` (`#000000`), `@color/jio_blue` (`#357DDB`) and `@color/jio_light_blue` (`#8A8AFF`), and uses its bundled JioType font resources. Keep actual component-specific theme values intact; do not force these colors on unrelated screens.
- Reuse host spacing, component styles, icons, text appearance, layout direction, accessibility semantics and animation preferences. Do not create a new palette, fonts, gradients, cards or shadows.
- Keep Mobile data balance, plan validity, current/upcoming plans, usage, recharge/history, account management, linked accounts and support available. Remove only positively identified optional non-telecom UI; unrecognized content remains visible rather than risking core controls.
- Leave the original sign-in, account verification, payment, consent, safety and security flows untouched. Do not modify the appearance or behavior of these screens.
- Use no new UI assets or runtime libraries for decluttering. Existing app components and navigation remain intact; hide optional components only where safe, collapsing their layout space without modifying content access or transaction behavior.

## Other app-specific patches

For a declutter patch, retain the target app's native design and verified component hierarchy unless the owner expressly selects another style. A new theme or screen requires a project-specific design decision and documented tokens before implementation.
