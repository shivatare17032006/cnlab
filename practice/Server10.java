import java.util.*;
import  java.net.*;
import java.io.*;
public class Server10 {
    public static void main(String[] args) throws Exception{
        Scanner sc=new Scanner(System.in);
        ServerSocket server=new ServerSocket(5000);
        System.out.println("wating for clinet");
        Socket socket=server.accept();
        System.out.println("clinet connected");
        DataInputStream in=new DataInputStream(socket.getInputStream());
        DataOutputStream out=new DataOutputStream(socket.getOutputStream());
        int choice=in.readInt();

        if(choice==1){
            String clientmessage=in.readUTF();
            System.out.print("client:"+ clientmessage);
            System.out.print("\n enter message :");
            String message=sc.nextLine();

            out.writeUTF(message);
            out.flush();

        }else if (choice==2){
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


        server.close();
        socket.close();
        sc.close();
    }
}
