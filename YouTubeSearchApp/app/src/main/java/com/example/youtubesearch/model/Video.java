package com.example.youtubesearch.model;

import androidx.annotation.Nullable;
import androidx.core.text.HtmlCompat;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/** النموذج الذي تعرضه الواجهة (RecyclerView). */
public class Video {
    private final String id;
    private final String title;
    private final String description;
    private final String publishedAt;
    private final String channelTitle;
    @Nullable
    private final String thumbnailUrl;

    public Video(String id, String title, String description, String publishedAt,
                 String channelTitle, @Nullable String thumbnailUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.publishedAt = publishedAt;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPublishedAt() { return publishedAt; }
    public String getChannelTitle() { return channelTitle; }
    @Nullable
    public String getThumbnailUrl() { return thumbnailUrl; }

    /** تحويل عنصر الـ API إلى Video. يرجع null إذا كانت البيانات ناقصة. */
    @Nullable
    public static Video fromItem(SearchResponse.SearchItem item) {
        if (item == null || item.id == null || item.id.videoId == null || item.snippet == null) {
            return null;
        }
        SearchResponse.Snippet s = item.snippet;

        String thumb = null;
        if (s.thumbnails != null) {
            if (s.thumbnails.high != null && s.thumbnails.high.url != null) {
                thumb = s.thumbnails.high.url;
            } else if (s.thumbnails.medium != null && s.thumbnails.medium.url != null) {
                thumb = s.thumbnails.medium.url;
            } else if (s.thumbnails.defaultThumb != null) {
                thumb = s.thumbnails.defaultThumb.url;
            }
        }
        return new Video(
                item.id.videoId,
                decodeHtml(s.title),
                decodeHtml(s.description),
                formatPublishTime(s.publishedAt),
                decodeHtml(s.channelTitle),
                thumb
        );
    }

    // فك ترميز HTML مثل &#39; و &amp; الموجودة في العناوين
    private static String decodeHtml(@Nullable String text) {
        if (text == null) return "";
        return HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY).toString();
    }

    // تحويل الوقت من صيغة ISO (UTC) إلى وقت الجهاز المحلي
    private static String formatPublishTime(@Nullable String iso) {
        if (iso == null || iso.trim().isEmpty()) return "";
        try {
            return ZonedDateTime.parse(iso)
                    .withZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT));
        } catch (Exception e) {
            return iso;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Video)) return false;
        Video v = (Video) o;
        return id.equals(v.id) && title.equals(v.title) && description.equals(v.description)
                && publishedAt.equals(v.publishedAt) && channelTitle.equals(v.channelTitle)
                && Objects.equals(thumbnailUrl, v.thumbnailUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, publishedAt, channelTitle, thumbnailUrl);
    }
}
