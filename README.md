<div align="center">

# Custom Morphe Patches

**Cleaner, lighter builds of YouTube, YouTube Music, Pocket FM, and Discord for Android.**

[![Download Latest](https://img.shields.io/badge/Releases-Latest_Release-89b4fa?style=for-the-badge&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/latest)
[![Quick Start](https://img.shields.io/badge/Quick_Start-Install-a6e3a1?style=for-the-badge&logo=android&logoColor=1e1e2e)](#quick-start)
[![Report Issue](https://img.shields.io/badge/Support-Issues-f38ba8?style=for-the-badge&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/yt-custom-morphe-patches/issues)

![Release](https://img.shields.io/github/v/release/Praveensenpai/yt-custom-morphe-patches?style=flat-square&color=cba6f7)
![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=black)
![License](https://img.shields.io/badge/License-GPL--3.0-89b4fa?style=flat-square)

</div>

---

## <img src="https://api.iconify.design/lucide/sparkles.svg?color=%23cba6f7" width="18" height="18" align="absmiddle" /> What's Included

| | App | What changes |
| :---: | :--- | :--- |
| <img src="https://api.iconify.design/lucide/music.svg?color=%23cba6f7" width="16" height="16" /> | **YouTube Music Lite** | Ad-free, audio-only high quality, AMOLED black, SponsorBlock, and hides Shorts/Podcasts. |
| <img src="https://api.iconify.design/lucide/filter.svg?color=%2389b4fa" width="16" height="16" /> | **YouTube Feed Filter** | One-tap channel blocking plus private keyword filters across Home, Search, and Shorts. |
| <img src="https://api.iconify.design/lucide/headphones.svg?color=%23a6e3a1" width="16" height="16" /> | **Pocket FM Clean** | Removes ads, heavy trackers, and nag popups without breaking autoplay. |
| <img src="https://api.iconify.design/lucide/message-circle.svg?color=%23f9e2af" width="16" height="16" /> | **Discord Clean** | Trims telemetry, advertising IDs, review prompts, and Nitro upsell banners. |

### Experimental development patch

Amazon India Lite is opt-in, not yet verified on Android devices or included in a stable release.

| App | Target version | Scope |
|---|---|---|
| Amazon India Lite | `32.20.2.300` | Hides verified Alexa shopping controls/cues and the video shortcut; retains Shopping, Now, Fresh and Pay. |

MyJio Mobile Focus was withdrawn after the patched app failed login with a device integrity warning. Use the official MyJio app or [Jio self-care](https://www.jio.com/selfcare/login/mobile/).

Read [testing status, limitations and instructions](docs/experimental-lite-patches.md) before using a preview bundle. Account, login, checkout and payment changes are out of scope.

---

## <img src="https://api.iconify.design/lucide/download.svg?color=%2389b4fa" width="18" height="18" align="absmiddle" /> Quick Start

1. Install **Morphe Manager** (plus **GmsCore** for YouTube/YT Music sign-in) from [morphe.software](https://morphe.software/).
2. Tap below on your phone to add this source automatically:

<div align="center">
  <a href="https://morphe.software/add-source?github=Praveensenpai/yt-custom-morphe-patches">
    <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="46" />
  </a>
</div>

3. Pick **YouTube Music `9.35.54`**, **YouTube `21.35.448`**, **Pocket FM `9.16.3`**, or **Discord `351.11`**, keep defaults enabled, and tap **Patch**.

For the experimental Amazon patch, enable pre-release patches and experimental app versions for this source, then choose Apps → Amazon India → Patch in Expert mode. Select Amazon India Lite manually and use version `32.20.2.300`. The Sources patch list is a catalog, not patch selection.

<details>
<summary>Notes and full patch list</summary>

- Tweak any option later inside the app under **Settings -> Morphe**.
- See all upstream Morphe patches in [PATCHES.md](PATCHES.md). Build locally with `./gradlew buildAndroid`.

</details>

---

## License

GPL-3.0 License · Powered by [Morphe](https://morphe.software/)
