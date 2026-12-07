
import java.net.*;
import java.io.*;

public class Server {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);
        System.out.println("Waiting for client...");

        Socket socket = server.accept();
        System.out.println("Client connected!");

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        int choice = in.readInt();
        int operation = in.readInt();

        double a = in.readDouble();
        double b = 0;

        String result = "";

        if (choice == 1) {
            b = in.readDouble();

            switch (operation) {
                case 1:
                    result = String.valueOf(a + b);
                    break;

                case 2:
                    result = String.valueOf(a - b);
                    break;

                case 3:
                    result = String.valueOf(a * b);
                    break;

                case 4:
                    if (b == 0)
                        result = "Cannot divide by zero";
                    else
                        result = String.valueOf(a / b);
                    break;
            }

        } else if (choice == 2) {

            double radians = Math.toRadians(a);

            switch (operation) {
                case 1:
                    result = String.valueOf(Math.sin(radians));
                    break;

                case 2:
                    result = String.valueOf(Math.cos(radians));
                    break;

                case 3:
                    result = String.valueOf(Math.tan(radians));
                    break;
            }
        }

        System.out.println("Result: " + result);

        out.writeUTF(result);
        out.flush();

        socket.close();
        server.close();
    }
}

