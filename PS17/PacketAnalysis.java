
import java.io.*;
import java.util.*;

public class PacketAnalysis {

    static Map<String, Integer> stats = new LinkedHashMap<>();
    static boolean littleEndian;

    static int u8(byte[] p, int i) {
        return p[i] & 0xff;
    }

    static int u16(byte[] p, int i) {
        if (littleEndian)
            return u8(p, i) | (u8(p, i + 1) << 8);
        return (u8(p, i) << 8) | u8(p, i + 1);
    }

    static long u32(byte[] p, int i) {
        if (littleEndian) {
            return ((long) u8(p, i))
                    | ((long) u8(p, i + 1) << 8)
                    | ((long) u8(p, i + 2) << 16)
                    | ((long) u8(p, i + 3) << 24);
        }

        return ((long) u8(p, i) << 24)
                | ((long) u8(p, i + 1) << 16)
                | ((long) u8(p, i + 2) << 8)
                | u8(p, i + 3);
    }

    static String mac(byte[] p, int i) {
        return String.format("%02x:%02x:%02x:%02x:%02x:%02x",
                u8(p, i), u8(p, i + 1), u8(p, i + 2),
                u8(p, i + 3), u8(p, i + 4), u8(p, i + 5));
    }

    static String ip(byte[] p, int i) {
        return u8(p, i) + "." + u8(p, i + 1) + "."
                + u8(p, i + 2) + "." + u8(p, i + 3);
    }

    static String service(int port) {
        switch (port) {
            case 20: case 21: return "FTP";
            case 22: return "SSH";
            case 23: return "Telnet";
            case 25: return "SMTP";
            case 53: return "DNS";
            case 67: case 68: return "DHCP";
            case 80: return "HTTP";
            case 110: return "POP3";
            case 123: return "NTP";
            case 143: return "IMAP";
            case 443: return "HTTPS";
            case 3306: return "MySQL";
            default: return "";
        }
    }

    static void analyzeTCP(byte[] p, int len) {

        if (len < 20) {
            System.out.println("Truncated TCP header");
            return;
        }

        int offset = (u8(p, 12) >> 4) * 4;
        int flags = u8(p, 13);

        System.out.println("\n--- TCP Header ---");
        System.out.println("Source Port: " + u16(p, 0)
                + " " + service(u16(p, 0)));
        System.out.println("Destination Port: " + u16(p, 2)
                + " " + service(u16(p, 2)));
        System.out.println("Sequence Number: " + u32(p, 4));
        System.out.println("Acknowledgment Number: " + u32(p, 8));
        System.out.println("Header Length: " + offset + " bytes");

        System.out.print("Flags: ");
        if ((flags & 0x02) != 0) System.out.print("SYN ");
        if ((flags & 0x10) != 0) System.out.print("ACK ");
        if ((flags & 0x01) != 0) System.out.print("FIN ");
        if ((flags & 0x04) != 0) System.out.print("RST ");
        if ((flags & 0x08) != 0) System.out.print("PSH ");
        if ((flags & 0x20) != 0) System.out.print("URG ");
        System.out.println();

        System.out.println("Window Size: " + u16(p, 14));
        System.out.printf("Checksum: 0x%04x%n", u16(p, 16));

        if (offset >= 20 && offset <= len) {
            System.out.println("Payload Length: " + (len - offset) + " bytes");
        }
    }

    static void analyzeUDP(byte[] p, int len) {

        if (len < 8) {
            System.out.println("Truncated UDP header");
            return;
        }

        System.out.println("\n--- UDP Header ---");
        System.out.println("Source Port: " + u16(p, 0)
                + " " + service(u16(p, 0)));
        System.out.println("Destination Port: " + u16(p, 2)
                + " " + service(u16(p, 2)));
        System.out.println("Length: " + u16(p, 4) + " bytes");
        System.out.printf("Checksum: 0x%04x%n", u16(p, 6));
        System.out.println("Payload Length: " + (len - 8) + " bytes");
    }

    static void analyzeIP(byte[] p, int len) {

        if (len < 20) {
            System.out.println("Truncated IP header");
            return;
        }

        int version = u8(p, 0) >> 4;
        int ihl = (u8(p, 0) & 15) * 4;
        int protocol = u8(p, 9);
        int total = u16(p, 2);
        int fragment = u16(p, 6);

        if (version != 4 || ihl < 20 || ihl > len) {
            System.out.println("Invalid IPv4 header");
            return;
        }

        String name = protocol == 6 ? "TCP"
                : protocol == 17 ? "UDP"
                : protocol == 1 ? "ICMP" : "Other";

        System.out.println("\n--- IPv4 Header ---");
        System.out.println("Version: " + version);
        System.out.println("Header Length: " + ihl + " bytes");
        System.out.println("Type of Service: " + u8(p, 1));
        System.out.println("Total Length: " + total);
        System.out.println("Identification: " + u16(p, 4));
        System.out.println("TTL: " + u8(p, 8));
        System.out.println("Protocol: " + protocol + " (" + name + ")");
        System.out.printf("Header Checksum: 0x%04x%n", u16(p, 10));
        System.out.println("Source IP: " + ip(p, 12));
        System.out.println("Destination IP: " + ip(p, 16));

        stats.put(name, stats.getOrDefault(name, 0) + 1);

        int packetLength = Math.min(total, len);
        int dataLength = packetLength - ihl;

        // Do not interpret non-initial IP fragments as TCP/UDP headers.
        if ((fragment & 0x1fff) != 0 || dataLength < 0)
            return;

        byte[] data = Arrays.copyOfRange(p, ihl, packetLength);

        if (protocol == 6)
            analyzeTCP(data, data.length);
        else if (protocol == 17)
            analyzeUDP(data, data.length);
    }

    static void analyzeFrame(int no, byte[] p) {

        System.out.println("\n========== PACKET " + no
                + " (" + p.length + " bytes) ==========");

        if (p.length < 14) {
            System.out.println("Truncated Ethernet frame");
            return;
        }

        int type = u16(p, 12);

        System.out.println("\n--- Ethernet Header ---");
        System.out.println("Destination MAC: " + mac(p, 0));
        System.out.println("Source MAC: " + mac(p, 6));

        String typeName = type == 0x0800 ? "IPv4"
                : type == 0x0806 ? "ARP"
                : type == 0x86dd ? "IPv6" : "Other";

        System.out.printf("EtherType: 0x%04x (%s)%n", type, typeName);

        stats.put("Ethernet",
                stats.getOrDefault("Ethernet", 0) + 1);

        if (type == 0x0800) {
            analyzeIP(Arrays.copyOfRange(p, 14, p.length),
                    p.length - 14);
        } else if (type == 0x0806) {
            System.out.println("ARP packet");
        } else if (type == 0x86dd) {
            System.out.println("IPv6 packet (not decoded)");
        }
    }

    static int analyzeFile(String file, int maxPackets)
            throws IOException {

        try (DataInputStream in = new DataInputStream(
                new FileInputStream(file))) {

            byte[] gh = new byte[24];
            in.readFully(gh);

            // Identify PCAP byte order.
            if (u8(gh, 0) == 0xd4 && u8(gh, 1) == 0xc3
                    && u8(gh, 2) == 0xb2 && u8(gh, 3) == 0xa1) {
                littleEndian = true;
            } else if (u8(gh, 0) == 0xa1 && u8(gh, 1) == 0xb2
                    && u8(gh, 2) == 0xc3 && u8(gh, 3) == 0xd4) {
                littleEndian = false;
            } else if (u8(gh, 0) == 0x0a && u8(gh, 1) == 0x0d
                    && u8(gh, 2) == 0x0d && u8(gh, 3) == 0x0a) {
                System.out.println("PCAPNG not supported. Save as PCAP.");
                return 1;
            } else {
                System.out.println("Invalid PCAP file.");
                return 1;
            }

            System.out.println("PCAP Version: "
                    + u16(gh, 4) + "." + u16(gh, 6));

            int linkType = (int) u32(gh, 20);

            if (linkType != 1) {
                System.out.println("Only Ethernet captures are supported.");
                return 1;
            }

            int count = 0;

            while (maxPackets <= 0 || count < maxPackets) {

                byte[] ph = new byte[16];

                try {
                    in.readFully(ph);
                } catch (EOFException e) {
                    break;
                }

                long capLen = u32(ph, 8);
                if (capLen > 262144) {
                    System.out.println("Invalid packet length.");
                    break;
                }

                byte[] packet = new byte[(int) capLen];

                try {
                    in.readFully(packet);
                } catch (EOFException e) {
                    System.out.println("Incomplete packet.");
                    break;
                }

                analyzeFrame(++count, packet);
            }

            System.out.println("\nTotal Packets Analyzed: " + count);
            return 0;
        }
    }

    static void printStats() {
        System.out.println("\n========== SUMMARY ==========");

        for (String key : stats.keySet()) {
            System.out.println(key + ": " + stats.get(key));
        }
    }

    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println(
                "Usage: java PacketAnalysis capture.pcap [max_packets]"
            );
            return;
        }

        int max = args.length >= 2
                ? Integer.parseInt(args[1]) : 0;

        try {
            int result = analyzeFile(args[0], max);

            if (result == 0)
                printStats();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
