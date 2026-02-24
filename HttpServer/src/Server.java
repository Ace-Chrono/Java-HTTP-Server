import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8000);
            System.out.println("Server Started! Listening on port 8000.");

            Socket socket = serverSocket.accept();
            System.out.println("Client Connected! Socket created.");

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            boolean isRequestLine = true;
            List<String> requestLine = new ArrayList<>();
            List<String> headers = new ArrayList<>();
            String line;

            while (!(line = bufferedReader.readLine()).isEmpty()){
                if (isRequestLine) {
                    String[] temp = line.split(" ");
                    requestLine = Arrays.asList(temp);
                    isRequestLine = false;
                } else {
                    headers.add(line);
                }
            }

            for (String part : requestLine){
                System.out.print(part + " ");
            }
            System.out.println();
            for (String header : headers){
                System.out.println(header);
            }

            String statusLine = "HTTP/1.1 200 OK";
            List<String> responseHeaders = new ArrayList<>();
            responseHeaders.add("Content-Type: text/html");
            responseHeaders.add("Content-Length: 12");
            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
            printWriter.println(statusLine);
            for (String header : responseHeaders) {
                printWriter.println(header);
            }
            printWriter.println();
            printWriter.println("Hello World!");
        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}