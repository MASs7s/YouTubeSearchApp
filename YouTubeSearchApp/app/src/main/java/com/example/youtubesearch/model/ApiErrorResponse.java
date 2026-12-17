package com.example.youtubesearch.model;

import java.util.List;

/** نموذج رسالة الخطأ التي يرجعها الـ API (مفتاح غير صالح، تجاوز الحصة ...). */
public class ApiErrorResponse {
    public ApiError error;

    public static class ApiError {
        public Integer code;
        public String message;
        public List<ApiErrorDetail> errors;
    }

    public static class ApiErrorDetail {
        public String reason;
    }
}
