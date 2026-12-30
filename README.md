<div align="center">

# Custom Morphe Patches

Choose what appears in YouTube, YouTube Music, Pocket FM and Discord on Android.

[![Download patches](https://img.shields.io/badge/Download_patches-89b4fa?style=flat&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/latest) [![Get help](https://img.shields.io/badge/Get_help-cba6f7?style=flat&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/yt-custom-morphe-patches/issues)

</div>

## Get started

Install [Morphe Manager](https://morphe.software/) on your phone. In **Settings > Sources > Add**, paste this address.

```text
https://github.com/Praveensenpai/yt-custom-morphe-patches
```

## Try it out

Select an app and a supported version. Review the changes before you tap **Patch**. For YouTube sign-in, install GmsCore from the Morphe site.

<details>
<summary>YouTube Music</summary>

Pre-configured on first launch for pure, battery-friendly music listening:

- **Ad-Free & Upsell-Free:** Removes audio/video ads, popups, and Music Premium banners.
- **Audio-Only & High Quality:** Hides the Video switch, skips video streams, and defaults to **High** audio quality.
- **Clean Screens:** Hides Podcasts, Shorts, Music Video shelves, and Comments while keeping Home, Search, Library, Radio, Lyrics, and Related.
- **AMOLED Black + Extras:** Pure black OLED theme, background playback, SponsorBlock, Return YouTube Dislike, Sleep Timer, Crossfade, and external **Download** support (YTDLnis).

</details>

<details>
<summary>YouTube feed filters</summary>

Private, on-device filtering that works whether you are signed in or logged out:

- **1-Tap Channel Blocking:** Tap **`Block <Channel>`** in any `⋮` video, Short, or channel menu.
- **Keyword & Regex Rules:** Hide unwanted topics across Home, Search, Up Next, Shorts, and Community Posts.
- **Built-In Controls:** Manage toggles, search channels, or import/export your list under **Settings → Morphe → Feed Filter Settings**.

</details>

<details>
<summary>Pocket FM</summary>

Three practical patches built for Pocket FM `9.16.3` (`com.radio.pocketfm`):

- **Ad-Free Listening:** Blocks app-open, pre-roll, mid-roll, episode-transition, banner, and sponsored series ads without breaking episode autoplay.
- **Lighter & Tracker-Free:** Disables heavy background ad SDKs and blocks ad, analytics, and offerwall trackers.
- **Zero Nag Popups:** Hides app-rating prompts, purchase surveys, and promo popups. *(Server-locked VIP episodes remain unchanged.)*

</details>

<details>
<summary>Discord</summary>

Native privacy and nag cleanup for Discord (`com.discord`, `351.11 - Stable`):

- **Telemetry & Ad-ID Trim:** Clears the Google Advertising ID and Install Referrer, disables touch-heatmap logging and telemetry rings, and blocks `/science`, Sentry, and AppsFlyer tracking.
- **Review & Upsell Declutter:** Suppresses Google Play review popups and disables native Tier-0 Nitro upsell banners inside the emoji picker.

<details>
<summary>Quick Notes</summary>

- **Customize anytime:** Adjust or disable any tweak inside the app under ** Settings → Morphe**.
- **External downloads:** Tapping Download in YouTube Music Lite opens ** YTDLnis** by default (customizable on `YTM Lite Defaults` before patching).
- **Full patch catalog:** Includes all upstream Morphe patches in [PATCHES.md](PATCHES.md). Build locally with `./gradlew buildAndroid`.

</details>

<div align="center">

[GNU General Public License v3.0](LICENSE) · Powered by [Morphe](https://morphe.software/)

</div>

</details>

[License](LICENSE)
