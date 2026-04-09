package ru.sysoev.sdl.utils;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.model.ConnectionContext;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Log4j2
public class CommandCodec {

    private static final String HANDSHAKE_PATTERN = "handshake <host> <port>";
    private static final String SEND_PATTERN = "send <path>";

    public static Command parseFromTcp(ConnectionContext context) throws IOException {

        DataInputStream in = context.getIn();
        byte typeByte = in.readByte();
        CommandType type = CommandType.values()[typeByte];

        UUID commandId = new UUID(in.readLong(), in.readLong());

        return new Command(type, commandId);
    }

    public static Command parseFromConsole(String input) {

        String[] parts = input.split(" ");
        String command = parts[0];

        return switch (command.toLowerCase()) {
            case "send" ->{
                try {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("path", parts[1]);
                    yield new Command(CommandType.SEND_FILE, UUID.randomUUID(), payload);
                }
                catch (Exception e) {
                    log.warn("Пиши команду в формате: {}", SEND_PATTERN);
                    yield null;
                }
            }
            case "handshake" -> {
                try {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("host", parts[1]);
                    payload.put("port", parts[2]);
                    yield new Command(CommandType.HANDSHAKE, UUID.randomUUID(), payload);
                } catch (Exception ex) {
                    log.warn("Пиши команду в формате: {}", HANDSHAKE_PATTERN);
                    yield null;
                }
            }
            case "discovery" -> new Command(CommandType.DISCOVERY, UUID.randomUUID());
            case "help" ->{
                log.info(HANDSHAKE_PATTERN);
                log.info(SEND_PATTERN);
                log.info("discovery");
                yield null;
            }
            default -> {
                log.warn("Неизвестная комманда: {}", command);
                log.info("Чтобы получить инструкцию, отправьте команду help");
                yield null;
            }
        };
    }
}

