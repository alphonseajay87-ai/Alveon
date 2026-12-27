# ALVéON TV (Android TV / Google TV app)

The app shows the ALVéON site made for a TV remote, plus your Jellyfin library in its own single row at the top
("Jellyfin", with a Reload button). Jellyfin titles are never mixed into the streaming rows.

## Get the APK (built for free by GitHub)
1. Create a new PRIVATE repository on GitHub and upload everything in this folder.
   The hidden folder `.github/workflows/build-apk.yml` must be uploaded too. If it did not upload, click
   Add file > Create new file, name it `.github/workflows/build-apk.yml` and paste the text from BUILD-APK-WORKFLOW.txt.
2. Open the Actions tab > "Build Alveon APK" > Run workflow. Wait about 5 minutes.
3. Open the finished run, download the file "Alveon-apk" (a zip), unzip it: Alveon.apk is the app.

## Install on the TV
Use the "Downloader" app on the TV (type the link of the apk), or copy it to a USB stick, or `adb install Alveon.apk`.
Allow "install unknown apps" when the TV asks.

## First start
1. Enter the code (0510), the app opens straight on Alphie.
2. Remote: profile menu > Jellyfin settings. The server address is already `http://192.168.1.55:8096` and the username `alpho`;
   the password is already filled in (it is stored in this project, so keep the repository private).
   The TV must be on the same Wi-Fi as the laptop, and Jellyfin must be running. `localhost` does not work on a TV.
3. The Jellyfin row appears at the top of Home. "Reload Jellyfin" tells the server to scan for new files and refreshes the row.

## Remote control
- Arrows / OK move around the menus. Back goes back.
- While a streaming player is open a round pointer appears: arrows move it, OK clicks (use it for play, fullscreen, and the source box).
- Jellyfin movies and episodes open a native player (arrows, OK for pause, Back to leave). If a file cannot play as it is, the app
  asks Jellyfin to convert it automatically.

## Bbox (Bouygues Telecom) and other Android TV boxes
The Bbox Miami and Bbox Smart TV run Android TV, so this app is built as a normal Android TV app (Android 7 or newer, shows in the
Apps list with its own banner, works with the Bbox remote). It does not need Google Play to run.
- Install: the easiest way is the free "Downloader" app from the Play Store on the Bbox (type the link of the apk). Otherwise
  use ADB: Settings > Device preferences > About > press "Build" 7 times > Developer options > enable debugging, then
  `adb connect <ip of the Bbox>:5555` and `adb install Alveon.apk`. If your Bbox firmware blocks installing apps from outside the
  Play Store, the app cannot be installed on it.
- If the app opens with a message about the "web engine", update "Android System WebView" in the Play Store (version 84 or newer is needed).
- On weaker boxes the lists show 72 titles at a time with a "Show more" button, and posters load a little slower.
