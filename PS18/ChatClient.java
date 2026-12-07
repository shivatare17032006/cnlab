
import java.net.*;
import java.io.*;
import java.util.*;

public class ChatClient {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Server IP: ");
        String ip = sc.nextLine();

        Socket socket = new Socket(ip, 5000);

        System.out.println("Connected to Chat Server!");

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        // Thread for receiving messages
        Thread receive = new Thread(() -> {
            try {
                String msg;

                while ((msg = in.readLine()) != null) {
                    System.out.println("Received: " + msg);
                }

            } catch (Exception e) {
                System.out.println("Disconnected from server");
            }
        });

        // Thread for sending messages
        Thread send = new Thread(() -> {
            try {
                BufferedReader keyboard = new BufferedReader(
                        new InputStreamReader(System.in));

                String msg;

                while ((msg = keyboard.readLine()) != null) {

                    out.println(msg);

                    if (msg.equalsIgnoreCase("exit")) {
                        socket.close();
                        break;
                    }
                }

            } catch (Exception e) {
                System.out.println("Connection closed");
            }
        });

        receive.start();
        send.start();
    }
}
