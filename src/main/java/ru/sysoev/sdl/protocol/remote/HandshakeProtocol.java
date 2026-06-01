package ru.sysoev.sdl.protocol.remote;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.model.PeerModel;
import ru.sysoev.sdl.protocol.Protocol;
import ru.sysoev.sdl.service.AckService;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Log4j2
public class HandshakeProtocol implements Protocol {

    private final AckService ackService;
    private final ConnectionManager connectionManager;

    public HandshakeProtocol(AckService ackService, ConnectionManager connectionManager) {
        this.ackService = ackService;
        this.connectionManager = connectionManager;
    }

    @Override
    public boolean supports(CommandType commandType) {
        return commandType == CommandType.HANDSHAKE;
    }

    @Override
    public void write(ConnectionContext context, Command command) {
        DataOutputStream out = context.getOut();
        PeerModel self = context.getSelf();

        UUID commandId = command.getCommandId();

        try {
            out.writeByte(command.getCommandType().ordinal());

            out.writeLong(commandId.getMostSignificantBits());
            out.writeLong(commandId.getLeastSignificantBits());

            //id ноды
            out.writeLong(self.getNodeId().getMostSignificantBits());
            out.writeLong(self.getNodeId().getLeastSignificantBits());

            //имя ноды
            byte[] name = self.getNodeName().getBytes(StandardCharsets.UTF_8);
            out.writeInt(name.length);
            out.write(name);

            //дополнительно отправляем реальный порт
            out.writeInt(self.getPort());
            log.debug("Отправка HANDSHAKE id={}", commandId);
            out.flush();

            if (context.isOutbound()) ackService.await(commandId);


        } catch (IOException e) {
            log.error("Ошибка отравки Handshake сообщения", e);
        }

    }

    @Override
    public void read(ConnectionContext context, Command command) {
        DataInputStream in = context.getIn();

        try {
            UUID commandId = command.getCommandId();

            //id ноды
            UUID nodeId = new UUID(in.readLong(), in.readLong());
            //имя ноды
            int nameLen = in.readInt();
            byte[] nameBytes = new byte[nameLen];
            in.readFully(nameBytes);
            String nodeName = new String(nameBytes, StandardCharsets.UTF_8);
            //дополнительно читаем реальный порт
            int port = in.readInt();
            context.setRemote(new PeerModel(nodeId, nodeName, port));

            log.info("Прием handshake от {} с id {}", nodeName, nodeId);

            ackService.sendAck(context, commandId);

            if (!context.isOutbound()) write(context, command);

            connectionManager.add(context);
        } catch (IOException e) {
            log.error("Ошибка чтения HANDSHAKE", e);
            throw new RuntimeException(e);
        }

    }
}
