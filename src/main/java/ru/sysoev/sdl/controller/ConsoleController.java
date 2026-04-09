package ru.sysoev.sdl.controller;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.model.ConnectionContext;
import ru.sysoev.sdl.model.PeerModel;
import ru.sysoev.sdl.service.CommandProcessingService;
import ru.sysoev.sdl.utils.CommandCodec;

import java.net.Socket;
import java.nio.file.Path;
import java.util.Scanner;

@Log4j2
public class ConsoleController {

    private final PeerModel selfPeep;
    private final CommandProcessingService processingService;
    private final Path storageDir;

    private volatile ConnectionContext currentContext;

    public ConsoleController(PeerModel selfPeep, CommandProcessingService processingService, Path storageDir) {
        this.selfPeep = selfPeep;
        this.processingService = processingService;
        this.storageDir = storageDir;
    }

    public void start() {
        new Thread(this::listen, "console-listener").start();
    }

    private void listen() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            String inputLine = scanner.nextLine();
            if (inputLine.isBlank()) continue;
            dispatchCommand(inputLine);
        }
    }

    private void dispatchCommand(String inputLine) {
        try {
            Command command = CommandCodec.parseFromConsole(inputLine);

            if (command == null) {
                return;
            }
            if (currentContext == null
                    && command.getCommandType() != CommandType.HANDSHAKE
                    && command.getCommandType() != CommandType.DISCOVERY) {
                log.warn("Нет соединения. Сначала handshake.");
                return;
            }
            if (currentContext == null && command.getCommandType() == CommandType.HANDSHAKE) {
                handleHandshake(command);
                return;
            }
            if (command.getCommandType() == CommandType.HANDSHAKE && currentContext != null) {
                log.warn("Соединение уже установлено");
                return;
            }

            processingService.processCommand(command, currentContext);
        } catch (
                Exception e) {
            log.error("Произошла ошибка {}", e.getMessage());
        }
    }


    private void handleHandshake(Command command) {
        String host = (String) command.getPayload().get("host");
        int port = Integer.parseInt((String) command.getPayload().get("port"));
        try {
            Socket socket = new Socket(host, port);
            currentContext = ConnectionContext.init(socket, selfPeep, storageDir, true);

            Thread reader = new Thread(() -> {
                try {
                    processingService.processConnection(currentContext);
                } catch (Exception e) {
                    log.error("Ошибка чтения из сокета", e);
                }
            }, "tcp-reader");
            reader.start();

            log.info("Произошло соединение с узлом {}:{}", host, port);
        } catch (Exception e) {
            log.warn("Не удалось подключиться к {}:{}", host, port);
        }
    }
}
