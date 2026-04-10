# PhotosAlbum

`PhotosAlbum` is a simple Android photo album app built with Java and Gradle. It lets you create albums, import photos from the Android document picker, tag photos, move photos between albums, and browse photos inside each album.

## Features

- Create, rename, and delete albums
- Add photos from the Android file picker
- View photos in a grid
- Open an individual photo and browse next/previous
- Add and remove tags on a photo
- Filter album photos by tag name and tag value
- Move a photo from one album to another
- Persist album data in internal app storage

## Tech Stack

- Java
- Android SDK
- Gradle
- AndroidX
- Material Components

## Requirements

- macOS, Windows, or Linux with Android Studio installed
- JDK 17
- Android SDK with API 33 installed
- Gradle wrapper included in the repo

## Project Setup

If you are on macOS and using Homebrew, install JDK 17 with:

```bash
brew install openjdk@17
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
echo 'export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"' >> ~/.zshrc
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc
```

Create a `local.properties` file in the project root if it does not already exist:

```properties
sdk.dir=/Users/your-username/Library/Android/sdk
```

## Build

From the project root:

```bash
cd /Users/ariqserazi/Projects/photoalbum
./gradlew assembleDebug
```

If the build succeeds, the debug APK will be generated at:

[`app/build/outputs/apk/debug/app-debug.apk`](/Users/ariqserazi/Projects/photoalbum/app/build/outputs/apk/debug/app-debug.apk)

## Run

### Option 1: Android Studio

1. Open Android Studio
2. Open the project folder:
   `/Users/ariqserazi/Projects/photoalbum`
3. Start an Android emulator from Device Manager, or connect a physical Android phone
4. Click `Run`

### Option 2: Terminal

Start an emulator first, then run:

```bash
cd /Users/ariqserazi/Projects/photoalbum
./gradlew installDebug
```

If you need `adb` on your shell path:

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
```

## App Flow

1. Launch the app
2. Enter any username on the login screen
3. Create an album
4. Tap an album to open it
5. Add photos using the system picker
6. Tap a photo to open the detail screen
7. Add tags, move the photo, or delete it

## Storage

The app stores album and photo metadata in internal app storage using Java serialization. Imported photos are referenced by persisted document URIs from the Android picker.

The main storage model lives in:

- [`app/src/main/java/com/example/photosalbum/Application/PhotoAlbum.java`](/Users/ariqserazi/Projects/photoalbum/app/src/main/java/com/example/photosalbum/Application/PhotoAlbum.java)
- [`app/src/main/java/com/example/photosalbum/Application/Album.java`](/Users/ariqserazi/Projects/photoalbum/app/src/main/java/com/example/photosalbum/Application/Album.java)
- [`app/src/main/java/com/example/photosalbum/Application/photos.java`](/Users/ariqserazi/Projects/photoalbum/app/src/main/java/com/example/photosalbum/Application/photos.java)

## Main Screens

- `AlbumListController`: album management screen
- `PhotoListController`: grid view and photo import/filtering
- `CurrentPhotoController`: single photo view
- `TagController`: add/remove tags
- `MoveAlbumController`: move a photo to another album

## Notes

- The launcher activity in the manifest is currently `AlbumListController`
- The login screen still exists and can be wired back in if you want it as the main entry point
- The project uses Gradle `7.5` with Android Gradle Plugin `7.4.2`

## Troubleshooting

### `SDK location not found`

Make sure `local.properties` exists and points to your Android SDK:

```properties
sdk.dir=/Users/your-username/Library/Android/sdk
```

### `No connected devices`

This means the app built successfully, but no emulator or phone is currently connected. Start an emulator from Android Studio Device Manager or connect a physical Android device with USB debugging enabled.

### Gradle version mismatch errors

Use the included Gradle wrapper:

```bash
./gradlew assembleDebug
```

Do not override it with an incompatible system Gradle version.
