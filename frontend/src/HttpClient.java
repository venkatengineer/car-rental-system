import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class HttpClient {
    public static String sendGet(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        BufferedReader in = new BufferedReader(
            new InputStreamReader(conn.getInputStream()));
        String inputLine; StringBuffer content = new StringBuffer();
        while ((inputLine = in.readLine()) != null) content.append(inputLine);
        in.close(); conn.disconnect();
        return content.toString();
    }

    public static String sendPost(String url, String jsonInputString) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; utf-8");
        conn.setDoOutput(true);
        try(OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        BufferedReader br = new BufferedReader(
            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String responseLine;
        while((responseLine = br.readLine()) != null)
            response.append(responseLine.trim());
        conn.disconnect();
        return response.toString();
    }
}
