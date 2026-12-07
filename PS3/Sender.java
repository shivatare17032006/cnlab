
import java.net.*;
import java.io.*;
import java.util.*;

class Sender {

    static String crc(String data, String generator) {
        String temp = data;

        for (int i = 0; i < generator.length() - 1; i++)
            temp += "0";

        char[] arr = temp.toCharArray();

        for (int i = 0; i <= arr.length - generator.length(); i++) {
            if (arr[i] == '1') {
                for (int j = 0; j < generator.length(); j++) {
                    arr[i + j] =
                        (arr[i + j] == generator.charAt(j)) ? '0' : '1';
                }
            }
        }

        return new String(arr).substring(
            arr.length - generator.length() + 1);
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        System.out.println("1. Hamming Code");
        System.out.println("2. CRC");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        System.out.print("Enter character: ");
        char ch = sc.next().charAt(0);

        int ascii = (int) ch;
        String data = Integer.toBinaryString(ascii);

        while (data.length() < 8)
            data = "0" + data;

        System.out.println("ASCII Value: " + ascii);
        System.out.println("Binary Data: " + data);

        String message = "";

        if (choice == 1) {

            int[] code = new int[13];
            int j = 0;

            for (int i = 1; i <= 12; i++) {
                if (i == 1 || i == 2 || i == 4 || i == 8)
                    continue;

                code[i] = data.charAt(j++) - '0';
            }

            for (int p = 1; p <= 8; p *= 2) {
                int parity = 0;

                for (int i = 1; i <= 12; i++) {
                    if ((i & p) != 0)
                        parity ^= code[i];
                }

                code[p] = parity;
            }

            for (int i = 1; i <= 12; i++)
                message += code[i];

            System.out.println("Hamming Code: " + message);

        } else if (choice == 2) {

            String generator = "1101";
            String remainder = crc(data, generator);

            message = data + remainder;

            System.out.println("CRC Code: " + message);

        } else {
            System.out.println("Invalid choice!");
            sc.close();
            return;
        }

        System.out.print("Enter error position (0 for no error): ");
        int error = sc.nextInt();

        if (error >= 1 && error <= message.length()) {
            char[] arr = message.toCharArray();

            arr[error - 1] =
                (arr[error - 1] == '0') ? '1' : '0';

            message = new String(arr);
        }

        Socket socket = new Socket(ip, 5000);

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        out.writeUTF(String.valueOf(choice));
        out.writeUTF(message);

        System.out.println("Data sent successfully!");

        socket.close();
        sc.close();
    }
}
