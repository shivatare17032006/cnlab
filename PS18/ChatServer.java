
import java.net.*;
import java.io.*;
import java.util.*;

public class ChatServer {

    static ArrayList<PrintWriter> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Chat Server Started...");

        while (true) {

            Socket socket = server.accept();

            System.out.println("Client Connected");

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            synchronized (clients) {
                clients.add(out);
            }

            Thread t = new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

                    String msg;

                    while ((msg = in.readLine()) != null) {

                        System.out.println("Received: " + msg);

                        synchronized (clients) {
                            for (PrintWriter client : clients) {
                                client.println(msg);
                            }
                        }

                        if (msg.equalsIgnoreCase("exit")) {
                            break;
                        }
                    }

                } catch (Exception e) {
                    System.out.println("Client Disconnected");
                } finally {
                    synchronized (clients) {
                        clients.remove(out);
                    }

                    try {
                        socket.close();
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }
            });

            t.start();
        }
    }
}
