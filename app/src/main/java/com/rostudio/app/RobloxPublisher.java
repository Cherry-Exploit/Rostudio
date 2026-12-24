package com.rostudio.app;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

final class RobloxPublisher {
    private RobloxPublisher() {}

    static String publish(String universeId, String placeId, String apiKey, byte[] placeFile)
            throws IOException {
        String address = "https://apis.roblox.com/universes/v1/"
                + universeId + "/places/" + placeId + "/versions?versionType=Published";
        URL url = URI.create(address).toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setDoOutput(true);
        connection.setRequestProperty("x-api-key", apiKey);
        connection.setRequestProperty("Content-Type", "application/octet-stream");
        connection.setRequestProperty("Accept", "application/json");
        connection.setFixedLengthStreamingMode(placeFile.length);

        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(placeFile);
            }

            int status = connection.getResponseCode();
            InputStream responseStream = status >= 200 && status < 400
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            String body = readFully(responseStream);
            if (status < 200 || status >= 300) {
                throw new IOException("Roblox Open Cloud menolak publish (HTTP "
                        + status + "): " + body);
            }
            return body;
        } finally {
            connection.disconnect();
        }
    }

    private static String readFully(InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        try (InputStream stream = input;
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[2048];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toString("UTF-8");
        }
    }
}
