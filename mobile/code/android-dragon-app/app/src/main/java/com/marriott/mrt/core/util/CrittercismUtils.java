package com.marriott.mrt.core.util;

import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Wrapper for the Crittercism analytics library.
 *
 * @deprecated Keeping for 10.0 release so it can be used help migrate the crash reporting calls to
 * the replacement Embrace library in CrashReporter.kt. All functionality and dependencies have
 * been removed, this is just a shell. Once Embrace tracking is fully set up, this should be
 * removed.
 */
@Deprecated
public class CrittercismUtils {
    public static class CrittercismConstants {
        public static final String TRANSACTION_LOGIN = "Login";
        public static final String TRANSACTION_CONFIRMATION = "Confirmation";
        public static final String TRANSACTION_CHECKOUT = "Check-Out";
        public static final String TRANSACTION_CHAT_INIT = "Salesforce chat initial fetch";
        public static final String TRANSACTION_CHAT_POST_MESSAGE = "Salesforce chat post message";
        public static final String TRANSACTION_GIMBAL_VISIT_EVENT = "Gimbal Visit Event";
        public static final String TRANSACTION_SEARCH = "Search";
        public static final String TRANSACTION_MBOX_LOADING = "MBox Loading";
    }

    public static void startTransaction(String tag) {
    }

    public static void endTransaction(String tag) {
    }

    public static void failTransaction(String tag) {
    }

    public static void leaveBreadCrumb(Class currentClass, String methodName, String details) {
    }

    public static void logAptelligentBreadCrumbs(NetworkResponse networkResponse, Class className, String methodName) {
    }
}
