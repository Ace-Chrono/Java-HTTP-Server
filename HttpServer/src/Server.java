import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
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
            String requestLine = "";
            List<String> headers = new ArrayList<>();
            String line;

            while (!(line = bufferedReader.readLine()).isEmpty()){
                if (isRequestLine) {
                    requestLine = line;
                    isRequestLine = false;
                } else {
                    headers.add(line);
                }
            }
            System.out.println(requestLine);
            for (String header : headers){
                System.out.println(header);
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}