package com.mycompany.qa.driver;

import java.net.URL;

public record DriverOptions(
        boolean headless,
        boolean remote,
        URL remoteUrl,
        String browserVersion,
        String platform
) {
    public DriverOptions {
        if (remote && remoteUrl == null) {
            throw new IllegalArgumentException(
                    "Remote URL is required for remote execution");
        }

        if (!remote && remoteUrl != null) {
            throw new IllegalArgumentException(
                    "Remote URL cannot be specified for local execution");
        }
    }

    public static DriverOptions local(boolean headless) {
        return new DriverOptions(
                headless, false, null, null, null
        );
    }

    public static DriverOptions remote(
            boolean headless,
            URL remoteUrl,
            String browserVersion,
            String platform) {

        return new DriverOptions(
                headless, true, remoteUrl, browserVersion, platform
        );
    }
}
