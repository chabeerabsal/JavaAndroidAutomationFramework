package org.Testing.cloud;




import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import org.Testing.config.ConfigReader;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class BrowserStackDriverFactory {

    public static AndroidDriver createDriver() {

        try {
            // 1. Get the device selected from BrowserStack's device catalogue
            BrowserStackDeviceManager.Device device =
                    BrowserStackDeviceManager.selectDevice();

            // 2. Read the uploaded APK ID from framework.properties
            String appId = BrowserStackExecutionContext.getAppId();

            // 3. Read BrowserStack credentials
            String username =
                    ConfigReader.getProperty("browserstack.username");

            String accessKey =
                    ConfigReader.getProperty("browserstack.accessKey");

            // 4. Read the BrowserStack remote Appium URL
            String hubUrl =
                    ConfigReader.getProperty("browserstack.hubUrl");

            // 5. Configure Android capabilities
            UiAutomator2Options options = new UiAutomator2Options();

            options.setPlatformName("Android");
            options.setAutomationName("UiAutomator2");
            options.setDeviceName(device.name());
            options.setPlatformVersion(device.osVersion());
            options.setApp(appId);

            // 6. BrowserStack-specific capabilities
            Map<String, Object> browserStackOptions = new HashMap<>();

            browserStackOptions.put("userName", username);
            browserStackOptions.put("accessKey", accessKey);
            browserStackOptions.put(
                    "projectName", "JavaAndroidAutomation"
            );
            browserStackOptions.put(
                    "buildName", "Android Cloud Execution"
            );
            browserStackOptions.put(
                    "sessionName", "Android Test Session"
            );

            // Use a known supported BrowserStack Appium version
            browserStackOptions.put("appiumVersion", "2.19.0");

            options.setCapability(
                    "bstack:options", browserStackOptions
            );

            // 7. Create the remote Appium session
            System.out.println("Connecting to BrowserStack...");
            System.out.println("Device: " + device.name());
            System.out.println("Android version: " + device.osVersion());

            AndroidDriver driver =
                    new AndroidDriver(new URL(hubUrl), options);

            System.out.println("BrowserStack session created!");
            System.out.println("Session ID: " + driver.getSessionId());

            return driver;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create BrowserStack Android session. "
                            + "Check your credentials, app ID, device configuration "
                            + "and BrowserStack device availability.",
                    e
            );
        }
    }
}

