
import java.net.*;
import java.io.*;
import java.util.*;

class Sender {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        System.out.print("Enter total number of packets: ");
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

        boolean[] acked = new boolean[total];

        int base = 0;
        int next = 0;

        System.out.println("Selective Repeat Sender Started");

        while (base < total) {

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

                if (ack >= 0 && ack < total)
                    acked[ack] = true;

                while (base < total && acked[base])
                    base++;

            } catch (SocketTimeoutException e) {

                System.out.println("Timeout!");

                for (int i = base; i < next; i++) {

                    if (!acked[i]) {

                        System.out.println("Retransmitting Packet: " + i);

                        out.writeInt(i);
                        out.flush();
                    }
                }
            }
        }

        out.writeInt(-1);
        out.flush();

        System.out.println("All Packets Acknowledged!");
        System.out.println("Transmission Completed.");

        socket.close();
        sc.close();
    }
}
