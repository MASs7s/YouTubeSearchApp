package com.example.youtubesearch.network;

import com.example.youtubesearch.model.SearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * الرابط: https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&q=...&maxResults=...&key=...
 * القيم null (مثل order و videoDuration) لا تُرسل في الرابط.
 */
public interface YouTubeApi {
    @GET("youtube/v3/search")
    Call<SearchResponse> search(
            @Query("part") String part,
            @Query("type") String type,
            @Query("q") String query,
            @Query("maxResults") int maxResults,
            @Query("order") String order,                 // relevance | date | viewCount | rating
            @Query("videoDuration") String videoDuration, // short | medium | long
            @Query("key") String apiKey
    );
}
