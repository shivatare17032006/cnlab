
import java.net.*;
import java.io.*;

class Receiver {

    static String crc(String data, String generator) {
        char[] arr = data.toCharArray();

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

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        int choice = Integer.parseInt(in.readUTF());
        String message = in.readUTF();

        System.out.println("Received Code: " + message);

        if (choice == 1) {

            int[] code = new int[13];

            for (int i = 1; i <= 12; i++)
                code[i] = message.charAt(i - 1) - '0';

            int syndrome = 0;

            for (int p = 1; p <= 8; p *= 2) {
                int parity = 0;

                for (int i = 1; i <= 12; i++) {
                    if ((i & p) != 0)
                        parity ^= code[i];
                }

                if (parity != 0)
                    syndrome += p;
            }

            if (syndrome != 0 && syndrome <= 12) {
                System.out.println("Error at position: " + syndrome);

                code[syndrome] ^= 1;

                System.out.println("Error corrected!");
            } else {
                System.out.println("No error detected.");
            }

            String data = "";

            for (int i = 1; i <= 12; i++) {
                if (i != 1 && i != 2 && i != 4 && i != 8)
                    data += code[i];
            }

            int ascii = Integer.parseInt(data, 2);

            System.out.println("ASCII Value: " + ascii);
            System.out.println("Corrected Character: " + (char) ascii);

        } else if (choice == 2) {

            String generator = "1101";
            String remainder = crc(message, generator);

            if (remainder.contains("1")) {
                System.out.println("Error detected using CRC!");
            } else {
                System.out.println("No error detected using CRC.");

                String data = message.substring(0, 8);
                int ascii = Integer.parseInt(data, 2);

                System.out.println("ASCII Value: " + ascii);
                System.out.println("Received Character: " + (char) ascii);
            }
        }

        in.close();
        socket.close();
        server.close();
    }
}
