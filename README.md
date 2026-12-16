# Praveensenpai YT Filter Patches

Custom channel, keyword/regex, and Shorts feed filter patches for YouTube built on [Morphe](https://morphe.software/), automatically bundled with the latest official Morphe Patches for one-click install in Morphe Manager.

> **Work logged in or logged out:** Rules are stored locally on device and filter Home, Search, Up Next, Shorts, and Community Posts regardless of Google account sign-in status.

## Features

- **Custom Feed Filter Hub (`Feed Filter Settings`):** Native dark-themed YouTube settings screen with quick toggles for Home & Up Next, Search Results, Shorts shelves & player, and Community Posts.
- **Channel Blocking:** Block by channel ID (`UC...`), `@handle`, channel URL, or display name — with live unauthenticated YouTube Channel Search, a Recently Seen picker, and JSON file/URL/clipboard import & export.
- **Keyword & Regex Blocking:** Plain case-insensitive keywords plus `/regex/flags` rules matched against video titles, channel names, and handles.
- **Quick Block Flyout Menu:** `Block <Channel>` / `Unblock <Channel>` directly inside video card `⋮` menus, Shorts `⋮` menus, and channel page `⋮` overflow sheets.

### How to use these patches in Morphe Manager

Click the button below, or manually add this repository URL as a patch source in Morphe Manager: `https://github.com/Praveensenpai/yt-custom-morphe-patches`

<a href="https://morphe.software/add-source?github=Praveensenpai/yt-custom-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/Praveensenpai/yt-custom-morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**314 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 94 | `experimental 2026.50.0`, `experimental 2026.49.0`, `experimental 2026.48.2`, `2026.40.0`, `2026.24.0`, `2026.10.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
| 2 | [**YouTube**](PATCHES.md#youtube-comgoogleandroidyoutube) | 144 | `experimental 21.49.128`, `experimental 21.47.485`, `experimental 21.46.524`, `21.35.448`, `21.28.208`, `21.23.492`, `20.26.46` | [`com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube) |
| 3 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 71 | `experimental 9.50.51`, `experimental 9.49.54`, `experimental 9.44.56`, `9.35.54`, `9.15.51` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
| 4 | [**Universal**](PATCHES.md#universal) | 5 | — | — |
<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`
- The built patch bundle is written to `patches/build/libs/patches-*.mpp`
- Patch alongside official Morphe patches using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more details.

## License

Praveensenpai YT Filter Patches are licensed under the [GNU General Public License v3.0](LICENSE).
