package com.jansamadhan.constants;

/**
 * Application-wide constants. Centralizes magic values that would otherwise
 * be scattered across the codebase.
 */
public final class AppConstants {

    private AppConstants() {
        // Utility class — prevent instantiation
    }

    // ─── Pagination Defaults ───
    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "20";
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIRECTION = "desc";

    // ─── Cache Key Prefixes ───
    public static final String CACHE_DASHBOARD_CITIZEN = "dashboard:citizen:";
    public static final String CACHE_DASHBOARD_OFFICER = "dashboard:officer:";
    public static final String CACHE_DASHBOARD_ADMIN = "dashboard:admin:";
    public static final String CACHE_ANALYTICS_TRENDS = "analytics:trends:";
    public static final String CACHE_DEPARTMENTS = "departments";
    public static final String CACHE_CATEGORIES = "categories";
    public static final String CACHE_WARDS = "wards";

    // ─── Headers ───
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_BEARER_PREFIX = "Bearer ";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    // ─── Regex Patterns ───
    public static final String PHONE_REGEX = "^[6-9]\\d{9}$";  // Indian mobile number
    public static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$";

    // ─── Tracking Code ───
    public static final String TRACKING_CODE_PREFIX = "JS";
    public static final String TRACKING_CODE_FORMAT = "%s-%d-%06d"; // JS-2026-000001

    // ─── OTP ───
    public static final int OTP_LENGTH = 6;
    public static final long OTP_EXPIRY_MINUTES = 5;
    public static final int OTP_MAX_ATTEMPTS = 3;

    // ─── Rate Limiting ───
    public static final int LOGIN_RATE_LIMIT_PER_MINUTE = 5;
    public static final int REGISTER_RATE_LIMIT_PER_MINUTE = 3;
    public static final int OTP_RATE_LIMIT_PER_5_MINUTES = 3;

    // ─── File Upload ───
    public static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    public static final int MAX_FILES_PER_COMPLAINT = 5;
}
