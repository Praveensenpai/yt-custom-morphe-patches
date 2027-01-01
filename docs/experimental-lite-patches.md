# Experimental mobile Lite patches

Both patches are off by default. They change selected display surfaces of the original apps; no login, OTP, payment, entitlement, anti-tamper, DRM or network authentication behavior is changed. Enable only the patch for the exact supported package/version. This is a development candidate, not a recommendation to perform sensitive transactions in a modified app.

| App | Package | Version | Input |
|---|---|---|---|
| MyJio | `com.jio.myjio` | `8.0.53` (8053) | Original universal APK |
| Amazon India | `in.amazon.mShop.android.shopping` | `32.20.2.300` | Original arm64-v8a XAPK |

## MyJio Mobile Focus

Retains Mobile/account functionality. Filters explicitly matched optional English titles from home/display lists, collapses three identified native home banner layouts and empties dedicated news-brief lists. Unknown or localized titles and wholly optional lists remain visible rather than risk breaking native navigation. No theme replacement; the original resources and components are retained. This is a best-effort declutter, not a guaranteed mobile-only redesign or a removal of all mini-app code.

For arm64 devices, use Morphe Desktop's native library stripping option to keep `arm64-v8a` only. This is a device-specific optimization, not part of the UI patch and must not be enabled for other architectures.

Static developer test with the exact 8.0.53 APK: `MyJio Mobile Focus (experimental)` applied with Morphe Desktop 2.9.0 (`--exclusive --validate --unsigned --striplibs=arm64-v8a`). All seven exact display getters were found; five classes and three XML layouts were patched, the small extension was added, and the APK rebuilt successfully. Decoding the resulting APK confirmed all three XML roots have visibility gone, height 0dp and hidden accessibility descendants. The arm64-only unsigned candidate was 81,629,009 bytes (77.85 MiB) compared with the universal original's 137,315,849 bytes (130.95 MiB), about 40.6% smaller. Size reduction comes from architecture stripping, not deletion of core app code.

Original APK SHA-256: `228178f6178738ebc46538a287e01c89470de4515451ae14fd3dc859dd36a92c`; APK signature verified with Android apksig, certificate SHA-256 `fbbd7cc8e99bf58cdc03d6fc006b9dabfb5d2b7aea00b69dbcbc783a15aa455b`. Eleven filter assertions passed, including a fixture for the verified host getter contract. The original test input came from a public version-specific APK mirror; do not redistribute the APK.

## Amazon India Lite

Hides the exact verified native Alexa-for-shopping search button and proactive cue, hides the Alexa variant of the shared bottom tab while retaining Rufus, and omits the specific Prime Video tile from the native menu. The current build uses the former miniTV icon for that Prime Video shortcut. No separate games/miniTV hook was verified; those and generic promotional sections remain untouched. Shopping, Amazon Now, Fresh, Pay and ordinary account/checkout routes are not altered by the patch.

Original Amazon India 32.20.2.300 base APK SHA-256 `190f23734925d114f1a318d74ac6e27cf43293c8ea6d15ff89d41d22f91918e6`; signature verified, cert SHA-256 `2f19adeb284eb36f7f07786152b9a1d14b21653203ad0b04ebbf9c73ab6d7625`. Morphe Desktop 2.9.0 successfully applied the exclusive patch to the original arm64 XAPK with validation, producing an unsigned rebuilt APK. Exactly four UI classes changed, and the resulting bytecode was inspected.

## Test status

- Static compilation, fingerprint validation, rebuilds and isolated tests do not verify runtime behavior.
- **NOT VERIFIED:** USB-connected physical Android phone and emulator are unavailable. No login, payment, account, shopping, support, app launch or UI rendering tests have been performed. Do not treat these as stable or bypass any integrity checks if the host app rejects the repackaged APK.
- Before publishing, verify both devices, all preserved navigation and error states, compatibility with the original app's security model, and absence of crashes. No personal account data or original APKs belong in the repository.
