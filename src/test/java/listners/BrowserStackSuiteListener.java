package listners;




import org.Testing.cloud.BrowserStackAppUploader;
import org.Testing.cloud.BrowserStackExecutionContext;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class BrowserStackSuiteListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {

        String mode = System.getProperty("execution", "local")
                .trim()
                .toLowerCase();

        if (!"cloud".equals(mode)) {
            System.out.println(
                    "Local execution: BrowserStack upload skipped."
            );
            return;
        }

        System.out.println(
                "Cloud execution: uploading APK before suite..."
        );

        try {
            String appId = BrowserStackAppUploader.uploadApp();

            BrowserStackExecutionContext.setAppId(appId);

            System.out.println(
                    "BrowserStack app ID stored for this suite."
            );

        } catch (Exception e) {

            System.err.println(
                    "BrowserStack suite initialization failed."
            );

            throw new RuntimeException(
                    "Unable to upload APK before TestNG suite.",
                    e
            );
        }
    }

    @Override
    public void onFinish(ISuite suite) {

        BrowserStackExecutionContext.clear();

        System.out.println(
                "BrowserStack suite execution finished."
        );
    }
}
