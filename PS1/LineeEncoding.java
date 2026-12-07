
import java.util.Scanner;
//1011011

public class LineeEncoding {

    // 1. Unipolar NRZ
    static void unipolarNRZ(String bits) {

        System.out.println("Unipolar NRZ\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                System.out.print("|___");
            else
                System.out.print("|   ");
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|___");

        System.out.println(" Ref line");

        for (char bit : bits.toCharArray())
            System.out.print("|   ");

        System.out.println();
    }

    // 2. Polar NRZ-L
    static void polarNRZ(String bits) {

        System.out.println("Polar NRZ-L\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '0')
                System.out.print("|___");
            else
                System.out.print("|   ");
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|___");

        System.out.println(" Ref line");

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                System.out.print("|___");
            else
                System.out.print("|   ");
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|   ");

        System.out.println();
    }

    // 3. NRZ Inverted (NRZ-I)
    static void nrzInverted(String bits) {

        int level = 0;

        System.out.println("NRZ Inverted\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                level = 1 - level;

            if (level == 1)
                System.out.print(" ___");
            else
                System.out.print("    ");
        }
        System.out.println();

        level = 0;

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                level = 1 - level;

            if (level == 1)
                System.out.print("|___");
            else
                System.out.print("|___");
        }
        System.out.println(" Ref line");

        level = 0;

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                level = 1 - level;

            if (level == 1)
                System.out.print("|   ");
            else
                System.out.print("|___");
        }
        System.out.println();
    }

    // 4. Bipolar Encoding (AMI)
    static void bipolarAMI(String bits) {

        int polarity = 1;

        System.out.println("Bipolar Encoding (AMI)\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '1') {
                if (polarity == 1)
                    System.out.print("|___");
                else
                    System.out.print("|   ");

                polarity *= -1;
            } else {
                System.out.print("|   ");
            }
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|___");

        System.out.println(" Ref line");

        polarity = 1;

        for (char bit : bits.toCharArray()) {
            if (bit == '1') {
                if (polarity == -1)
                    System.out.print("|___");
                else
                    System.out.print("|   ");

                polarity *= -1;
            } else {
                System.out.print("|   ");
            }
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|   ");

        System.out.println();
    }

    // 5. Manchester Encoding
    static void manchester(String bits) {

        System.out.println("Manchester Encoding\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '0')
                System.out.print("|__   ");
            else
                System.out.print("|   __");
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|__|__");

        System.out.println(" Ref line");

        for (char bit : bits.toCharArray()) {
            if (bit == '1')
                System.out.print("|__|  ");
            else
                System.out.print("|  |__");
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|     ");

        System.out.println();
    }

    // 6. Differential Manchester Encoding
    static void differentialManchester(String bits) {

        int level = 1;

        System.out.println("Differential Manchester\n");

        for (char bit : bits.toCharArray()) {
            if (bit == '0')
                level = 1 - level;

            if (level == 1)
                System.out.print("|__   ");
            else
                System.out.print("|   __");

            level = 1 - level;
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|__|__");

        System.out.println(" Ref line");

        level = 1;

        for (char bit : bits.toCharArray()) {
            if (bit == '0')
                level = 1 - level;

            if (level == 1)
                System.out.print("|  |__");
            else
                System.out.print("|__|  ");

            level = 1 - level;
        }
        System.out.println();

        for (char bit : bits.toCharArray())
            System.out.print("|     ");

        System.out.println();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Binary Data: ");
        String bits = sc.next();

        int choice;

        do {
            System.out.println("\n===== LINE ENCODING MENU =====");
            System.out.println("1. Unipolar NRZ");
            System.out.println("2. Polar NRZ");
            System.out.println("3. NRZ Inverted");
            System.out.println("4. Bipolar Encoding (AMI)");
            System.out.println("5. Manchester Encoding");
            System.out.println("6. Differential Manchester Encoding");
            System.out.println("7. Show All");
            System.out.println("0. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            System.out.println();

            switch (choice) {

                case 1:
                    unipolarNRZ(bits);
                    break;

                case 2:
                    polarNRZ(bits);
                    break;

                case 3:
                    nrzInverted(bits);
                    break;

                case 4:
                    bipolarAMI(bits);
                    break;

                case 5:
                    manchester(bits);
                    break;

                case 6:
                    differentialManchester(bits);
                    break;

                case 7:
                    unipolarNRZ(bits);
                    polarNRZ(bits);
                    nrzInverted(bits);
                    bipolarAMI(bits);
                    manchester(bits);
                    differentialManchester(bits);
                    break;

                case 0:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);

        sc.close();
    }
}





// ### **Assignment: Implementation of Different Line Encoding Techniques Using
// Java**

// **Aim:** To implement different line encoding techniques using Java
// programming.

// ### **Theory**

// Line encoding is the process of converting digital data (binary 0s and 1s)
// into digital signals for transmission over a communication channel. It
// represents binary data using different voltage levels and signal transitions.

// Line encoding is an important part of data communication because it helps
// transmit digital information between sender and receiver. It also helps in
// synchronization, signal representation and reliable data transmission.

// **Different types of Line Encoding Techniques:**

// 1\. **Unipolar NRZ (Non-Return-to-Zero):** It uses only positive voltage and
// zero voltage. Binary 1 is represented by positive voltage, while binary 0 is
// represented by zero voltage.

// 2\. **Polar NRZ-L:** It uses two voltage levels, positive and negative. Each
// bit is represented by a fixed voltage level. In our program, 1 is represented
// by HIGH and 0 by LOW.

// 3\. **NRZ-I (Non-Return-to-Zero Inverted):** It represents data using signal
// transitions. Binary 1 causes a transition in the signal, while binary 0 does
// not cause any transition.

// 4\. **Bipolar AMI (Alternate Mark Inversion):** It uses three voltage levels:
// positive, negative and zero. Binary 0 is represented by zero voltage, while
// consecutive binary 1s are represented by alternating positive and negative
// voltages.

// 5\. **Manchester Encoding:** Each bit is divided into two equal halves, with
// a transition in the middle of every bit. The direction of the transition
// represents binary 0 or 1.

// 6\. **Differential Manchester Encoding:** Each bit contains a compulsory
// transition in the middle. An additional transition at the beginning
// represents the bit value. In our program, binary 0 has a beginning
// transition, while binary 1 has no beginning transition.

// ### **Advantages of Line Encoding**

// - Converts binary data into digital signals.
// - Helps maintain synchronization between sender and receiver.
// - Supports efficient transmission of digital information.
// - Different techniques provide different advantages in terms of bandwidth and
// signal reliability.
// - Some techniques help reduce synchronization and polarity-related problems.

// ### **Conclusion**

// Thus, we successfully implemented six different line encoding techniques
// using Java. The program accepts binary input from the user and generates
// corresponding signal representations using different encoding methods.