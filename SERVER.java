
import java.io.*;
import java.net.*;

public class SERVER {
    public static void main(String[] args) {
        // Step 1: Define the server port number
        int ServerPort = 9000;

        // Step 2: Create a ServerSocket to listen for incoming TCP connections
        try (ServerSocket serverSocket = new ServerSocket(ServerPort)) {

            System.out.println("Server is running on port " + ServerPort);

            // Step 3: Infinite loop to keep the server running and accepting multiple clients
            while (true) {
                // Wait for a client to connect (Handshake)
                Socket ClientSocket = serverSocket.accept();
                System.out.println("Client is connected");

                // Step 4: For each client, start a new Thread to handle requests independently (Multi-threading)
                new RequestProcessor(ClientSocket).start();
            }

        } catch (IOException e) {
            // Handle server-side exceptions like port conflicts
            e.printStackTrace();
        }
    }
}

/**
 * Thread class to handle individual client communication
 */
class RequestProcessor extends Thread {
    private Socket connection;

    public RequestProcessor(Socket socket) {
        this.connection = socket;
    }

    @Override
    public void run() {
        // Step 5: Establish input and output data streams for communication
        try (
            DataInputStream input = new DataInputStream(connection.getInputStream());
            DataOutputStream output = new DataOutputStream(connection.getOutputStream())
        ) {

            // Send initial welcome message
            output.writeUTF("Welcome! Put P1: ");
            output.flush();

            // Step 6: Loop to maintain a persistent connection for multiple equation requests
            while (true) {
                try {
                    // Read parameters (P1, P2, P3, Result) sent by the client
                    int p1 = input.readInt();

                    output.writeUTF("Put P2: ");
                    output.flush();
                    int p2 = input.readInt();

                    output.writeUTF("Put P3: ");
                    output.flush();
                    int p3 = input.readInt();

                    output.writeUTF("Put the result: ");
                    output.flush();
                    int result = input.readInt();

                    // Step 7: Process the equation and find the solution
                    String resultForVar = solveEqution(p1, p2, p3, result);

                    // Step 8: Send the result back to the client
                    output.writeUTF(resultForVar);
                    output.flush();

                    // Notify the client that it's ready for the next round
                    output.writeUTF("Send another equation or choose Quit.");
                    output.flush();

                } catch (EOFException e) {
                    // Break the loop if the client closes the connection (End Of File)
                    break;
                }
            }

        } catch (IOException e) {
            // Log when a client disconnects unexpectedly or closes the session
            System.out.println("Client disconnected.");
        } finally {
            // Ensure the socket is closed to release system resources
            try {
                if (connection != null) connection.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Solve the equation (P1*x + P2*y + P3*z = Result) using Brute-Force
     */
    private String solveEqution(int p1, int p2, int p3, int result) {
        for (int x = 0; x <= 100; x++) {
            for (int y = 0; y <= 100; y++) {
                for (int z = 0; z <= 100; z++) {
                    // Check if the current combination of (x,y,z) satisfies the equation
                    if ((p1 * x) + (p2 * y) + (p3 * z) == result) {
                        return "Result (x, y, z): (" + x + ", " + y + ", " + z + ")";
                    }
                }
            }
        }
        return "No Answer"; // Return this if no combination was found in range [0-100]
    }
}