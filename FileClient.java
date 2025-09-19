import java.io.*;
import java.net.*;

public class FileClient {
    public static void main(String[] args) {
        try (BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.print("Enter server IP: ");
            String serverIP = console.readLine();

            System.out.print("Enter server port: ");
            int port = Integer.parseInt(console.readLine());

            System.out.print("Enter path to file: ");
            String filePath = console.readLine();

            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("File not found.");
                return;
            }

            Socket socket = new Socket(serverIP, port);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, read);
                }
            }

            System.out.println("File sent: " + file.getName());
            dos.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}