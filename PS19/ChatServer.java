
import java.net.*;
import java.io.*;
import java.util.*;

public class ChatServer {

    static ArrayList<InetSocketAddress> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        DatagramSocket server = new DatagramSocket(5000);

        System.out.println("UDP Chat Server Started...");

        Thread receive = new Thread(() -> {
            byte[] buffer = new byte[1024];

            while (true) {
                try {
                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                    server.receive(packet);

                    InetSocketAddress client =
                            new InetSocketAddress(
                                    packet.getAddress(), packet.getPort());

                    synchronized (clients) {
                        if (!clients.contains(client)) {
                            clients.add(client);
                            System.out.println("Client Connected: " + client);
                        }
                    }

                    String msg = new String(
                            packet.getData(), 0, packet.getLength());

                    System.out.println("Received: " + msg);

                    byte[] data = msg.getBytes();

                    synchronized (clients) {
                        for (InetSocketAddress c : clients) {
                            DatagramPacket reply = new DatagramPacket(
                                    data, data.length,
                                    c.getAddress(), c.getPort());

                            server.send(reply);
                        }
                    }

                    if (msg.equalsIgnoreCase("exit")) {
                        synchronized (clients) {
                            clients.remove(client);
                        }
                    }

                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        });

        receive.start();
    }
}
