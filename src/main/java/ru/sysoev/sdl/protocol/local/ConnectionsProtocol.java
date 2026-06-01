package ru.sysoev.sdl.protocol.local;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.protocol.Protocol;

@Log4j2
public class ConnectionsProtocol implements Protocol {

    private final ConnectionManager connectionManager;

    public ConnectionsProtocol(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public boolean supports(CommandType commandType) {
        return commandType == CommandType.CONNECTIONS;
    }

    @Override
    public void write(ConnectionContext context, Command command) {
        ConnectionContext activeContext = connectionManager.getActive();
        if (activeContext != null) {
            log.info("Активное соеденение: {}:{}",
                    activeContext.getRemote().getNodeName(),
                    activeContext.getRemote().getPort());
        }

        log.info("Созданные подключения:");

        int i = 1;
        for (ConnectionContext ctx : connectionManager.getAll()) {
            log.info("[{}] {} {} - {}:{}",
                    i++,
                    ctx.getRemote().getNodeId(),
                    ctx.getRemote().getNodeName(),
                    ctx.getRemoteHost(),
                    ctx.getRemote().getPort());
        }
    }

    @Override
    public void read(ConnectionContext context, Command command) {
        // не используется
    }
}
