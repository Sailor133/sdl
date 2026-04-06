package ru.sysoev.sdl.controller;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.ConnectionContext;
import ru.sysoev.sdl.model.PeerModel;
import ru.sysoev.sdl.service.CommandProcessingService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Log4j2
public class TcpController {

    private final int port;
    private final PeerModel self;
    private final CommandProcessingService processingService;
    private final Path storageDir;

    private final ExecutorService pool = Executors.newCachedThreadPool();

    public TcpController(int port, PeerModel self, CommandProcessingService processingService, Path storageDir) {
        this.port = port;
        this.self = self;
        this.processingService = processingService;
        this.storageDir = storageDir;
    }

    public void start() {
        new Thread(this::listen, "tcp-listener").start();
    }

    private void listen() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.info("TCP слушает события на порту {}", port);
            while (true) {
                Socket socket = serverSocket.accept();
                log.info("Принято входящее соединение от {}", socket.getRemoteSocketAddress());
                pool.submit(() -> handleConnection(socket));
            }
        } catch (IOException e) {
            log.error("TCP server stopped", e);
        }
    }

    private void handleConnection(Socket socket) {
        try (socket) {
            log.info("Начало обработки соединения {}", socket.getRemoteSocketAddress());
            ConnectionContext context = ConnectionContext.init(socket, self, storageDir, false);
            processingService.processConnection(context);
        } catch (Exception e) {
            log.error("Connection error", e);
        }
    }
}