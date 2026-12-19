package org.Testing.config;




import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class AppiumServerManager {

    private static Process appiumProcess;

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 4723;

    public static synchronized void ensureRunning() {

        if (isServerRunning()) {
            System.out.println("Appium server is already running.");
            return;
        }

        try {
            System.out.println("Starting local Appium server...");

            ProcessBuilder builder = new ProcessBuilder(
                    "appium",
                    "--address", HOST,
                    "--port", String.valueOf(PORT),
                    "--allow-insecure=uiautomator2:chromedriver_autodownload"
            );

            builder.redirectErrorStream(true);
            builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);

            appiumProcess = builder.start();

            Runtime.getRuntime().addShutdownHook(
                    new Thread(AppiumServerManager::stop)
            );

            // Wait up to 30 seconds for Appium to become available
            for (int i = 0; i < 30; i++) {

                if (isServerRunning()) {
                    System.out.println("Appium server started successfully.");
                    return;
                }

                if (!appiumProcess.isAlive()) {
                    throw new RuntimeException(
                            "Appium process stopped unexpectedly."
                    );
                }

                Thread.sleep(1000);
            }

            throw new RuntimeException(
                    "Appium server did not start within 30 seconds."
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to start local Appium server. "
                            + "Check that Appium is installed and available in PATH.",
                    e
            );
        }
    }

    private static boolean isServerRunning() {

        try (Socket socket = new Socket()) {
            socket.connect(
                    new InetSocketAddress(HOST, PORT),
                    1000
            );
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    public static synchronized void stop() {

        if (appiumProcess != null && appiumProcess.isAlive()) {
            System.out.println("Stopping Appium server...");
            appiumProcess.destroy();
            appiumProcess = null;
        }
    }
}
