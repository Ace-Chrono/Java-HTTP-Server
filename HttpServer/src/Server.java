import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    public static void main(String[] args) {
        ConcurrentHashMap<Integer, String> db = new ConcurrentHashMap<>();

        try {
            ServerSocket serverSocket = new ServerSocket(8000);
            System.out.println("Server Started! Listening on port 8000.");

            while(!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("Client Connected! Socket created.");
                ClientHandler clientHandler = new ClientHandler(socket, db);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}