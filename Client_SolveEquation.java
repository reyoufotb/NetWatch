import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client_SolveEquation {

    public static void main(String[] args) throws IOException {

        // Step 1: Define Server connection details (IP Address and Port)
        String serverAddress = "10.100.32.177"; 
        int port = 9000;

        // Step 2: Establish a TCP connection with the server
        Socket socket = new Socket(serverAddress, port);

        // Step 3: Initialize Input/Output streams for data exchange
        DataInputStream in_fromServer = new DataInputStream(socket.getInputStream());
        DataOutputStream out_toServer = new DataOutputStream(socket.getOutputStream());

        // Scanner for reading user input from the console
        Scanner sc = new Scanner(System.in);

        // Read and display the initial welcome message from the server
        System.out.print("Server says: " + in_fromServer.readUTF());

        // Step 4: Persistent loop to allow multiple requests in one session
        while (true) {
            System.out.println("\nPlease Choose Option:");
            System.out.println("1. Enter new equation");
            System.out.println("2. Quit");
            System.out.print("Choose an option: ");
            String choice = sc.next();

            if (choice.equals("2")) {
                // Terminate the connection if the user chooses to quit
                System.out.println("Closing connection...");
                break; 
            } 
            else if (choice.equals("1")) {
                
                // Step 5: Start measuring RTT (Round Trip Time)
                long startTime = System.nanoTime(); 
                
                // Collect P1 from user, send to server, and wait for acknowledgment
                int p1 = readCoefficient_Result(sc, "P1");
                out_toServer.writeInt(p1); 
                System.out.print("Server says: " + in_fromServer.readUTF()); 

                // Collect P2 from user, send to server, and wait for acknowledgment
                int p2 = readCoefficient_Result(sc, "P2");
                out_toServer.writeInt(p2);
                System.out.print("Server says: " + in_fromServer.readUTF()); 

                // Collect P3 from user, send to server, and wait for acknowledgment
                int p3 = readCoefficient_Result(sc, "P3");
                out_toServer.writeInt(p3);
                System.out.print("Server says: " + in_fromServer.readUTF()); 

                // Collect the Result value and send it to the server
                int result = readCoefficient_Result(sc, "Result");
                out_toServer.writeInt(result);
                out_toServer.flush(); // Ensure all data is sent through the stream

                // Step 6: Receive the solution from the server and stop timing
                String response = in_fromServer.readUTF(); 
                long endTime = System.nanoTime();   

                // Calculate RTT in milliseconds
                long RTT = (endTime - startTime) / 1_000_000; 

                // Step 7: Display the formatted equation, server response, and RTT
                String equation = p1 + " " + p2 + " " + p3 + " " + result;
                System.out.println("\nEquation: " + formatEquation(equation));
                System.out.println("Response: " + response);
                System.out.println("RTT: " + RTT + " ms");
                
                // Read the "Ready for next round" message from the server
                System.out.print("\nServer says: " + in_fromServer.readUTF());
            } 
            else {
                System.out.println("Invalid choice. Please try again.");
            }

        } 

        // Step 8: Close the socket and scanner to release resources
        socket.close();
        sc.close();

    } 

    /**
     * Helper method to ensure the user inputs a valid integer
     */
    private static int readCoefficient_Result(Scanner sc, String name) {
        while (true) {
            String input = sc.next();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Error: " + name + " must be an integer. Try again: ");
            }
        } 
    } 

    /**
     * Helper method to format the equation string for better readability
     */
    private static String formatEquation(String equation) {
        String[] parts = equation.split(" ");
        if (parts.length == 4) {
            return parts[0] + "x + " + parts[1] + "y + " + parts[2] + "z = " + parts[3];
        }
        return equation;
    }

}