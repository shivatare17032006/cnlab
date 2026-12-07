
import java.net.*;
import java.io.*;
import java.util.*;

class Sender {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        System.out.print("Enter total packets: ");
        int total = sc.nextInt();

        System.out.print("Enter window size: ");
        int window = sc.nextInt();

        Socket socket = new Socket(ip, 5000);

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        out.writeInt(total);
        out.writeInt(window);
        out.flush();

        int base = 0;
        int next = 0;

        System.out.println("Go Back N Sender Started");

        while (base < total) {

            // Send packets within window
            while (next < base + window && next < total) {

                System.out.println("Sending Packet: " + next);

                out.writeInt(next);
                out.flush();

                next++;
            }

            try {

                socket.setSoTimeout(3000);

                int ack = in.readInt();

                System.out.println("ACK Received: " + ack);

                if (ack >= base) {
                    base = ack + 1;
                }

            } catch (SocketTimeoutException e) {

                System.out.println("Timeout!");

                // Go Back N: retransmit all outstanding packets
                next = base;

                while (next < base + window && next < total) {

                    System.out.println("Retransmitting Packet: " + next);

                    out.writeInt(next);
                    out.flush();

                    next++;
                }
            }
        }

        out.writeInt(-1);
        out.flush();

        System.out.println("All Packets Sent Successfully!");

        socket.close();
        sc.close();
    }
}
