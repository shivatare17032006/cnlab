import java.util.*;
import java.net.*;
import  java.io.*;
public class Receiver3 {
    public static void main(String[] args)throws Exception {
        ServerSocket  server=new ServerSocket(5000);
        System.out.println("Waiting for sender...");
        Socket socket=server.accept();
        DataInputStream in =new DataInputStream(socket.getInputStream());
        String message=in.readUTF();
        int []code=new int[13];
        for(int i=1;i<13;i++){
            code[i]=message.charAt(i-1)-'0';

        }


        int syndrome=0;
        int parity=0;
        for(int p=1;p<13;p=p*2){
         parity=0;
         for(int i=1;i<13;i++){
            if((p&i)!=0){
                parity=parity^code[i];
            }
         }
         if(parity!=0){
            syndrome+=p;
         }
        }



        if(syndrome>0 && syndrome<13){
            System.out.println("\n error deteced at pos :"+ syndrome);
            code[syndrome]=code[syndrome]^1;
            System.out.println("error corrected");
        }else{
            System.out.println("no error detected ");
        }
        

        int data[]=new int[9];
        int j=1;
        for(int i=1;i<13;i++){
            if(i!=1 && i!=2 && i!=4 && i!=8){
                data[j++]=code[i];
            }
        }

        int ascii=0;
        for(int i=1;i<9;i++){
            ascii=ascii*2+data[i];
        }

        char ch=(char) ascii;
         System.out.println("Corrected Character: " + ch);
         in.close();
         socket.close();
         server.close();



    }
}
