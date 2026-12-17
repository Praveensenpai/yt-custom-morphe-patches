<div align="center">

# 🎵 Custom Morphe Patches

**Cleaner, lighter builds of YouTube, YouTube Music, Pocket FM, and Discord for Android.**

[![Latest Release](https://img.shields.io/github/v/release/Praveensenpai/yt-custom-morphe-patches?style=for-the-badge&color=cba6f7)](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/latest)
[![Android](https://img.shields.io/badge/Platform-Android-a6e3a1?style=for-the-badge&logo=android&logoColor=black)](https://morphe.software/)
[![License](https://img.shields.io/badge/License-GPL%20v3.0-89b4fa?style=for-the-badge)](LICENSE)

</div>

---

## 📲 Install in 3 Steps

1. Install **Morphe Manager** (plus **GmsCore** for YouTube/YT Music sign-in) from [morphe.software](https://morphe.software/).
2. Tap the button below on your phone to open Morphe Manager and add this source automatically:

   <a href="https://morphe.software/add-source?github=Praveensenpai/yt-custom-morphe-patches">
     <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
   </a>

   *(Or paste `https://github.com/Praveensenpai/yt-custom-morphe-patches` under **Settings → Sources → Add**.)*

3. Pick **YouTube Music `9.35.54`**, **YouTube `21.35.448`**, **Pocket FM `9.16.3`**, or **Discord `351.11`**, keep the default patches enabled, and tap **Patch**.

---

## 🎵 YouTube Music Lite

Pre-configured on first launch for pure, battery-friendly music listening:

- **🚫 Ad-Free & Upsell-Free:** Removes audio/video ads, popups, and Music Premium banners.
- **🎧 Audio-Only & High Quality:** Hides the Video switch, skips video streams, and defaults to **High** audio quality.
- **🧹 Clean Screens:** Hides Podcasts, Shorts, Music Video shelves, and Comments while keeping Home, Search, Library, Radio, Lyrics, and Related.
- **🖤 AMOLED Black + Extras:** Pure black OLED theme, background playback, SponsorBlock, Return YouTube Dislike, Sleep Timer, Crossfade, and external **Download** support (YTDLnis).

---

## 📺 YouTube Feed Filter

Private, on-device filtering that works whether you are signed in or logged out:

- **🚫 1-Tap Channel Blocking:** Tap **`Block <Channel>`** in any `⋮` video, Short, or channel menu.
- **🔍 Keyword & Regex Rules:** Hide unwanted topics across Home, Search, Up Next, Shorts, and Community Posts.
- **🎛️ Built-In Controls:** Manage toggles, search channels, or import/export your list under **Settings → Morphe → Feed Filter Settings**.

---

## 🎙️ Pocket FM Clean

Three practical patches built for Pocket FM `9.16.3` (`com.radio.pocketfm`):

- **🚫 Ad-Free Listening:** Blocks app-open, pre-roll, mid-roll, episode-transition, banner, and sponsored series ads without breaking episode autoplay.
- **⚡ Lighter & Tracker-Free:** Disables heavy background ad SDKs and blocks ad, analytics, and offerwall trackers.
- **🧹 Zero Nag Popups:** Hides app-rating prompts, purchase surveys, and promo popups. *(Server-locked VIP episodes remain unchanged.)*

---

## 💬 Discord Clean

Native privacy and nag cleanup for Discord (`com.discord`, `351.11 - Stable`):

- **🛡️ Telemetry & Ad-ID Trim:** Clears the Google Advertising ID and Install Referrer, disables touch-heatmap logging and telemetry rings, and blocks `/science`, Sentry, and AppsFlyer tracking.
- **🧹 Review & Upsell Declutter:** Suppresses Google Play review popups and disables native Tier-0 Nitro upsell banners inside the emoji picker.

---

<details>
<summary>Quick Notes</summary>

- **Customize anytime:** Adjust or disable any tweak inside the app under **Settings → Morphe**.
- **External downloads:** Tapping Download in YouTube Music Lite opens **YTDLnis** by default (customizable on `YTM Lite Defaults` before patching).
- **Full patch catalog:** Includes all upstream Morphe patches in [PATCHES.md](PATCHES.md). Build locally with `./gradlew buildAndroid`.

</details>

<div align="center">

[GNU General Public License v3.0](LICENSE) · Powered by [Morphe](https://morphe.software/)

</div>
