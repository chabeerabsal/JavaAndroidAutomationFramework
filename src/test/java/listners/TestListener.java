
package listners;

import org.Testing.base.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestListener {

    public static void captureScreenshot(String testName) {

        try {

            if (DriverFactory.getDriver() == null) {
                System.out.println(
                        "Screenshot skipped: driver is not available."
                );
                return;
            }

            Path directory = Path.of("target", "screenshots");

            Files.createDirectories(directory);

            File screenshot =
                    ((TakesScreenshot) DriverFactory.getDriver())
                            .getScreenshotAs(OutputType.FILE);

            Files.copy(
                    screenshot.toPath(),
                    directory.resolve(
                            testName + "_"
                                    + System.currentTimeMillis()
                                    + ".png"
                    )
            );

            System.out.println(
                    "Screenshot captured for: " + testName
            );

        } catch (Exception e) {

            System.out.println(
                    "Screenshot capture failed: " + e.getMessage()
            );
        }
    }
}
