package org.Testing.Pages;



import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class FormsPage extends BasePage {

    private final By textInput =
            accessibilityId("text-input");

    private final By textResult =
            accessibilityId("input-text-result");

    public boolean isFormsPageDisplayed() {

        return isDisplayed(textInput);
    }

    public void enterText(String value) {

        sendKeys(textInput, value);
    }

    public String getEnteredText() {

        return find(textResult).getText();
    }
}

