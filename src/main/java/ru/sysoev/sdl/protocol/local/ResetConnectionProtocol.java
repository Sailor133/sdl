package ru.sysoev.sdl.protocol.local;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.protocol.Protocol;

@Log4j2
public class ResetConnectionProtocol implements Protocol {

    private final ConnectionManager connectionManager;

    public ResetConnectionProtocol(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public boolean supports(CommandType commandType) {
        return commandType == CommandType.RESET_CONNECTION;
    }

    @Override
    public void write(ConnectionContext context, Command command) {
        String nodeName = command.getPayload().get("nodeName").toString();

        ConnectionContext ctx = connectionManager.getByNodeName(nodeName);

        if (ctx == null) {
            log.warn("Не найдено подключение {}", nodeName);
            return;
        }

        connectionManager.setActive(nodeName);
        log.info("Активное соединение: {}", nodeName);
    }

    @Override
    public void read(ConnectionContext context, Command command) {
    }
}
