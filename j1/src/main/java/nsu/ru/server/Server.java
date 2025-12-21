package nsu.ru.server;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.*;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static final int KEY_SIZE = 8192;
    private static final long CERT_VALIDITY_MS = 365L * 24 * 60 * 60 * 1000; // 1 year

    private final int port;
    private final int generatorThreads;
    private final PrivateKey caPrivateKey;
    private final X500Name issuerName;

    private final Map<String, byte[]> keyCache = new ConcurrentHashMap<>();
    private final Map<String, List<ClientSession>> pendingRequests = new ConcurrentHashMap<>();
    private final ExecutorService generatorExecutor;
    private final BlockingQueue<ClientSession> sendQueue = new LinkedBlockingQueue<>();

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    public Server(int port, int generatorThreads, PrivateKey caPrivateKey, String issuerName) {
        this.port = port;
        this.generatorThreads = generatorThreads;
        this.caPrivateKey = caPrivateKey;
        this.issuerName = new X500Name(issuerName);
        this.generatorExecutor = Executors.newFixedThreadPool(generatorThreads);
    }

    public void start() throws IOException {
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.configureBlocking(false);

        Selector selector = Selector.open();
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("Server started on port " + port);

        // Start sender thread
        Thread senderThread = new Thread(this::senderWorker);
        senderThread.setDaemon(true);
        senderThread.start();

        while (true) {
            selector.select();
            Iterator<SelectionKey> keys = selector.selectedKeys().iterator();

            while (keys.hasNext()) {
                SelectionKey key = keys.next();
                keys.remove();

                if (key.isAcceptable()) {
                    acceptClient(serverChannel, selector);
                } else if (key.isReadable()) {
                    readClientData(key);
                }
            }
        }
    }

    private void acceptClient(ServerSocketChannel serverChannel, Selector selector) throws IOException {
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ, new ClientSession(clientChannel));
        System.out.println("Client connected: " + clientChannel.getRemoteAddress());
    }

    private void readClientData(SelectionKey key) throws IOException {
        ClientSession session = (ClientSession) key.attachment();
        SocketChannel channel = session.channel;

        try {
            ByteBuffer buffer = session.readBuffer;
            int bytesRead = channel.read(buffer);

            if (bytesRead == -1) {
                closeClient(channel, key);
                return;
            }

            // Check if we have received complete name (null-terminated)
            buffer.flip();
            while (buffer.hasRemaining()) {
                byte b = buffer.get();
                if (b == 0) { // null terminator found
                    buffer.flip();
                    byte[] nameBytes = new byte[buffer.remaining() - 1];
                    buffer.get(nameBytes);
                    buffer.get(); // consume null terminator

                    String name = new String(nameBytes, "ASCII");
                    handleClientRequest(name, session);

                    buffer.compact();
                    break;
                }
            }
            buffer.flip();

        } catch (IOException e) {
            closeClient(channel, key);
        }
    }

    private void handleClientRequest(String name, ClientSession session) {
        // Check cache first
        byte[] cachedData = keyCache.get(name);
        if (cachedData != null) {
            session.responseData = ByteBuffer.wrap(cachedData);
            sendQueue.offer(session);
            return;
        }

        // Check if generation is already in progress
        synchronized (pendingRequests) {
            if (pendingRequests.containsKey(name)) {
                pendingRequests.get(name).add(session);
                return;
            }

            // Start new generation
            List<ClientSession> waitingClients = new ArrayList<>();
            waitingClients.add(session);
            pendingRequests.put(name, waitingClients);

            generatorExecutor.submit(() -> generateKeysForName(name));
        }
    }

    private void generateKeysForName(String name) {
        try {
            System.out.println("Generating keys for: " + name);

            // Generate key pair
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA", "BC");
            keyGen.initialize(KEY_SIZE);
            KeyPair keyPair = keyGen.generateKeyPair();

            // Create certificate
            X509Certificate certificate = createCertificate(name, keyPair);

            // Convert to PEM format
            String privateKeyPem = convertToPem(keyPair.getPrivate());
            String certificatePem = convertToPem(certificate);

            // Combine into single response
            String response = privateKeyPem + certificatePem;
            byte[] responseData = response.getBytes("UTF-8");

            // Cache the result
            keyCache.put(name, responseData);

            // Notify all waiting clients
            synchronized (pendingRequests) {
                List<ClientSession> waitingClients = pendingRequests.remove(name);
                if (waitingClients != null) {
                    for (ClientSession session : waitingClients) {
                        session.responseData = ByteBuffer.wrap(responseData);
                        sendQueue.offer(session);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Remove from pending on error
            synchronized (pendingRequests) {
                pendingRequests.remove(name);
            }
        }
    }

    private X509Certificate createCertificate(String name, KeyPair keyPair) throws Exception {
        X500Name subjectName = new X500Name("CN=" + name);
        BigInteger serial = new BigInteger(64, new SecureRandom());
        Date notBefore = new Date();
        Date notAfter = new Date(notBefore.getTime() + CERT_VALIDITY_MS);

        X509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
                issuerName, serial, notBefore, notAfter, subjectName, keyPair.getPublic());

        return new JcaX509CertificateConverter()
                .setProvider("BC")
                .getCertificate(certBuilder.build(new JcaContentSignerBuilder("SHA256WithRSA").build(caPrivateKey)));
    }

    private String convertToPem(Object obj) throws IOException {
        StringWriter writer = new StringWriter();
        try (JcaPEMWriter pemWriter = new JcaPEMWriter(writer)) {
            pemWriter.writeObject(obj);
        }
        return writer.toString();
    }

    private void senderWorker() {
        while (true) {
            try {
                ClientSession session = sendQueue.take();
                sendResponse(session);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void sendResponse(ClientSession session) {
        try {
            SocketChannel channel = session.channel;
            ByteBuffer data = session.responseData;

            while (data.hasRemaining()) {
                channel.write(data);
            }

            channel.close();
            System.out.println("Response sent to client: " + channel.getRemoteAddress());

        } catch (IOException e) {
            System.err.println("Error sending response: " + e.getMessage());
        }
    }

    private void closeClient(SocketChannel channel, SelectionKey key) {
        try {
            key.cancel();
            channel.close();
            System.out.println("Client disconnected: " + channel.getRemoteAddress());
        } catch (IOException e) {
            // Ignore
        }
    }

    private static class ClientSession {
        final SocketChannel channel;
        final ByteBuffer readBuffer = ByteBuffer.allocate(1024);
        ByteBuffer responseData;

        ClientSession(SocketChannel channel) {
            this.channel = channel;
        }
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java KeyServer <port> <generator_threads> <ca_key_file> <issuer_name>");
            return;
        }
        try {
            int port = Integer.parseInt(args[0]);
            int generatorThreads = Integer.parseInt(args[1]);
            String caKeyFile = "ca.key";
            String issuerName = "CN=TP";

            // Load CA private key (simplified - in real implementation use proper key loading)
            PrivateKey caPrivateKey = loadPrivateKey(caKeyFile);

            Server server = new Server(port, generatorThreads, caPrivateKey, issuerName);
            server.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static PrivateKey loadPrivateKey(String filename) throws Exception {
        // Simplified implementation - in real scenario use proper PEM/DER key loading
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA", "BC");
        keyGen.initialize(2048);
        return keyGen.generateKeyPair().getPrivate();
    }
}
