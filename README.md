# Praveensenpai YT Filter Patches

Custom channel, keyword/regex, and Shorts feed filter patches for YouTube built on [Morphe](https://morphe.software/) to run alongside the official Morphe YouTube patches.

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

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release. -->

#### Patch details are generated automatically on the first release.

<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`
- The built patch bundle is written to `patches/build/libs/patches-*.mpp`
- Patch alongside official Morphe patches using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more details.

## License

Praveensenpai YT Filter Patches are licensed under the [GNU General Public License v3.0](LICENSE).
