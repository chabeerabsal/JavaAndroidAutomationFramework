
import listners.TestListener;
import org.Testing.base.DriverFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    @BeforeMethod
    public void setUp() {
        DriverFactory.initializeDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        try {

            if (!result.isSuccess()) {
                TestListener.captureScreenshot(result.getName());
            }

            // Update BrowserStack result before quitting the session
            DriverFactory.updateBrowserStackSessionStatus(
                    result.isSuccess()
            );

        } finally {

            DriverFactory.quitDriver();
        }
    }
}
