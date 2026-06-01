package ru.sysoev.sdl.protocol.remote;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.protocol.Protocol;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Log4j2
public class DiscoveryProtocol implements Protocol {

    private final static int BUFFER_SIZE = 4096;
    private static final int PORT = 9999;
    private static final int TIMEOUT_MS = 3000;
    private static final String BROADCAST_HOST = "255.255.255.255";

    @Override
    public boolean supports(CommandType commandType) {
        return commandType == CommandType.DISCOVERY;
    }

    @Override
    public void write(ConnectionContext context, Command command) {
        log.info("Запуск discovery");

        List<String> responses = new ArrayList<>();

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);

            byte[] sendData = command.getCommandType().name().getBytes(StandardCharsets.UTF_8);

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    InetAddress.getByName(BROADCAST_HOST),
                    PORT
            );

            socket.send(sendPacket);

            socket.setSoTimeout(TIMEOUT_MS);

            long start = System.currentTimeMillis();

            while (System.currentTimeMillis() - start < TIMEOUT_MS) {
                try {
                    byte[] buf = new byte[BUFFER_SIZE];
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);

                    socket.receive(packet);

                    String response = new String(
                            packet.getData(),
                            0,
                            packet.getLength(),
                            StandardCharsets.UTF_8
                    );

                    String sender = packet.getAddress().getHostAddress();

                    responses.add(sender + " -> " + response);

                } catch (SocketTimeoutException e) {
                    break;
                }
            }

        } catch (Exception e) {
            log.error("Ошибка discovery", e);
            return;
        }

        if (responses.isEmpty()) {
            log.info("Устройства не найдены");
            return;
        }

        log.info("Найдено устройств: {}", responses.size());
        int i = 1;
        for (String r : responses) {
            log.info("[{}] {}", i++, r);
        }
    }

    @Override
    public void read(ConnectionContext context, Command command) {

    }
}
