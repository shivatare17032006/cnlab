import java.util.*;
import java.net.*;
import java.io.*;

public class Client10 {
    public static void main(String[] args) throws Exception{
        Scanner sc=new Scanner(System.in);
        System.out.print("Enter ip address of receiver:");
        String ip=sc.nextLine();
        Socket socket=new Socket(ip,5000);
        DataOutputStream out =new DataOutputStream(socket.getOutputStream());
        DataInputStream in=new DataInputStream(socket.getInputStream());

        System.out.println("\n1)hello\n2)file transfer ");
        int choice=sc.nextInt();
        out.writeInt(choice);
        if(choice==1){
          System.out.print("\n enter message:");
          String message=sc.nextLine();
          out.writeUTF(message);
          String reply=in.readUTF();
          System.out.print("\nserver reply: "+ reply);

        }else if(choice==2){
            System.out.print("\n enter file path:");
            String path=sc.nextLine();
            File file=new File(path);
            if(!file.isFile()){
                System.out.println("\n file not exits");
                in.close();
                socket.close();

            }
            out.writeUTF(file.getName());
            out.writeLong(file.length());
            FileInputStream fis=new FileInputStream(file);
            byte buffer[]=new byte [4096];
            int count;
            while((count=fis.read(buffer))!=-1){
                 out.write(buffer,0,count);
            }

            out.flush();
            fis.close();
        }

socket.close();
    }
}
