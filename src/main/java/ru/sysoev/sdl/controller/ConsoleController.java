package ru.sysoev.sdl.controller;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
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
    private final ConnectionManager connectionManager;

    public ConsoleController(PeerModel selfPeep, CommandProcessingService processingService,
                             Path storageDir, ConnectionManager connectionManager) {
        this.selfPeep = selfPeep;
        this.processingService = processingService;
        this.storageDir = storageDir;
        this.connectionManager = connectionManager;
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

            ConnectionContext context;
            if (command.getCommandType() == CommandType.HANDSHAKE) {
                context = handleHandshake(command);
            } else {
                context = resolveContext(command);
            }

            processingService.processCommand(command, context);
        } catch (
                Exception e) {
            log.error("Произошла ошибка {}", e.getMessage());
        }
    }


    private ConnectionContext handleHandshake(Command command) {
        String host = (String) command.getPayload().get("host");
        int port = Integer.parseInt((String) command.getPayload().get("port"));
        try {
            Socket socket = new Socket(host, port);

            ConnectionContext context = ConnectionContext.init(socket, selfPeep, storageDir, true);

            //создаем отдельный поток под приемку в обратную сторону
            Thread reader = new Thread(() -> {
                try {
                    processingService.processConnection(context);
                } catch (Exception e) {
                    log.error("Ошибка чтения из сокета", e);
                }
            }, "tcp-reader");
            reader.start();

            return context;
        } catch (Exception e) {
            log.warn("Не удалось подключиться к {}:{}", host, port, e);
            return null;
        }
    }

    private ConnectionContext resolveContext(Command command) {
        switch (command.getCommandType()) {
            case DISCOVERY, CONNECTIONS, RESET_CONNECTION -> {
                return null;
            }
        }
        // если есть активное — используем
        ConnectionContext active = connectionManager.getActive();
        if (active != null) {
            return active;
        }
        // если одно соединение — берём его
        if (connectionManager.size() == 1) {
            return connectionManager.getAll().iterator().next();
        }
        // если несколько — спросить пользователя
        if (connectionManager.size() > 1) {
            log.warn("Сначала выбери активное соеденение");
        }
        return null;
    }
}
