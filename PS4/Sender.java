
import java.net.*;
import java.io.*;
import java.util.*;

class Sender {

    // Calculate CRC remainder using XOR division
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

        Scanner sc = new Scanner(System.in);

        String generator = "10011";

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        System.out.print("Enter data bits: ");
        String data = sc.nextLine();

        // Append zeros to data
        String appended = data + "0000";

        // Calculate CRC remainder
        String remainder = crc(appended, generator);

        // Create original codeword
        String codeword = data + remainder;

        System.out.println("CRC Remainder: " + remainder);
        System.out.println("CRC Codeword: " + codeword);

        // Introduce optional error
        System.out.print("Enter error position (0 for no error): ");
        int error = sc.nextInt();

        String transmitted = codeword;

        if (error >= 1 && error <= codeword.length()) {

            char[] temp = transmitted.toCharArray();

            int pos = error - 1;
            temp[pos] = (temp[pos] == '0') ? '1' : '0';

            transmitted = new String(temp);
        }

        Socket socket = new Socket(ip, 5000);

        DataOutputStream out =
            new DataOutputStream(socket.getOutputStream());

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        // Send possibly corrupted frame
        out.writeUTF(transmitted);
        out.flush();

        System.out.println("Transmitted Frame: " + transmitted);

        // Receive ACK or NACK
        String response = in.readUTF();

        System.out.println("Receiver Response: " + response);

        // Retransmit original frame if error detected
        if (response.equals("NACK")) {

            System.out.println("Retransmitting original frame...");

            out.writeUTF(codeword);
            out.flush();

            response = in.readUTF();

            System.out.println("Final Response: " + response);
        }

        socket.close();
        sc.close();
    }
}
