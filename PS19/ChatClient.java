
import java.net.*;
import java.io.*;
import java.util.*;

public class ChatClient {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Server IP: ");
        String ip = sc.nextLine();

        DatagramSocket socket = new DatagramSocket();

        InetAddress address = InetAddress.getByName(ip);

        System.out.println("Connected to UDP Chat Server!");

        // Thread for receiving messages
        Thread receive = new Thread(() -> {
            try {
                byte[] buffer = new byte[1024];

                while (true) {
                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String msg = new String(
                            packet.getData(), 0, packet.getLength());

                    System.out.println("Received: " + msg);
                }

            } catch (Exception e) {
                System.out.println("Disconnected from server");
            }
        });

        // Thread for sending messages
        Thread send = new Thread(() -> {
            try {
                while (true) {
                    String msg = sc.nextLine();

                    byte[] data = msg.getBytes();

                    DatagramPacket packet = new DatagramPacket(
                            data, data.length, address, 5000);

                    socket.send(packet);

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
