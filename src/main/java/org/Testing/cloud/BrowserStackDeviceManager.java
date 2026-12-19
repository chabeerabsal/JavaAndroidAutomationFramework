
package org.Testing.cloud;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.Testing.config.ConfigReader;

public class BrowserStackDeviceManager {

    private static final ObjectMapper MAPPER =
            new ObjectMapper();

    public record Device(
            String name,
            String os,
            String osVersion,
            String deviceTier,
            int deviceLimit
    ) {}

    // Main device selection method
    public static Device selectDevice() {

        try {
            String requestedDevice =
                    ConfigReader.getProperty("browserstack.device");

            String requestedOS =
                    ConfigReader.getProperty("browserstack.platform");

            String requestedVersion =
                    ConfigReader.getProperty("browserstack.osVersion");

            String devicesUrl =
                    ConfigReader.getProperty("browserstack.devicesUrl");

            System.out.println(
                    "\nFetching supported BrowserStack devices...");

            // 1. Fetch supported devices
            String response =
                    BrowserStackClient.get(devicesUrl);

            JsonNode devices = MAPPER.readTree(response);

            Device selectedDevice = null;

            System.out.println("\nSupported Android devices:");

            // 2. Display Android devices
            for (JsonNode device : devices) {

                String os = device.path("os").asText();
                String name = device.path("device").asText();
                String version =
                        device.path("os_version").asText();

                if (!os.equalsIgnoreCase(requestedOS)) {
                    continue;
                }

                System.out.println(
                        "Device: " + name
                                + " | Android: " + version);

                // 3. Match requested device and OS version
                if (name.equalsIgnoreCase(requestedDevice)
                        && versionMatches(version, requestedVersion)) {

                    selectedDevice = new Device(
                            name,
                            os,
                            version,
                            device.path("device_tier").asText("unknown"),
                            device.path("device_limit").asInt(0)
                    );

                    break;
                }
            }

            if (selectedDevice == null) {
                throw new RuntimeException(
                        "\nRequested device configuration not supported!"
                                + "\nDevice: " + requestedDevice
                                + "\nOS: " + requestedOS
                                + "\nVersion: " + requestedVersion);
            }

            // 4. Check supplementary device-tier information
            checkDeviceTierUsage(selectedDevice);

            System.out.println("\nDevice configuration selected!");
            System.out.println(
                    "Device: " + selectedDevice.name());
            System.out.println(
                    "OS: " + selectedDevice.os());
            System.out.println(
                    "Android Version: " + selectedDevice.osVersion());
            System.out.println(
                    "Device Tier: " + selectedDevice.deviceTier());

            return selectedDevice;

        } catch (Exception e) {

            throw new RuntimeException(
                    "BrowserStack device selection failed", e);
        }
    }

    // Normalize Android version values such as 14 and 14.0
    private static boolean versionMatches(
            String actual,
            String requested) {

        return actual.replaceAll("\\.0+$", "")
                .equalsIgnoreCase(
                        requested.replaceAll("\\.0+$", ""));
    }

    // Retrieve supplementary device-tier usage information
    private static void checkDeviceTierUsage(
            Device selectedDevice) {

        try {

            String limitsUrl =
                    ConfigReader.getProperty(
                            "browserstack.deviceLimitsUrl");

            String response =
                    BrowserStackClient.get(limitsUrl);

            JsonNode limits = MAPPER.readTree(response);

            for (JsonNode item : limits) {

                boolean sameDevice =
                        item.path("device").asText()
                                .equalsIgnoreCase(
                                        selectedDevice.name());

                boolean sameOS =
                        item.path("os").asText()
                                .equalsIgnoreCase(
                                        selectedDevice.os());

                boolean sameVersion =
                        versionMatches(
                                item.path("os_version").asText(),
                                selectedDevice.osVersion());

                if (sameDevice && sameOS && sameVersion) {

                    int deviceLimit =
                            item.path("device_limit").asInt();

                    int groupUsage =
                            item.path("group_usage").asInt();

                    System.out.println(
                            "\nDevice Tier Information:");

                    System.out.println(
                            "Device Limit: " + deviceLimit);

                    System.out.println(
                            "Group Usage: " + groupUsage);

                    if (deviceLimit > 0) {

                        int remaining =
                                Math.max(0, deviceLimit - groupUsage);

                        System.out.println(
                                "Reported Remaining Capacity: "
                                        + remaining);
                    }

                    return;
                }
            }

            System.out.println(
                    "No matching device-tier information found.");

        } catch (Exception e) {

            System.out.println(
                    "Warning: Device-tier information unavailable: "
                            + e.getMessage());
        }
    }

    // Standalone execution for testing device discovery
    public static void main(String[] args) {

        Device selectedDevice = selectDevice();

        System.out.println(
                "\nSelected device ready for session request: "
                        + selectedDevice.name()
                        + " / Android "
                        + selectedDevice.osVersion());
    }
}
