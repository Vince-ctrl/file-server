import java.io.*;
import java.net.*;

public class FileServer {
    public static void main(String[] args) {
        try (BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.print("Enter port to listen on: ");
            int port = Integer.parseInt(console.readLine());

            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server listening on port " + port);

            File folder = new File("received_files");
            if (!folder.exists()) folder.mkdir();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Connection accepted from " + clientSocket.getInetAddress());

                DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
                String fileName = dis.readUTF();
                long fileSize = dis.readLong();

                File outFile = new File(folder, fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    byte[] buffer = new byte[4096];
                    long remaining = fileSize;
                    while (remaining > 0) {
                        int read = dis.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (read == -1) break;
                        fos.write(buffer, 0, read);
                        remaining -= read;
                    }
                }

                System.out.println("File received: " + fileName);
                dis.close();
                clientSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}