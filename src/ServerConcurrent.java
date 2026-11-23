import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.lang.Thread;

public class ServerConcurrent {
    public static void main(String[] args) throws InterruptedException, IOException {
        Scanner in = new Scanner(System.in);
        // 1. Create a socket and bind to a port number
        // String ipAddress = "192.168.1.46";
        System.out.println("Please Enter Port: ");
        int port = in.nextInt();
        ServerSocket serverSocket = new ServerSocket(port, 25);
        while(true) {

            // 2. Listen for a connection
            Socket socket = serverSocket.accept();
            // lambda expression begin
            Thread thread = new Thread( () -> {
                // 3. Read the request
                InputStream input = null;
                try {
                    input = socket.getInputStream();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(input));
                String request = null;
                try {
                    request = reader.readLine();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                // 4. perform system command
                ClientCommand command = new ClientCommand(Integer.parseInt(request));  //convert String req to number
                ProcessBuilder process;
                switch(Integer.parseInt(request)) {
                    case 1:
                        process = command.dateTime();
                        break;
                    case 2:
                        process = command.upTime();
                        break;
                    case 3:
                        process = command.memUse();
                        break;
                    case 4:
                        process = command.netStat();
                        break;
                    case 5:
                        process = command.currentUsers();
                        break;
                    case 6:
                        process = command.runningProcesses();
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid Command");
                } // end Switch statement
                Process runningProcess = null;
                try {
                    runningProcess = process.start();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                String response;
                BufferedReader responseReader = new BufferedReader(
                        new InputStreamReader(runningProcess.getInputStream())
                );
                OutputStream output = null;
                try {
                    output = socket.getOutputStream();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                PrintWriter writer = new PrintWriter(output, true);
                while (true){
                    try {
                        if (!((response = responseReader.readLine()) != null)) break;
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    writer.println(response);
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }); // lambda expression ends
            thread.start();

        } // end while loop
    } // end main method
} // end Server class
