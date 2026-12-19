package org.Testing.Pages;


import io.appium.java_client.AppiumBy;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;

public class SwipePage extends BasePage {

    private final By swipeTitle =
            AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Swipe\")");

    public boolean isSwipePageDisplayed() {

        return isDisplayed(swipeTitle);
    }

    public void swipeLeft() {

        Dimension size =
                driver.manage().window().getSize();

        int startX = (int) (size.width * 0.85);
        int endX = (int) (size.width * 0.15);
        int y = size.height / 2;

        PointerInput finger =
                new PointerInput(
                        PointerInput.Kind.TOUCH,
                        "finger");

        Sequence swipe =
                new Sequence(finger, 1);

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX, y));

        swipe.addAction(
                finger.createPointerDown(
                        PointerInput.MouseButton.LEFT.asArg()));

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ofMillis(600),
                        PointerInput.Origin.viewport(),
                        endX, y));

        swipe.addAction(
                finger.createPointerUp(
                        PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(
                Collections.singletonList(swipe));
    }
}

