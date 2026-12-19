package org.Testing.Pages;



import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

    public class LoginPage extends BasePage {

    private final By emailField =
            accessibilityId("input-email");

    private final By passwordField =
            accessibilityId("input-password");

    private final By loginButton =
            accessibilityId("button-LOGIN");

    public boolean isLoginPageDisplayed() {

        return isDisplayed(emailField)
                && isDisplayed(passwordField);
    }

    public void enterEmail(String email) {

        sendKeys(emailField, email);
    }

    public void enterPassword(String password) {

        sendKeys(passwordField, password);
    }

    public void clickLogin() {

        click(loginButton);
    }

    public void login(String email, String password) {

        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public String getPageSource() {

        return driver.getPageSource();
    }
}

