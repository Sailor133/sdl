//package ru.sysoev.sdl.protocol;
//
//import lombok.extern.log4j.Log4j2;
//import ru.sysoev.sdl.model.DiscoveryMessage;
//import ru.sysoev.sdl.model.CommandType;
//
//import java.io.*;
//import java.net.DatagramPacket;
//import java.nio.charset.StandardCharsets;
//import java.util.Optional;
//import java.util.UUID;
//
//@Log4j2
//public class DiscoveryProtocol {
//    private static final int DISCOVERY_VERSION = 1;
//
//
//    public static byte[] encode(UUID nodeId, String nodeName, int tcpPort) throws IOException {
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
//
//        dataOutputStream.writeByte(CommandType.DISCOVERY);
//        //todo оставлено место под моневр версионирования
//        dataOutputStream.writeInt(DISCOVERY_VERSION); // protocol version
//
//        dataOutputStream.writeLong(nodeId.getMostSignificantBits());
//        dataOutputStream.writeLong(nodeId.getLeastSignificantBits());
//
//        dataOutputStream.writeInt(tcpPort);
//
//        byte[] name = nodeName.getBytes(StandardCharsets.UTF_8);
//        dataOutputStream.writeInt(name.length);
//        dataOutputStream.write(name);
//
//        dataOutputStream.flush();
//        return byteArrayOutputStream.toByteArray();
//    }
//
//    public static Optional<DiscoveryMessage> tryDecode(DatagramPacket packet) throws IOException {
//        DataInputStream dataInputStream = new DataInputStream(
//                new ByteArrayInputStream(packet.getData(), 0, packet.getLength())
//        );
//
//        byte type = dataInputStream.readByte();
//        if (type != CommandType.DISCOVERY) {
//            return Optional.empty();
//        }
//
//        //todo оставлено место под моневр версионирования
//        // можно селать роутер, который обрабатывет сообщение
//        int version = dataInputStream.readInt();;
//        if (version != 1) {
//            return Optional.empty();
//        }
//
//        UUID nodeId = new UUID(dataInputStream.readLong(), dataInputStream.readLong());
//        int tcpPort = dataInputStream.readInt();
//
//        int len = dataInputStream.readInt();
//
//        if (len <= 0) {
//            log.warn("len of node name was empty");
//            //return Optional.empty();
//        }
//
//        byte[] name = new byte[len];
//        dataInputStream.readFully(name);
//
//        return Optional.of(new DiscoveryMessage(
//                nodeId,
//                new String(name, StandardCharsets.UTF_8),
//                tcpPort,
//                packet.getAddress()));
//    }
//}
