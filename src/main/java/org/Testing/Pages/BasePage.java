package org.Testing.Pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;

import org.Testing.base.DriverFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {

    protected AppiumDriver driver;

    protected WebDriverWait wait;

    public BasePage() {

        driver = DriverFactory.getDriver();

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(20));
    }

    protected WebElement find(By locator) {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator));
    }

    protected void click(By locator) {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        locator)).click();
    }

    protected void sendKeys(By locator, String value) {

        WebElement element = find(locator);

        element.clear();
        element.sendKeys(value);
    }

    protected boolean isDisplayed(By locator) {

        try {
            return find(locator).isDisplayed();

        } catch (TimeoutException e) {
            return false;
        }
    }

    protected By accessibilityId(String id) {

        return AppiumBy.accessibilityId(id);
    }
}

