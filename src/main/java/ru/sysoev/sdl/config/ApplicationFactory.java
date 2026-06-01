package ru.sysoev.sdl.config;

import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.controller.ConsoleController;
import ru.sysoev.sdl.controller.DiscoveryController;
import ru.sysoev.sdl.controller.TcpController;
import ru.sysoev.sdl.dispatcher.ProtocolDispatcherFactory;
import ru.sysoev.sdl.dispatcher.impl.ProtocolDispatcher;
import ru.sysoev.sdl.model.PeerModel;
import ru.sysoev.sdl.service.AckService;
import ru.sysoev.sdl.service.CommandProcessingService;

import java.nio.file.Path;

import static ru.sysoev.sdl.utils.NodeUtils.resolveNodeName;

public class ApplicationFactory {

    public static ApplicationContext create(int port, Path storageDir) {

        PeerModel self = new PeerModel(resolveNodeName(), port);

        // ack
        AckService ackService = new AckService();
        //connection
        ConnectionManager connectionManager = new ConnectionManager();
        // handlers
        ProtocolDispatcher dispatcher = ProtocolDispatcherFactory.create(ackService, connectionManager);

        CommandProcessingService service = new CommandProcessingService(dispatcher, ackService);

        TcpController tcp = new TcpController(port, self, service, storageDir);
        ConsoleController console = new ConsoleController(self, service, storageDir, connectionManager);
        DiscoveryController discovery = new DiscoveryController(self);

        return new ApplicationContext(tcp, console, discovery);
    }
}