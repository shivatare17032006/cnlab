package PS11;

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

        System.out.println("1. Arithmetic Calculator");
        System.out.println("2. Trigonometry Calculator");

        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        out.writeInt(choice);

        if (choice == 1) {

            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");

            System.out.print("Enter operation: ");
            int operation = sc.nextInt();

            System.out.print("Enter first number: ");
            double a = sc.nextDouble();

            System.out.print("Enter second number: ");
            double b = sc.nextDouble();

            out.writeInt(operation);
            out.writeDouble(a);
            out.writeDouble(b);

        } else if (choice == 2) {

            System.out.println("1. Sin");
            System.out.println("2. Cos");
            System.out.println("3. Tan");

            System.out.print("Enter operation: ");
            int operation = sc.nextInt();

            System.out.print("Enter angle in degrees: ");
            double angle = sc.nextDouble();

            out.writeInt(operation);
            out.writeDouble(angle);
            out.writeDouble(0);
        }

        out.flush();

        String result = in.readUTF();

        System.out.println("Result from Server: " + result);

        socket.close();
        sc.close();
        https://github.com/shivatare17032006/cnlab
    }
}
