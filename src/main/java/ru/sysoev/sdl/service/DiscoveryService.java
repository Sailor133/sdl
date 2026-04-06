//package ru.sysoev.sdl.service;
//
//import lombok.extern.log4j.Log4j2;
//import ru.sysoev.sdl.model.DiscoveryMessage;
//import ru.sysoev.sdl.protocol.DiscoveryProtocol;
//
//import java.net.DatagramPacket;
//import java.net.DatagramSocket;
//import java.net.InetAddress;
//import java.util.Map;
//import java.util.Optional;
//import java.util.UUID;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Log4j2
//public class DiscoveryService {
//
//    private static final String BROADCAST_IP = "255.255.255.255";
//
//    private static final int DISCOVERY_PORT = 9999;
//    private static final int INTERVAL_MS = 2000;
//    private static final int BUFFER_SIZE = 2048;
//    private static final long PEER_TTL_MS = 7000;
//
//    private final UUID selfId;
//    private final String nodeName;
//    private final int tcpPort;
//
//    private final Map<UUID, DiscoveryMessage> peers = new ConcurrentHashMap<>();
//
//    public DiscoveryService(UUID nodeId, String nodeName, int tcpPort) {
//        this.selfId = nodeId;
//        this.nodeName = nodeName;
//        this.tcpPort = tcpPort;
//    }
//
//    public void start() {
//        new Thread(this::broadcastLoop, "discovery-broadcast").start();
//        new Thread(this::listenLoop, "discovery-listen").start();
//        new Thread(this::cleanupLoop, "discovery-cleanup").start();
//    }
//
//    private void broadcastLoop() {
//        try (DatagramSocket socket = new DatagramSocket()) {
//            socket.setBroadcast(true);
//            log.info("Broadcast loop started on {}", socket.getLocalSocketAddress());
//            while (true) {
//                byte[] data = DiscoveryProtocol.encode(selfId, nodeName, tcpPort);
//                DatagramPacket packet = new DatagramPacket(
//                        data,
//                        data.length,
//                        InetAddress.getByName(BROADCAST_IP),
//                        DISCOVERY_PORT
//                );
//                socket.send(packet);
//                log.debug("Send discovery packet from {}:{}", BROADCAST_IP, DISCOVERY_PORT);
//                Thread.sleep(INTERVAL_MS);
//            }
//        } catch (Exception e) {
//            log.warn("Discovery broadcast stopped: {}", e.getMessage());
//        }
//    }
//
//    private void listenLoop() {
//        try (DatagramSocket socket = new DatagramSocket(DISCOVERY_PORT)) {
//            log.info("Listen loop started on {}", socket.getLocalSocketAddress());
//
//            byte[] buf = new byte[BUFFER_SIZE];
//
//            while (true) {
//                DatagramPacket packet = new DatagramPacket(buf, buf.length);
//                socket.receive(packet);
//
//                Optional<DiscoveryMessage> optionalDiscoveryMessage = DiscoveryProtocol.tryDecode(packet);
//                if (optionalDiscoveryMessage.isEmpty()) {
//                    continue;
//                }
//                DiscoveryMessage message = optionalDiscoveryMessage.get();
//
//                log.debug("Get message from {}:{}", packet.getAddress().getHostName(), packet.getPort());
//                log.debug("Message: {}", message.toString());
//
//                if (message.getNodeId().equals(selfId)) {
//                    continue;
//                }
//
//                peers.compute(message.getNodeId(), (id, existing) -> {
//                    if (existing == null) {
//                        log.info("Discovered peer {} @ {}:{}",
//                                message.getNodeName(),
//                                message.getAddress().getHostAddress(),
//                                message.getTcpPort());
//                        return message;
//                    }
//                    existing.updateLastSeen();
//                    return existing;
//                });
//            }
//        } catch (Exception e) {
//            log.warn("Discovery listener stopped: {}", e.getMessage());
//        }
//    }
//
//    private void cleanupLoop() {
//        while (true) {
//            long now = System.currentTimeMillis();
//            peers.values().removeIf(p -> now - p.getLastSeen() > PEER_TTL_MS);
//            try {
//                Thread.sleep(2000);
//            } catch (InterruptedException ignored) {
//            }
//        }
//    }
//
//    public Map<UUID, DiscoveryMessage> getPeers() {
//        return peers;
//    }
//}
