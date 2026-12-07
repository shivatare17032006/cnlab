
import java.net.*;
import java.io.*;
import java.util.*;

public class Client {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Server IP: ");
        String ip = sc.nextLine();

        Socket socket = new Socket(ip, 5000);

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        System.out.println("1. Say Hello");
        System.out.println("2. File Transfer");

        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        out.writeInt(choice);

        if (choice == 1) {

            // Say Hello

            System.out.print("Enter message: ");
            String msg = sc.nextLine();

            out.writeUTF(msg);
            out.flush();

            String reply = in.readUTF();

            System.out.println("Server: " + reply);

        } else if (choice == 2) {

            // File Transfer

            System.out.print("Enter file path: ");
            String path = sc.nextLine();

            File file = new File(path);

            if (!file.isFile()) {
                System.out.println("File not found!");
                socket.close();
                sc.close();
                return;
            }

            out.writeUTF(file.getName());
            out.writeLong(file.length());

            FileInputStream fis =
                new FileInputStream(file);

            byte[] buffer = new byte[4096];

            int count;

            while ((count = fis.read(buffer)) != -1) {

                out.write(buffer, 0, count);
            }

            out.flush();
            fis.close();

            System.out.println(in.readUTF());
        }

        socket.close();
        sc.close();
    }
}
