
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

class Sender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        DatagramSocket socket = new DatagramSocket();

        System.out.print("Enter Receiver IP: ");
        String ip = sc.nextLine();

        InetAddress address = InetAddress.getByName(ip);
        int port = 5000;
        int chunkSize = 1024;

        String[] types = {"Script", "Text", "Audio", "Video"};

        for (String type : types) {
            System.out.print("Enter " + type + " file path: ");
            String path = sc.nextLine();

            File file = new File(path);
            byte[] data = Files.readAllBytes(file.toPath());

            int totalChunks =
                    (int) Math.ceil((double) data.length / chunkSize);

            // Send file metadata
            ByteArrayOutputStream mb = new ByteArrayOutputStream();
            DataOutputStream meta = new DataOutputStream(mb);

            meta.writeByte(1);
            meta.writeUTF(file.getName());
            meta.writeLong(data.length);
            meta.writeInt(totalChunks);

            byte[] metadata = mb.toByteArray();
            socket.send(new DatagramPacket(
                    metadata, metadata.length, address, port));

            // Send file data in chunks
            for (int i = 0; i < totalChunks; i++) {
                int start = i * chunkSize;
                int length = Math.min(chunkSize, data.length - start);

                ByteArrayOutputStream db = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(db);

                out.writeByte(2);
                out.writeInt(i);
                out.writeInt(length);
                out.write(data, start, length);

                byte[] chunk = db.toByteArray();

                socket.send(new DatagramPacket(
                        chunk, chunk.length, address, port));

                Thread.sleep(5);
            }

            // End of current file
            byte[] end = {3};
            socket.send(new DatagramPacket(end, end.length, address, port));

            System.out.println(type + " file sent: " + file.getName());
        }

        socket.close();
        sc.close();

        System.out.println("All files sent!");
    }
}
