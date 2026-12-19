package org.Testing.cloud;



import org.Testing.config.ConfigReader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

public class BrowserStackClient {

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

    public static String get(String endpoint) {

        try {
            String username = ConfigReader.getProperty(
                    "browserstack.username");

            String accessKey = ConfigReader.getProperty(
                    "browserstack.accessKey");

            String credentials = username + ":" + accessKey;

            String encodedCredentials = Base64.getEncoder()
                    .encodeToString(
                            credentials.getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization",
                            "Basic " + encodedCredentials)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "BrowserStack API failed. HTTP status: "
                                + response.statusCode()
                                + "\nResponse: " + response.body());
            }

            return response.body();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to communicate with BrowserStack", e);
        }
    }
}
