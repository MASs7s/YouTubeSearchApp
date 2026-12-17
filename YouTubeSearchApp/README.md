# YouTube Video Search App

*Mobile App Development 2 – Assignment 2*.

** Mohammed Awni Salem – ID 1301204452

## Features
- `EditText` + Search button (the keyboard's **Search/Enter** key works too)
- Each result shows: thumbnail (Glide), title, description, publish time, channel title
- Tap a result to open the video on YouTube
- `ProgressBar` while loading; hidden on success or error
- Error handling: empty input, no network, no results, invalid/missing API key, quota exceeded
- **Extra credit:** sort by relevance / upload date / view count / rating, and filter by video duration (short / medium / long)

## Tech
Java · MVVM (`ViewModel` + `LiveData`) · Retrofit + Gson (asynchronous `Call.enqueue`, network runs off the main thread) · Glide · ViewBinding · Material Components


## Project structure
```
app/src/main/java/com/example/youtubesearch/
├── model/    SearchResponse.java, ApiErrorResponse.java, Video.java
├── network/  YouTubeApi.java, RetrofitClient.java
└── ui/       MainActivity.java, MainViewModel.java, UiState.java, VideoAdapter.java
```
