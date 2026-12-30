<div align="center">

<img src="./.github/assets/logo.png" alt="Exa logo" width="80"/>

# Exa

### A manga reader with a liquid glass look
Discover and read manga, webtoons, comics and more on your Android device.

[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-0066CC)](./LICENSE)
[![Based on Mihon](https://img.shields.io/badge/based%20on-Mihon-0066CC)](https://github.com/mihonapp/mihon)

<img src="./.github/assets/screenshots.jpg" alt="Manga details, library, browse, filters, reader and calendar in light and dark" width="800"/>

</div>

Exa takes everything [Mihon](https://github.com/mihonapp/mihon) can do and gives it a new interface. It is an independent
project: it isn't made, endorsed or supported by the Mihon team.

## Features

What Exa adds:

* Floating glass bars and buttons, with a choice of liquid, frosted or solid glass
* Manga details with an edge to edge cover that sets the colors of the page
* A redesigned chapter list, library, browse, updates, history, reader menu and settings
* A bar above the tabs to continue the last chapter with one tap

What comes from Mihon:

* A configurable reader with several viewers, reading directions and other settings
* Reading from extensions and from local files, with downloads for reading offline
* Tracking with [MangaBaka](https://mangabaka.org), [MyAnimeList](https://myanimelist.net/), [AniList](https://anilist.co/),
  [Kitsu](https://kitsu.app/), [MangaUpdates](https://mangaupdates.com), [Shikimori](https://shikimori.one),
  [Bangumi](https://bgm.tv/) and [Hikka](https://hikka.io/)
* Categories, scheduled library updates, light and dark themes, and backups

Exa requires Android 8.0 or higher. The full glass effect needs Android 13; older versions get a simpler look. It installs
next to Mihon, and can restore a Mihon backup.

## Building

You need JDK 21 or higher and the Android SDK.

```
./gradlew assembleRelease
```

The APKs end up in `app/build/outputs/apk/release`. See the [contributing guide](./CONTRIBUTING.md) before sending changes.

## Credits

* **[Mihon](https://github.com/mihonapp/mihon)**, by the Mihon Open Source Project and
  [its contributors](https://github.com/mihonapp/mihon/graphs/contributors), is the app Exa is built on. This repository keeps
  its full commit history. If you enjoy Exa, consider [supporting Mihon](https://opencollective.com/mihon/contribute).
* **Tachiyomi**, started by Javier Tomás, is the app Mihon continues.
* **[Square](https://github.com/Lelonio/Square)** inspired the liquid glass design. Exa contains none of its code.
* **[Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)** and Shapes, by Kyant, draw the glass.
* **[Inter](https://github.com/rsms/inter)**, by The Inter Project Authors, is the typeface, under the SIL Open Font License 1.1.

The licenses of all libraries are listed in the app under More → About → Open source licenses.

## Disclaimer

The developers of this application do not have any affiliation with the content providers available, and this application
hosts zero content. See the [privacy policy](./PRIVACY.md) for what the app connects to.

## License

<pre>
Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project
Copyright © 2026 Exa contributors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
</pre>
