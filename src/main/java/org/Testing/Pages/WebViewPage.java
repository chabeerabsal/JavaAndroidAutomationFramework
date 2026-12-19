package org.Testing.Pages;



import io.appium.java_client.AppiumBy;

import org.openqa.selenium.By;

import java.util.Set;

import io.appium.java_client.remote.SupportsContextSwitching;

public class WebViewPage extends BasePage {

    private final By webViewTitle =
            AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Webview\")");

    public void openWebViewTab() {

        click(AppiumBy.accessibilityId("Webview"));
    }

    public boolean switchToWebViewContext() {

        long endTime =
                System.currentTimeMillis() + 30000;

        while (System.currentTimeMillis() < endTime) {

            Set<String> contexts =
                    ((SupportsContextSwitching) driver).getContextHandles();

            for (String context : contexts) {

                System.out.println(
                        "Available context: " + context);

                if (context.toUpperCase()
                        .contains("WEBVIEW")) {

                    ((SupportsContextSwitching) driver).context(context);

                    return true;
                }
            }

            try {

                Thread.sleep(1000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return false;
            }
        }

        return false;
    }

    public String getWebPageTitle() {

        return driver.getTitle();
    }

    public String getCurrentUrl() {

        return driver.getCurrentUrl();
    }

    public boolean isWebPageLoaded() {

        return !driver.findElements(
                By.cssSelector("body")).isEmpty();
    }

    public void switchToNativeContext() {


        ((SupportsContextSwitching) driver).context("NATIVE_APP");
    }
}

