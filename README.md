<div align="center">

# 🎵 YouTube & YT Music Lite — Custom Patches

**Clean, distraction-free YouTube and an ultra-light, audio-only YouTube Music.**  
No ads, no Shorts clutter, no podcasts pushed into your music — ready in minutes with **Morphe Manager**.

[![Latest Release](https://img.shields.io/github/v/release/Praveensenpai/yt-custom-morphe-patches?style=for-the-badge&color=cba6f7)](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/latest)
[![Platform](https://img.shields.io/badge/Platform-Android-a6e3a1?style=for-the-badge&logo=android&logoColor=black)](https://morphe.software/)
[![App Support](https://img.shields.io/badge/Apps-YouTube%20%26%20YT%20Music-89b4fa?style=for-the-badge&logo=youtube&logoColor=white)](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/latest)
[![License](https://img.shields.io/badge/License-GPL%20v3.0-f38ba8?style=for-the-badge)](LICENSE)

<br>

<a href="https://morphe.software/add-source?github=Praveensenpai/yt-custom-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="52">
</a>

<br><br>

[📲 Easy Setup](#-easy-3-step-install) • [🎵 YouTube Music Lite](#-youtube-music-lite) • [📺 YouTube Feed Filter](#-youtube-feed-filter) • [❓ FAQ](#-quick-faq)

</div>

---

> [!TIP]
> **One Source, Everything Included**  
> You do not need to juggle multiple patch sources. Adding this single source gives you our **YouTube Feed Filter** and **YouTube Music Lite** experience together with all essential ad-blocking, SponsorBlock, AMOLED dark theme, and Google sign-in support already pre-bundled.

---

## 📲 Easy 3-Step Install

No coding or computer required — everything happens right on your Android phone:

```text
┌──────────────────────────┐     ┌──────────────────────────┐     ┌──────────────────────────┐
│  1️⃣  Get Morphe Manager   │ ──▶ │  2️⃣  Tap "Add to Morphe"  │ ──▶ │  3️⃣  Patch & Install APK │
│  Install Morphe Manager  │     │  Adds this patch source  │     │  Pick YT or YT Music APK │
│  + GmsCore (for sign-in) │     │  automatically in 1 tap  │     │  & tap Patch!            │
└──────────────────────────┘     └──────────────────────────┘     └──────────────────────────┘
```

1. **Install Morphe Manager:** Download **Morphe Manager** (and **GmsCore / microG** when prompted so you can sign in to your Google account) from [morphe.software](https://morphe.software/).
2. **Add This Source:** Tap the **Add to Morphe** button above — or inside Morphe Manager go to **Settings → Sources → Add** and paste:
   ```text
   https://github.com/Praveensenpai/yt-custom-morphe-patches
   ```
3. **Patch Your App:**
   - **For YouTube Music Lite:** Select **YouTube Music `v9.35.54`** (recommended), keep the default patches enabled, tap **Patch**, and install.
   - **For Clean YouTube:** Select **YouTube `v21.35.448`** (recommended), keep the default patches enabled, tap **Patch**, and install.

---

## 🎵 YouTube Music Lite

Built to turn YouTube Music into a fast, battery-friendly, pure-music player out of the box — **no manual tweaking required on first launch.**

| What You Get | How It Helps |
|---|---|
| **🚫 Zero Ads & Zero Upsells** | Blocks audio/video ads, full-screen popups, and all *"Get Music Premium"* banners across Home, Search, and Library. |
| **🎧 Pure Audio-Only Mode** | Hides the Song/Video switcher and skips downloading heavy video streams or animated canvas loops — only high-quality audio plays. |
| **🔊 High Quality Pre-Selected** | Automatically sets Mobile & Wi-Fi audio quality to **High** (`High bitrate` Opus/AAC) and removes mobile-data throttling on first launch. |
| **🧹 Clean Home, Search & Library** | Strips out Podcasts, Episodes, Shorts, Music Video carousels, Comments, and Merch/Ticket cards while keeping **Home, Explore, Search, Library, Radio, Lyrics, and Related**. |
| **🖤 AMOLED Black + Ambient Glow** | Pure `#000000` black theme for OLED battery savings with crisp album art and subtle ambient player colors. |
| **⏭️ Smart Playback Extras** | Background & screen-off playback, **SponsorBlock** auto-skip for non-music segments, **Synced Lyrics**, **Return YouTube Dislike**, **Sleep Timer**, **Crossfade**, and **YTDLnis** external download support. |

---

## 📺 YouTube Feed Filter

Take control of your YouTube recommendations whether you are **signed in or logged out**. All filter rules live privately on your device.

- **🎛️ Built-In Filter Hub (`Feed Filter Settings`):** Toggle filtering cleanly for **Home & Up Next**, **Search Results**, **Shorts**, and **Community Posts** straight from YouTube Settings.
- **🚫 1-Tap Channel Blocking:** Open the `⋮` menu on any video, Short, or channel page and tap **`Block <Channel>`** — blocked channels disappear across Home, Search, and Up Next immediately.
- **🔍 Smart Keyword & Regex Rules:** Hide topics you never want to see using plain keywords or `/regex/` patterns matched against titles and channel names.
- **🔎 Built-In Channel Picker & Backup:** Search channels directly inside settings, pick from channels you scrolled past recently, or import/export your blocklist anytime as JSON.

---

## ❓ Quick FAQ

<details>
<summary><b>How do I download songs for offline use in YouTube Music Lite?</b></summary>

Tapping **Download** automatically hands the track off to an external downloader app (**YTDLnis** by default, or **Seal** if configured in patch options) so you can save clean MP3/M4A/Opus files directly to your phone.

</details>

<details>
<summary><b>Why is GmsCore required for Google sign-in?</b></summary>

Patched apps use a different package ID so they can coexist safely alongside official Google apps. **GmsCore** provides the lightweight bridge that lets you sign in with your Google account for synced playlists, likes, and subscriptions.

</details>

<details>
<summary><b>Can I turn individual tweaks back on or off later?</b></summary>

Yes! Open the app's **Settings → Morphe** (or **Settings → Morphe → Feed Filter Settings** in YouTube) at any time to customize themes, SponsorBlock, layout visibility, or filter rules.

</details>

<details>
<summary><b>For developers & curious power users</b></summary>

- This bundle also includes all upstream Morphe patches cleanly merged into one `.mpp` archive. Browse the full technical catalog in [PATCHES.md](PATCHES.md).
- To build locally from source, run `./gradlew buildAndroid` — the compiled bundle is saved under `patches/build/libs/patches-*.mpp`.

</details>

---

<div align="center">

Licensed under the [GNU General Public License v3.0](LICENSE) · Built on [Morphe](https://morphe.software/)

</div>
