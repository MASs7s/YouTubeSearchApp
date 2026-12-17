package com.example.youtubesearch.ui;

import com.example.youtubesearch.model.Video;

import java.util.Collections;
import java.util.List;

/** حالات الشاشة: خاملة / تحميل / نجاح / لا نتائج / خطأ. */
public class UiState {
    public enum Type { IDLE, LOADING, SUCCESS, EMPTY, ERROR }

    public final Type type;
    public final List<Video> videos; // في حالة SUCCESS
    public final String text;        // كلمة البحث (EMPTY) أو رسالة الخطأ (ERROR)

    private UiState(Type type, List<Video> videos, String text) {
        this.type = type;
        this.videos = videos;
        this.text = text;
    }

    public static UiState idle() { return new UiState(Type.IDLE, Collections.emptyList(), ""); }
    public static UiState loading() { return new UiState(Type.LOADING, Collections.emptyList(), ""); }
    public static UiState success(List<Video> videos) { return new UiState(Type.SUCCESS, videos, ""); }
    public static UiState empty(String query) { return new UiState(Type.EMPTY, Collections.emptyList(), query); }
    public static UiState error(String message) { return new UiState(Type.ERROR, Collections.emptyList(), message); }
}
