# Experimental mobile Lite patches

Amazon India Lite is off by default. It changes selected display surfaces; no login, OTP, payment, entitlement, anti-tamper, DRM or network authentication behavior is changed. Enable it only for the exact supported package/version. This is a development candidate, not a recommendation to perform sensitive transactions in a modified app.

| App | Package | Version | Input |
|---|---|---|---|
| Amazon India | `in.amazon.mShop.android.shopping` | `32.20.2.300` | Original arm64-v8a XAPK |

## MyJio Mobile Focus (withdrawn)

The opt-in patch from v1.5.0-dev.1 applied statically to MyJio 8.0.53, but the patched app displayed “Rooted device detected in MyJio” at login on an Android device where the official app works. The specific integrity check was not established. The patch and its extension have been removed from subsequent releases; do not install or use the old modified build. Use the official app or [Jio self-care](https://www.jio.com/selfcare/login/mobile/). No integrity or login controls were bypassed.

## Amazon India Lite

Hides the exact verified native Alexa-for-shopping search button and proactive cue, hides the Alexa variant of the shared bottom tab while retaining Rufus, and omits the specific Prime Video tile from the native menu. The current build uses the former miniTV icon for that Prime Video shortcut. No separate games/miniTV hook was verified; those and generic promotional sections remain untouched. Shopping, Amazon Now, Fresh, Pay and ordinary account/checkout routes are not altered by the patch.

Original Amazon India 32.20.2.300 base APK SHA-256 `190f23734925d114f1a318d74ac6e27cf43293c8ea6d15ff89d41d22f91918e6`; signature verified, cert SHA-256 `2f19adeb284eb36f7f07786152b9a1d14b21653203ad0b04ebbf9c73ab6d7625`. Morphe Desktop 2.9.0 successfully applied the exclusive patch to the original arm64 XAPK with validation, producing an unsigned rebuilt APK. Exactly four UI classes changed, and the resulting bytecode was inspected.

## Try Amazon India Lite in Morphe Manager

Enable pre-release patches for this source and refresh. If the source is still on a stable release, add [the dev metadata URL](https://raw.githubusercontent.com/Praveensenpai/yt-custom-morphe-patches/refs/heads/dev/patches-bundle.json) as a remote source. Enable experimental app versions and Expert mode, then choose Apps → Amazon India → Patch and manually select Amazon India Lite for version 32.20.2.300.

## Test status

- Static compilation, fingerprint validation and rebuilds do not verify runtime behavior.
- **NOT VERIFIED:** USB-connected physical Android phone and emulator are unavailable. Amazon login, payment, account, shopping, support, app launch and UI rendering have not been verified. Do not treat these as stable or bypass any integrity checks if the host app rejects the repackaged APK.
- Before publishing, verify both devices, all preserved navigation and error states, compatibility with the original app's security model, and absence of crashes. No personal account data or original APKs belong in the repository.
