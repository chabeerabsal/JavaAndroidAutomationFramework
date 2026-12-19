
package org.Testing.base;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.Testing.cloud.BrowserStackDriverFactory;
import org.Testing.config.AppiumServerManager;
import org.openqa.selenium.JavascriptExecutor;

import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;

public class DriverFactory {

    private static final ThreadLocal<AppiumDriver> driver =
            new ThreadLocal<>();

    private static final ThreadLocal<String> executionMode =
            new ThreadLocal<>();

    public static void initializeDriver() {

        String mode = System.getProperty("execution", "local")
                .trim()
                .toLowerCase();

        try {

            if ("cloud".equals(mode)) {

                System.out.println("Execution mode: BrowserStack");

                AndroidDriver cloudDriver =
                        BrowserStackDriverFactory.createDriver();

                driver.set(cloudDriver);
                executionMode.set("cloud");

            } else if ("local".equals(mode)) {

                System.out.println("Execution mode: Local");

                AppiumServerManager.ensureRunning();

                UiAutomator2Options options =
                        new UiAutomator2Options();

                options.setDeviceName(
                        System.getProperty(
                                "deviceName",
                                "Android Emulator"
                        )
                );

                options.setAutomationName("UiAutomator2");

                options.setApp(
                        Path.of(
                                System.getProperty(
                                        "app",
                                        "apps/android.wdio.native.app.v2.2.0.apk"
                                )
                        ).toAbsolutePath().toString()
                );

                options.setCapability(
                        "appium:chromedriverAutodownload",
                        true
                );

                options.setAppPackage("com.wdiodemoapp");
                options.setNoReset(false);

                options.setNewCommandTimeout(
                        Duration.ofSeconds(120)
                );

                options.setCapability(
                        "appium:autoGrantPermissions",
                        true
                );

                URL serverURL = new URL(
                        System.getProperty(
                                "appiumServerUrl",
                                "http://127.0.0.1:4723"
                        )
                );

                AndroidDriver localDriver =
                        new AndroidDriver(serverURL, options);

                localDriver.manage()
                        .timeouts()
                        .implicitlyWait(Duration.ZERO);

                driver.set(localDriver);
                executionMode.set("local");

            } else {
                throw new IllegalArgumentException(
                        "Invalid execution mode: " + mode
                                + ". Use local or cloud."
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Appium driver initialization failed:"
            );

            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to initialize Appium driver",
                    e
            );
        }
    }

    public static AppiumDriver getDriver() {
        return driver.get();
    }

    public static String getExecutionMode() {
        return executionMode.get();
    }

    public static void updateBrowserStackSessionStatus(
            boolean passed
    ) {

        AppiumDriver currentDriver = driver.get();

        if (currentDriver == null
                || !"cloud".equals(executionMode.get())) {
            return;
        }

        try {

            String status = passed ? "passed" : "failed";
            String reason = passed
                    ? "Test passed"
                    : "Test failed";

            String command =
                    "browserstack_executor: "
                            + "{\"action\":\"setSessionStatus\","
                            + "\"arguments\":{"
                            + "\"status\":\"" + status + "\","
                            + "\"reason\":\"" + reason + "\""
                            + "}}";

            ((JavascriptExecutor) currentDriver)
                    .executeScript(command);

            System.out.println(
                    "BrowserStack session status updated: " + status
            );

        } catch (Exception e) {

            System.err.println(
                    "Unable to update BrowserStack session status: "
                            + e.getMessage()
            );
        }
    }

    public static void quitDriver() {

        AppiumDriver currentDriver = driver.get();

        try {

            if (currentDriver != null) {
                currentDriver.quit();
                System.out.println("Driver session closed.");
            }

        } finally {
            driver.remove();
            executionMode.remove();
        }
    }
}
