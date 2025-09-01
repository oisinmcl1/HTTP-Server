import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            // Create a server socket that listens on port 4221
            ServerSocket serverSocket = new ServerSocket(4221);
            // Program is restarted often, so set SO_REUSEADDR to true to avoid "Address already in use" errors
            serverSocket.setReuseAddress(true);

            // Wait for a client connection
            Socket clientSocket = serverSocket.accept();
            System.out.println("Accepted new connection");

            // Convert input stream from socket to a BufferedInputStream for easier parsing
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            // Request line
            String requestLine = in.readLine();
            System.out.println("Received request: " + requestLine);
            String path = requestLine.split(" ")[1];
            System.out.println("Path: " + path);

            // Headers
            Map<String, String> headers = new HashMap<>();
            String headerLine;

            while (((headerLine = in.readLine()) != null) && (!headerLine.isEmpty())) {
                int colonIndex = headerLine.indexOf(":");

                if (colonIndex > 0) {
                    String key = headerLine.substring(0, colonIndex).trim();
                    String value = headerLine.substring(colonIndex + 1).trim();

                    headers.put(key, value);
                }
            }
            System.out.println("Headers: " + headers);

            String responseMessage;

            if (path.equals("/")) {
                responseMessage = httpResponseBuilder("200 OK", "Hello, World!");
            }
            else {
                responseMessage = httpResponseBuilder("404 Not Found", "Not Found");
            }

            // Send response to client
            clientSocket.getOutputStream().write(responseMessage.getBytes());
            System.out.println("Sent response: " + responseMessage);
            clientSocket.close();
        }

        catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    public static String httpResponseBuilder(String statusMessage, String body) {
        String contentType = "Content-Type: text/plain\r\n";
        String contentLength = "Content-Length: ";

        return ("HTTP/1.1 " +
                statusMessage + "\r\n" +
                contentType + "\r\n" +
                contentLength + body.length() + "\r\n" +
                "\r\n" +
                body
        );
    }
}
