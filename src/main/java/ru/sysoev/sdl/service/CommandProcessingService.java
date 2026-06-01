package ru.sysoev.sdl.service;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.dispatcher.impl.ProtocolDispatcher;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.model.Direction;
import ru.sysoev.sdl.utils.CommandCodec;

@Log4j2
public class CommandProcessingService {

    private final ProtocolDispatcher dispatcher;
    private final AckService ackService;

    public CommandProcessingService(ProtocolDispatcher dispatcher, AckService ackService) {
        this.dispatcher = dispatcher;
        this.ackService = ackService;
    }

    // для TCP (входящие)
    public void processConnection(ConnectionContext context) throws Exception {
        while (true) {
            Command command = CommandCodec.parseFromTcp(context);

            log.debug("Получена команда: {} id={}", command.getCommandType(), command.getCommandId());
            if (command.getCommandType() == CommandType.ACK) {
                ackService.complete(command.getCommandId());
                continue;
            }
            dispatcher.dispatch(command, context, Direction.INBOUND);
        }
    }

    // для консоли (исходящие)
    public void processCommand(Command command, ConnectionContext currentContext) {
        dispatcher.dispatch(command, currentContext, Direction.OUTBOUND);
    }
}