# YouTube Video Search — Assignment 2

Java Android app for Mobile App Development 2. Search YouTube videos and browse the results in a RecyclerView. Each card shows title, description, publication time, channel and a Glide-loaded thumbnail. Tap a card to open the video. The app supports search via button or keyboard, loading feedback, empty input, no results, network and API errors. Optional extra credit: sort by relevance, upload date, view count or rating using the API order parameter; select a sort and press Search again.

## Setup
1. Install Android Studio with JDK 17 and Android SDK Platform 35 (SDK Manager). Use an emulator or Android device with Android 6.0+ and internet access.
2. Extract the ZIP and open the YouTubeVideoSearch folder in Android Studio (the folder containing settings.gradle). Allow Gradle sync and download dependencies. The included lightweight Gradle bootstrap downloads Gradle 8.9 on first use; internet is required. If Android Studio asks for a Gradle installation, use Gradle 8.9 locally. The bootstrap is not the official Gradle wrapper; you can replace it with an official wrapper using `gradle wrapper --gradle-version 8.9` if desired.
3. The provided assignment key is in local.properties under `youtube.api.key`. Android Studio may add `sdk.dir` automatically. If needed, add the SDK path in local.properties (e.g. `sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk` on Windows). Do not publish local.properties. If the key is invalid, use a valid key with YouTube Data API v3 enabled and appropriate quota and restrictions, then sync/rebuild.
4. Select app and Run. Enter a query and press Search. Scroll results. Select a sort option and search again to apply it.

## Project structure
- MainActivity.java: input, loading, error handling, background execution.
- YouTubeApi.java: URL construction, HTTP request and JSON parsing.
- Video.java: video data model.
- VideoAdapter.java: RecyclerView and Glide.
- res/layout: main screen and result card.

## Submission checklist
- Upload the project to a public GitHub repository. Do not upload local.properties, build folders, .gradle, .idea or API keys. The included .gitignore excludes local.properties and generated files. For a public repository, document how to add `youtube.api.key` locally. A key embedded in an APK can still be extracted; use appropriate restrictions and never publish an unrestricted key.
- Record a 3–5 minute walkthrough showing a search, results, scrolling, sorting, empty input, no results and an error (e.g. disable internet). Upload to Google Drive and enable link sharing as required.
- Submit the public GitHub repository link and shareable video link.

## API reference
https://developers.google.com/youtube/v3/docs/search/list

## Build note
Source project prepared for Android Gradle Plugin 8.7.3, Gradle 8.9 and Java 17. It has not been compiled or run in an Android emulator in the environment where it was prepared. Verify Gradle sync and a live search before submission.
