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

            //Request Information
            boolean isRequestLine = true;
            List<String> requestLine = new ArrayList<>();
            List<String> headers = new ArrayList<>();
            String line;
            int contentLength = 0;

            //Response Information
            String statusLine = "";
            List<String> responseHeaders = new ArrayList<>();
            String body = "";

            while(!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("Client Connected! Socket created.");
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
                while ((line = bufferedReader.readLine()) != null && !line.isEmpty()){
                    if (isRequestLine) {
                        String[] temp = line.split(" ");
                        requestLine = Arrays.asList(temp);
                        isRequestLine = false;
                    } else {
                        headers.add(line);
                        if (line.contains("Content-Length:")) {
                            String[] temp = line.split(": ");
                            contentLength = Integer.parseInt(temp[1]);
                        }
                    }
                }

                if (!requestLine.isEmpty()){
                    for (String part : requestLine){
                        System.out.print(part + " ");
                    }
                    System.out.println();
                    for (String header : headers){
                        System.out.println(header);
                    }
                    switch (requestLine.getFirst()) {
                        case "GET":
                            switch (requestLine.get(1)) {
                                case "/users":
                                    statusLine = "HTTP/1.1 200 OK";
                                    responseHeaders.add("Content-Type: application/json");
                                    body = db.toString();
                                    responseHeaders.add("Content-Length: " + body.length());
                                    break;
                                case "/status":
                                    statusLine = "HTTP/1.1 200 OK";
                                    responseHeaders.add("Content-Type: application/json");
                                    body = "Server is running!";
                                    responseHeaders.add("Content-Length: " + body.length());
                                    break;
                            }
                            break;
                        case "POST":
                            switch (requestLine.get(1)) {
                                case "/echo":
                                    char[] toEcho = new char[contentLength];
                                    bufferedReader.read(toEcho, 0, contentLength);
                                    statusLine = "HTTP/1.1 201 Created";
                                    responseHeaders.add("Content-Type: application/json");
                                    body = String.valueOf(toEcho);
                                    responseHeaders.add("Content-Length: " + body.length());
                                    break;
                                case "/":
                                    char[] toAdd = new char[contentLength];
                                    bufferedReader.read(toAdd, 0, contentLength);
                                    statusLine = "HTTP/1.1 201 Created";
                                    db.put(db.size(), String.valueOf(toAdd));
                                    responseHeaders.add("Content-Type: application/json");
                                    body = "201 Created";
                                    responseHeaders.add("Content-Length: " + body.length());
                                    break;
                            }
                            break;
                        case "PUT":
                            char[] toUpdate = new char[contentLength];
                            bufferedReader.read(toUpdate, 0, contentLength);
                            int index = Integer.parseInt(requestLine.get(1).replace("/", ""));
                            db.put(index, String.valueOf(toUpdate));
                            statusLine = "HTTP/1.1 200 OK";
                            responseHeaders.add("Content-Type: application/json");
                            body = db.get(index);
                            responseHeaders.add("Content-Length: " + body.length());
                            break;
                        case "DELETE":
                            int i = Integer.parseInt(requestLine.get(1).replace("/", ""));
                            db.remove(i);
                            statusLine = "HTTP/1.1 204 No Content";
                            responseHeaders.add("Content-Type: application/json");
                            break;
                    }
                    printWriter.println(statusLine);
                    for (String header : responseHeaders) {
                        printWriter.println(header);
                    }
                    printWriter.println();
                    printWriter.println(body);

                    System.out.println();
                    System.out.print(db);
                }

                //Reset everything for next request
                isRequestLine = true;
                requestLine = new ArrayList<>();
                headers = new ArrayList<>();
                contentLength = 0;

                statusLine = "";
                responseHeaders = new ArrayList<>();
                body = "";
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}