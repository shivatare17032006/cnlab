
import java.net.*;
import java.util.*;

public class DNSLookup {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("Enter domain name or IP address:");
        String input = sc.nextLine();

        InetAddress address = InetAddress.getByName(input);

        System.out.println("IP Address: " + address.getHostAddress());
        System.out.println("Host Name: " + address.getHostName());

        sc.close();
    }
}
