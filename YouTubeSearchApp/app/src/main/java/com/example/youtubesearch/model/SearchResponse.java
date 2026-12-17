package com.example.youtubesearch.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** نماذج الـ JSON القادم من YouTube API. */
public class SearchResponse {
    public List<SearchItem> items;

    public static class SearchItem {
        public VideoId id;
        public Snippet snippet;
    }

    public static class VideoId {
        public String videoId;
    }

    public static class Snippet {
        public String title;
        public String description;
        public String publishedAt;
        public String channelTitle;
        public Thumbnails thumbnails;
    }

    public static class Thumbnails {
        @SerializedName("default")
        public Thumbnail defaultThumb;
        public Thumbnail medium;
        public Thumbnail high;
    }

    public static class Thumbnail {
        public String url;
    }
}
