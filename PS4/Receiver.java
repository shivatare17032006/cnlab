
import java.net.*;
import java.io.*;

class Receiver {

    // Calculate CRC remainder
    static String crc(String data, String generator) {

        char[] bits = data.toCharArray();
        int n = generator.length();

        for (int i = 0; i <= bits.length - n; i++) {

            if (bits[i] == '1') {

                for (int j = 0; j < n; j++) {
                    bits[i + j] =
                        (bits[i + j] == generator.charAt(j))
                        ? '0' : '1';
                }
            }
        }

        return new String(bits, bits.length - n + 1, n - 1);
    }

    public static void main(String[] args) throws Exception {

        String generator = "10011";

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        // Receive first frame
        String frame = in.readUTF();

        System.out.println("Received Frame: " + frame);

        // Check CRC remainder
        String remainder = crc(frame, generator);

        System.out.println("CRC Remainder: " + remainder);

        if (remainder.equals("0000")) {

            System.out.println("No error detected.");
            System.out.println("Data received successfully.");

            out.writeUTF("ACK");

        } else {

            System.out.println("Error detected!");
            System.out.println("Requesting retransmission...");

            out.writeUTF("NACK");
            out.flush();

            // Receive retransmitted original frame
            frame = in.readUTF();

            System.out.println("Retransmitted Frame: " + frame);

            remainder = crc(frame, generator);

            System.out.println("New CRC Remainder: " + remainder);

            if (remainder.equals("0000")) {
                System.out.println("No error after retransmission.");
                System.out.println("Data received successfully.");

                out.writeUTF("ACK");
            } else {
                System.out.println("Error still exists.");
                out.writeUTF("NACK");
            }
        }

        out.flush();

        socket.close();
        server.close();
    }
}

