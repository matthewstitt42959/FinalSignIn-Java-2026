package com.finalsignin.web;

/** Names of the things we keep in the browser session. */
public final class WebSession {
    public static final String UIN = "SESSION_UIN";
    public static final String ACCESS = "SESSION_ACCESS";
    public static final String NAME = "SESSION_NAME";
    public static final String PENDING_LOGOFF = "PENDING_LOGOFF_UIN";
    public static final String CSRF = "csrfToken";

    private WebSession() {
    }
}
