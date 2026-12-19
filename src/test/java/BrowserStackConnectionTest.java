


import io.appium.java_client.android.AndroidDriver;
import org.Testing.cloud.BrowserStackDriverFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BrowserStackConnectionTest {

    @Test
    public void verifyBrowserStackConnection() {

        AndroidDriver driver = null;

        try {
            driver = BrowserStackDriverFactory.createDriver();

            Assert.assertNotNull(
                    driver.getSessionId(),
                    "BrowserStack session was not created"
            );

            System.out.println("Cloud session is active.");
            System.out.println("Current activity: "
                    + driver.currentActivity());

        } finally {
            if (driver != null) {
                driver.quit();
                System.out.println("BrowserStack session closed.");
            }
        }
    }
}

