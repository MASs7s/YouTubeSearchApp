package com.example.youtubesearch.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.youtubesearch.BuildConfig;
import com.example.youtubesearch.R;
import com.example.youtubesearch.model.ApiErrorResponse;
import com.example.youtubesearch.model.SearchResponse;
import com.example.youtubesearch.model.Video;
import com.example.youtubesearch.network.RetrofitClient;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainViewModel extends AndroidViewModel {

    private static final int MAX_RESULTS = 25;

    private final MutableLiveData<UiState> state = new MutableLiveData<>(UiState.idle());
    private Call<SearchResponse> currentCall;

    public MainViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<UiState> getState() {
        return state;
    }

    public void search(String query, String order, @Nullable String duration) {
        String apiKey = BuildConfig.YOUTUBE_API_KEY;

        // خطأ: المفتاح مفقود
        if (apiKey == null || apiKey.trim().isEmpty()) {
            state.setValue(UiState.error(str(R.string.error_no_api_key)));
            return;
        }

        // إلغاء أي بحث سابق ما زال يعمل
        if (currentCall != null) currentCall.cancel();
        state.setValue(UiState.loading());

        currentCall = RetrofitClient.getApi()
                .search("snippet", "video", query, MAX_RESULTS, order, duration, apiKey);

        // enqueue: الطلب يتم على خيط خلفي، والنتيجة ترجع على الخيط الرئيسي
        currentCall.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(@NonNull Call<SearchResponse> call, @NonNull Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Video> videos = new ArrayList<>();
                    if (response.body().items != null) {
                        for (SearchResponse.SearchItem item : response.body().items) {
                            Video video = Video.fromItem(item);
                            if (video != null) videos.add(video);
                        }
                    }
                    // لا نتائج
                    state.setValue(videos.isEmpty() ? UiState.empty(query) : UiState.success(videos));
                } else {
                    state.setValue(UiState.error(httpErrorMessage(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<SearchResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                if (t instanceof IOException) {
                    // لا يوجد إنترنت / انتهت المهلة
                    state.setValue(UiState.error(str(R.string.error_network)));
                } else {
                    String msg = t.getLocalizedMessage() != null ? t.getLocalizedMessage() : "unknown";
                    state.setValue(UiState.error(str(R.string.error_unexpected, msg)));
                }
            }
        });
    }

    // تحليل أخطاء الخادم (مفتاح غير صالح، تجاوز الحصة، ...)
    private String httpErrorMessage(Response<?> response) {
        int code = response.code();
        String apiMessage = "";
        String reason = "";
        try {
            if (response.errorBody() != null) {
                ApiErrorResponse parsed = new Gson().fromJson(response.errorBody().string(), ApiErrorResponse.class);
                if (parsed != null && parsed.error != null) {
                    if (parsed.error.message != null) apiMessage = parsed.error.message;
                    if (parsed.error.errors != null && !parsed.error.errors.isEmpty()
                            && parsed.error.errors.get(0).reason != null) {
                        reason = parsed.error.errors.get(0).reason;
                    }
                }
            }
        } catch (Exception ignored) {
            // نتجاهل أخطاء التحليل ونستخدم الرسالة العامة
        }

        if (code == 400 && apiMessage.toLowerCase().contains("api key")) {
            return str(R.string.error_invalid_api_key);
        } else if (code == 403 && (reason.equals("quotaExceeded") || reason.equals("dailyLimitExceeded"))) {
            return str(R.string.error_quota);
        } else if (code == 403) {
            return str(R.string.error_forbidden);
        }
        String details = apiMessage.isEmpty() ? response.message() : apiMessage;
        return str(R.string.error_http, code, details);
    }

    private String str(int resId, Object... args) {
        Application app = getApplication();
        return app.getString(resId, args);
    }

    @Override
    protected void onCleared() {
        if (currentCall != null) currentCall.cancel();
    }
}
