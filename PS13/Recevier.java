
import java.net.*;
import java.io.*;

class Receiver {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5000);
        byte[] buffer = new byte[65507];

        System.out.println("Waiting for files...");

        for (int f = 0; f < 4; f++) {
            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            DataInputStream meta = new DataInputStream(
                    new ByteArrayInputStream(
                            packet.getData(), 0, packet.getLength()));

            meta.readByte(); // Metadata type
            String fileName = meta.readUTF();
            long fileSize = meta.readLong();
            int totalChunks = meta.readInt();

            byte[][] chunks = new byte[totalChunks][];
            System.out.println("\nReceiving: " + fileName);

            while (true) {
                packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                DataInputStream in = new DataInputStream(
                        new ByteArrayInputStream(
                                packet.getData(), 0, packet.getLength()));

                byte type = in.readByte();

                if (type == 3) {
                    break;
                }

                if (type == 2) {
                    int index = in.readInt();
                    int length = in.readInt();

                    if (index >= 0 && index < totalChunks) {
                        chunks[index] = new byte[length];
                        in.readFully(chunks[index]);
                    }
                }
            }

            FileOutputStream fos =
                    new FileOutputStream("received_" + fileName);

            boolean complete = true;

            for (byte[] chunk : chunks) {
                if (chunk == null) {
                    complete = false;
                    continue;
                }
                fos.write(chunk);
            }

            fos.close();

            if (complete) {
                System.out.println("File received successfully!");
            } else {
                System.out.println("Some UDP packets were lost!");
            }
        }

        socket.close();
        System.out.println("\nAll transfers finished.");
    }
}
