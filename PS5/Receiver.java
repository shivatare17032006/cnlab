
import java.net.*;
import java.io.*;

class Receiver {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        int n = in.readInt();

        int expected = 0;

        StringBuilder message = new StringBuilder();

        for (int i = 0; i < n; ) {

            String frame = in.readUTF();

            String[] parts = frame.split(":", 2);

            int sequence = Integer.parseInt(parts[0]);
            String data = parts[1];

            if (sequence == expected) {

                System.out.println("Received Frame: " + frame);

                message.append(data);

                expected = 1 - expected;
                i++;

            } else {

                System.out.println("Duplicate Frame: " + frame);
            }

            // Send acknowledgement
            out.writeUTF("ACK:" + expected);
            out.flush();

            System.out.println("Sent ACK: " + expected);
        }

        System.out.println("\nComplete Message: " + message);

        socket.close();
        server.close();
    }
}
