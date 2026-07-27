package com.jansamadhan.authorization;

public final class PermissionConstants {

    private PermissionConstants() {}

    public static final String COMPLAINT_CREATE = "COMPLAINT_CREATE";
    public static final String COMPLAINT_VIEW = "COMPLAINT_VIEW";
    public static final String COMPLAINT_VIEW_ALL = "COMPLAINT_VIEW_ALL";
    public static final String COMPLAINT_UPDATE_STATUS = "COMPLAINT_UPDATE_STATUS";
    public static final String COMPLAINT_ASSIGN = "COMPLAINT_ASSIGN";
    public static final String COMPLAINT_CLOSE = "COMPLAINT_CLOSE";
    public static final String COMPLAINT_REOPEN = "COMPLAINT_REOPEN";

    public static final String OFFICER_MANAGE = "OFFICER_MANAGE";
    public static final String OFFICER_VIEW = "OFFICER_VIEW";

    public static final String DEPARTMENT_MANAGE = "DEPARTMENT_MANAGE";
    public static final String CATEGORY_MANAGE = "CATEGORY_MANAGE";

    public static final String ANALYTICS_VIEW_DEPARTMENT = "ANALYTICS_VIEW_DEPARTMENT";
    public static final String ANALYTICS_VIEW_CITY = "ANALYTICS_VIEW_CITY";

    public static final String ANNOUNCEMENT_MANAGE = "ANNOUNCEMENT_MANAGE";
    public static final String ANNOUNCEMENT_VIEW = "ANNOUNCEMENT_VIEW";

    public static final String USER_MANAGE = "USER_MANAGE";
    public static final String ROLE_MANAGE = "ROLE_MANAGE";

    public static final String AUDIT_LOG_VIEW = "AUDIT_LOG_VIEW";
    public static final String NOTIFICATION_VIEW = "NOTIFICATION_VIEW";
}
