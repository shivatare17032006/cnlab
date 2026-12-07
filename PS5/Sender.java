
import java.net.*;
import java.io.*;
import java.util.*;

class Sender {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        Socket socket = new Socket(ip, 5000);

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        // Take complete message once
        System.out.print("Enter message: ");
        String message = sc.nextLine();

        // Divide message into frames
        int frameSize = 3;
        int n = (int) Math.ceil((double) message.length() / frameSize);

        out.writeInt(n);

        int sequence = 0;

        for (int i = 0; i < n; i++) {

            String data = message.substring(
                i * frameSize,
                Math.min((i + 1) * frameSize, message.length())
            );

            boolean acknowledged = false;

            while (!acknowledged) {

                String frame = sequence + ":" + data;

                System.out.println("Sending Frame: " + frame);

                out.writeUTF(frame);
                out.flush();

                try {
                    socket.setSoTimeout(5000);

                    String ack = in.readUTF();

                    if (ack.equals("ACK:" + (1 - sequence))) {

                        System.out.println("ACK received: " + ack);

                        acknowledged = true;
                        sequence = 1 - sequence;

                    } else {
                        System.out.println("Wrong ACK. Retransmitting...");
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("Timeout! Retransmitting...");
                }
            }
        }

        System.out.println("All frames transmitted successfully.");

        socket.close();
        sc.close();
    }
}
