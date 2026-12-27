# Pixiv Downloader (Android 16 / API 36)

Port of PixivDownloader.py (PyQt6) to Kotlin + Jetpack Compose. Same look and feel as XDownloader_Android16.

## Build
Push to GitHub: the included workflow (.github/workflows/build-apk.yml) builds a debug APK
(Actions tab > run > Artifacts > PixivDownloader-debug-apk). Or open in Android Studio.

## Use
1. Get your Pixiv **PHPSESSID** cookie (log in to pixiv.net, then browser dev tools > Cookies > pixiv.net >
   PHPSESSID; on Firefox for Android the "Cookie-Editor" add-on shows it). Paste it in the app, tap **Save**.
2. Paste (or share / copy) a Pixiv artwork URL or an i.pximg.net image URL.
3. Pick Content Type (Auto-detect works), image output options, or Ugoira speed, then tap **Download**.
4. Files land in Downloads/PixivDownloader, same layout as the desktop app:
   - `Images/<title> (<id>)/<id>_p0.png ...`
   - `MP4_OUTPUT/<title> (<id>)/<title> (<id>).mp4`
   - `pixiv_downloader_history.log` (one "url|format" line per finished download; a repeat is blocked)
   Duplicate names get _1, _2, ... suffixes.
   The history log can also be an existing file of yours: tap **Pick existing history file** and choose it
   (Android only lets the app edit files it created, so this is how it gets access to any other .log).
   The app then reads and updates that exact file; **Use the app's own history file instead** goes back.

## Desktop -> Android mapping
- requests (ajax API)          -> OkHttp, same endpoints (illust, pages, ugoira_meta) + PHPSESSID cookie
- config_token.json            -> app-private SharedPreferences
- Pillow resize/convert        -> Bitmap scale + compress (JPEG/PNG/WEBP, quality, Auto/Width/Height/Both)
- zipfile + ffmpeg (libx264)   -> ZipFile + MediaCodec/MediaMuxer (H.264, 15 Mbit/s, 60 FPS, yuv420p, MP4)
- aria2c option                -> dropped (no Android equivalent; plain streaming download is used)
- rename_files_in_pixiv_downloads -> video is written directly as "<title> (<id>).mp4"
- Clipboard monitor            -> checks clipboard on app focus + Android Share target
- yt-dlp / ffmpeg binaries     -> not needed, so the APK is much smaller than the X app

## Small deliberate differences from the script
- Auto-detect really detects Ugoira (illustType == 2); in the script "Auto" always meant Image.
- Animation Speed plays the content at the stated FPS. (The script's setpts=60/fps factor actually slowed it
  by that factor, e.g. "15 FPS" came out at ~3.75 FPS.)
- Default quality is 95 (the script intended 95 but 95 wasn't in its list, so it fell back to 50).
- Resize fields are validated up front; the PHPSESSID is not sent to the image CDN.
