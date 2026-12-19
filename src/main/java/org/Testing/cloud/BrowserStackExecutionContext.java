package org.Testing.cloud;




public class BrowserStackExecutionContext {

    private static volatile String appId;

    private BrowserStackExecutionContext() {
    }

    public static void setAppId(String uploadedAppId) {

        if (uploadedAppId == null || uploadedAppId.isBlank()) {
            throw new IllegalArgumentException(
                    "BrowserStack app ID cannot be empty."
            );
        }

        appId = uploadedAppId;
    }

    public static String getAppId() {

        if (appId == null || appId.isBlank()) {
            throw new IllegalStateException(
                    "BrowserStack app ID is not available. "
                            + "Check whether the suite upload listener ran."
            );
        }

        return appId;
    }

    public static void clear() {
        appId = null;
    }
}

