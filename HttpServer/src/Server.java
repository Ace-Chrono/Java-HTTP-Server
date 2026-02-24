import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.util.*;

public class Server {
    public static void main(String[] args) {
        Map<Integer, String> db = new HashMap<>();

        try {
            ServerSocket serverSocket = new ServerSocket(8000);
            System.out.println("Server Started! Listening on port 8000.");

            Socket socket = serverSocket.accept();
            System.out.println("Client Connected! Socket created.");

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            //Request Information
            boolean isRequestLine = true;
            List<String> requestLine = new ArrayList<>();
            List<String> headers = new ArrayList<>();
            String line;

            //Response Information
            String statusLine = "";
            List<String> responseHeaders = new ArrayList<>();
            String body = "";

            //Outputter
            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);

            while(!serverSocket.isClosed()) {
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

                switch (requestLine.getFirst()) {
                    case "GET":
                        statusLine = "HTTP/1.1 200 OK";
                        responseHeaders.add("Content-Type: application/json");
                        body = db.toString();
                        responseHeaders.add("Content-Length: " + body.length());
                        break;
                    case "POST":
                        statusLine = "HTTP/1.1 201 Created";
                        //Issue here, stays buffered because you read entire line.
                        db.put(db.size(), bufferedReader.readLine());
                        responseHeaders.add("Content-Type: application/json");
                        body = "201 Created";
                        responseHeaders.add("Content-Length: " + body.length());
                        break;
                    case "PUT":
                        break;
                    case "DELETE":
                        break;
                }

                printWriter.println(statusLine);
                for (String header : responseHeaders) {
                    printWriter.println(header);
                }
                printWriter.println();
                printWriter.println(body);

                //Reset everything for next request
                isRequestLine = true;
                requestLine = new ArrayList<>();
                headers = new ArrayList<>();

                statusLine = "";
                responseHeaders = new ArrayList<>();
                body = "";
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}