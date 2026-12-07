import java.util.*;
import java.net.*;
import java.io.*;

public class Sender3 {
    public static void main(String[] args)  throws Exception{
        Scanner sc=new Scanner(System.in);
        System.out.print("Enter ip address of reciever: ");
        String ip=sc.nextLine();
        System.out.print("\n enter character to send:");
        char ch=sc.nextLine().charAt(0);
        int ascii=(int) ch;
        int [] data=new int[9];

        for(int i=8;i>0;i--){
            data[i]=ascii%2;
            ascii=ascii/2;

        }
         int j=1;
        int codeword[]=new int[13];

        for(int i=1;i<13;i++){
            if(i!=1 && i!=2 && i!=4 && i!=8){
                codeword[i]=data[j++];

            }
        }
int parity=0;
      for(int p=1;p<13;p=p*2){
          parity=0;
        for(int i=1;i<13;i++){
            if((p&i)!=0){
               parity=parity^codeword[i];

            }
        }

        codeword[p]=parity;
      }


      System.out.print("\n enter bit pos where you want to introduced error (else 0 for no error): ");
      int pos=sc.nextInt();
      if(pos>=1 && pos<13){
        codeword[pos]=codeword[pos]^1;
      }
      else if(pos==0){
        System.out.println("no error ");  
    }else{
        System.out.println("\n bit position is invalid");
      }

      System.out.print("\n data to be send :");
      StringBuilder sb=new StringBuilder("");
      
      for(int i=1;i<13;i++){
        System.out.print(codeword[i]);
        sb.append(codeword[i]);
      }
      


      Socket socket=new Socket(ip,5000);
      DataOutputStream out=new DataOutputStream(socket.getOutputStream());
     out.writeUTF(sb.toString());

     out.flush();
     socket.close();
     sc.close();




    }
}
