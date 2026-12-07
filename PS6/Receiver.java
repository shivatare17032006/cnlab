
import java.net.*;
import java.io.*;
import java.util.*;

class Receiver {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Waiting for Sender...");

        Socket socket = server.accept();

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        int total = in.readInt();
        int window = in.readInt();

        Scanner sc = new Scanner(System.in);

        System.out.println("Receiver Connected!");
        System.out.println("Total Packets: " + total);
        System.out.println("Window Size: " + window);

        System.out.print("Enter packet position to drop (-1 for none): ");
        int drop = sc.nextInt();

        int expected = 0;
        boolean dropped = false;

        while (true) {

            int packet = in.readInt();

            if (packet == -1)
                break;

            System.out.println("Received Packet: " + packet);

            if (packet == drop && !dropped) {

                System.out.println("Packet " + packet + " Lost!");

                dropped = true;
                continue;
            }

            if (packet == expected) {

                System.out.println("Packet Accepted: " + packet);

                expected++;

            } else {

                System.out.println("Out of Order Packet Discarded!");
            }

            // Cumulative ACK: last correctly received packet
            out.writeInt(expected - 1);
            out.flush();

            System.out.println("ACK Sent: " + (expected - 1));
        }

        System.out.println("Transmission Completed.");

        socket.close();
        server.close();
        sc.close();
    }
}
