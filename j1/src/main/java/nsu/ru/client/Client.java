package nsu.ru.client;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.concurrent.TimeUnit;

public class Client {
    private final String name;
    private final String host;
    private final int port;
    private final int delaySeconds;
    private final boolean exitBeforeReading;

    public Client(String name, String host, int port, int delaySeconds, boolean exitBeforeReading) {
        this.name = name;
        this.host = host;
        this.port = port;
        this.delaySeconds = delaySeconds;
        this.exitBeforeReading = exitBeforeReading;
    }

    public void run() {
        try {
            SocketChannel channel = SocketChannel.open();
            channel.connect(new InetSocketAddress(host, port));

            // Send name with null terminator
            byte[] nameBytes = (name + "\0").getBytes("ASCII");
            channel.write(ByteBuffer.wrap(nameBytes));

            System.out.println("Request sent for name: " + name);

            if (exitBeforeReading) {
                System.out.println("Exiting without reading response (simulated crash)");
                channel.close();
                return;
            }

            if (delaySeconds > 0) {
                System.out.println("Waiting " + delaySeconds + " seconds before reading response...");
                TimeUnit.SECONDS.sleep(delaySeconds);
            }

            // Read response
            ByteBuffer buffer = ByteBuffer.allocate(32768); // Large enough for keys
            StringBuilder response = new StringBuilder();

            while (channel.read(buffer) > 0) {
                buffer.flip();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);
                response.append(new String(data, "UTF-8"));
                buffer.clear();
            }

            channel.close();

            // Parse and save keys
            String responseStr = response.toString();
            int separator = responseStr.indexOf("-----BEGIN CERTIFICATE-----");

            if (separator == -1) {
                System.err.println("Invalid response format");
                return;
            }

            String privateKey = responseStr.substring(0, separator);
            String certificate = responseStr.substring(separator);

            saveToFile(name + ".key", privateKey);
            saveToFile(name + ".crt", certificate);

            System.out.println("Keys saved to " + name + ".key and " + name + ".crt");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveToFile(String filename, String content) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
        }
    }

    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java Client <name> <host> <port> [delay_seconds] [--exit]");
            return;
        }

        String name = args[0];
        String host = args[1];
        int port = Integer.parseInt(args[2]);
        int delaySeconds = 0;
        boolean exitBeforeReading = false;

        for (int i = 3; i < args.length; i++) {
            if ("--exit".equals(args[i])) {
                exitBeforeReading = true;
            } else {
                delaySeconds = Integer.parseInt(args[i]);
            }
        }

        Client client = new Client(name, host, port, delaySeconds, exitBeforeReading);
        client.run();
    }
}