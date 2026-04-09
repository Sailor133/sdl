package ru.sysoev.sdl.controller;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.model.PeerModel;
import tools.jackson.databind.ObjectMapper;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static ru.sysoev.sdl.utils.NodeUtils.resolveNodeHost;

@Log4j2
public class DiscoveryController {

    private static final int PORT = 9999;
    private final static int BUFFER_SIZE = 4096;

    private final PeerModel self;

    public DiscoveryController(PeerModel self) {
        this.self = self;
    }

    public void start() {
        new Thread(this::listen, "udp-discovery-listener").start();
    }

    private void listen() {
        try (DatagramSocket socket = new DatagramSocket(PORT, InetAddress.getByName("0.0.0.0"))) {
            socket.setBroadcast(true);

            log.info("UDP discovery listener запущен на порту {}", PORT);

            byte[] buffer = new byte[BUFFER_SIZE];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                if (!CommandType.DISCOVERY.name().equals(message)) {
                    continue;
                }

                log.debug("Получен DISCOVER от {}", packet.getAddress());

                String response = buildResponse();

                byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

                DatagramPacket responsePacket = new DatagramPacket(
                        responseBytes,
                        responseBytes.length,
                        packet.getAddress(),
                        packet.getPort()
                );

                socket.send(responsePacket);
            }

        } catch (Exception e) {
            log.error("Ошибка UDP listener", e);
        }
    }

    private String buildResponse() throws UnknownHostException {
        ObjectMapper mapper = new ObjectMapper();

        Map<String, Object> payload = new HashMap<>();
        payload.put("name", self.getNodeName());
        payload.put("id", self.getNodeId());
        payload.put("host",  resolveNodeHost());
        payload.put("port", self.getPort());

        return mapper.writeValueAsString(payload);
    }
}
