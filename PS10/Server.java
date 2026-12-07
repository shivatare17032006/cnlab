
import java.net.*;
import java.io.*;
import java.util.*;

public class Server {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Waiting for client...");

        Socket socket = server.accept();

        System.out.println("Client connected!");

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        int choice = in.readInt();

        if (choice == 1) {

            // Say Hello

            String msg = in.readUTF();

            System.out.println("Client: " + msg);

            System.out.print("Enter reply: ");
            String reply = sc.nextLine();

            out.writeUTF(reply);
            out.flush();

        } else if (choice == 2) {

            // File Transfer

            String fileName = in.readUTF();

            long size = in.readLong();

            FileOutputStream fos =
                new FileOutputStream("received_" + fileName);

            byte[] buffer = new byte[4096];

            long remaining = size;

            while (remaining > 0) {

                int count = in.read(buffer, 0,
                    (int)Math.min(buffer.length, remaining));

                if (count == -1)
                    throw new EOFException("Transfer interrupted");

                fos.write(buffer, 0, count);

                remaining -= count;
            }

            fos.close();

            System.out.println("File received successfully!");
            System.out.println("Saved as: received_" + fileName);

            out.writeUTF("File received successfully!");
            out.flush();
        }

        socket.close();
        server.close();
        sc.close();
    }
}


