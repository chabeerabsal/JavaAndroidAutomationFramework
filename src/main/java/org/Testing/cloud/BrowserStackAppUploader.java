package org.Testing.cloud;



import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.Testing.config.ConfigReader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

public class BrowserStackAppUploader {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String uploadApp() {

        try {
            // 1. Read configuration
            String username = ConfigReader.getProperty(
                    "browserstack.username");

            String accessKey = ConfigReader.getProperty(
                    "browserstack.accessKey");

            String uploadUrl = ConfigReader.getProperty(
                    "browserstack.uploadUrl");

            String appPath = ConfigReader.getProperty(
                    "browserstack.appPath");

            String customId = ConfigReader.getProperty(
                    "browserstack.customId");

            // 2. Locate APK
            Path apkFile = Path.of(appPath)
                    .toAbsolutePath()
                    .normalize();

            if (!Files.exists(apkFile)) {
                throw new RuntimeException(
                        "APK not found: " + apkFile);
            }

            System.out.println("APK found: " + apkFile);

            // 3. Create multipart request
            String boundary = "----BrowserStackBoundary"
                    + UUID.randomUUID();

            String fileHeader =
                    "--" + boundary + "\r\n"
                            + "Content-Disposition: form-data; name=\"file\"; "
                            + "filename=\"" + apkFile.getFileName() + "\"\r\n"
                            + "Content-Type: application/vnd.android.package-archive\r\n\r\n";

            String customIdPart =
                    "\r\n--" + boundary + "\r\n"
                            + "Content-Disposition: form-data; name=\"custom_id\"\r\n\r\n"
                            + customId + "\r\n"
                            + "--" + boundary + "--\r\n";

            // 4. Encode credentials for Basic Authentication
            String credentials = username + ":" + accessKey;

            String encodedCredentials = Base64.getEncoder()
                    .encodeToString(
                            credentials.getBytes(StandardCharsets.UTF_8));

            // 5. Build HTTP request
            HttpRequest.BodyPublisher body =
                    HttpRequest.BodyPublishers.concat(
                            HttpRequest.BodyPublishers.ofString(
                                    fileHeader, StandardCharsets.UTF_8),
                            HttpRequest.BodyPublishers.ofFile(apkFile),
                            HttpRequest.BodyPublishers.ofString(
                                    customIdPart, StandardCharsets.UTF_8)
                    );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .timeout(Duration.ofMinutes(5))
                    .header("Authorization",
                            "Basic " + encodedCredentials)
                    .header("Content-Type",
                            "multipart/form-data; boundary=" + boundary)
                    .POST(body)
                    .build();

            // 6. Send request
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

            System.out.println("Uploading APK to BrowserStack...");

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            // 7. Validate response
            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "BrowserStack upload failed. HTTP "
                                + response.statusCode()
                                + ": " + response.body());
            }

            // 8. Extract app_url from JSON
            JsonNode jsonResponse = mapper.readTree(response.body());

            JsonNode appUrlNode = jsonResponse.get("app_url");

            if (appUrlNode == null || appUrlNode.asText().isBlank()) {
                throw new RuntimeException(
                        "app_url missing from BrowserStack response: "
                                + response.body());
            }

            String appUrl = appUrlNode.asText();

            System.out.println("APK uploaded successfully!");
            System.out.println("BrowserStack App ID: " + appUrl);

            return appUrl;

        } catch (Exception e) {
            throw new RuntimeException(
                    "BrowserStack APK upload failed", e);
        }
    }

    // Temporary standalone entry point for testing the uploader
    public static void main(String[] args) {
        uploadApp();
    }
}
