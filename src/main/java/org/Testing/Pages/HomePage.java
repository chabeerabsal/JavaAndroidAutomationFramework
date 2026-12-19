package org.Testing.Pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import static io.appium.java_client.AppiumBy.accessibilityId;

public class HomePage extends BasePage{

    private final By loginTab =
            accessibilityId("Login");

    private final By formsTab =
            accessibilityId("Forms");

    private final By swipeTab =
            accessibilityId("Swipe");

    private final By webViewTab =
            accessibilityId("Webview");

    public boolean isHomePageDisplayed() {

        return isDisplayed(loginTab)
                && isDisplayed(formsTab)
                && isDisplayed(swipeTab)
                && isDisplayed(webViewTab);
    }

    public void openLogin() {

        click(loginTab);
    }

    public void openForms() {

        click(formsTab);
    }

    public void openSwipe() {

        click(swipeTab);
    }

    public void openWebView() {

        click(webViewTab);
    }
}

