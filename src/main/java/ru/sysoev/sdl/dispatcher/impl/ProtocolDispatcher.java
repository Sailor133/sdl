package ru.sysoev.sdl.dispatcher.impl;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.dispatcher.Dispatcher;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.model.Direction;
import ru.sysoev.sdl.protocol.Protocol;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Log4j2
public class ProtocolDispatcher implements Dispatcher {

    private final Map<CommandType, Protocol> protocolMap;

    ///вместо цепочки обязаности создаем мапу,
    /// которая предоставляет нужный диспачер
    public ProtocolDispatcher(List<Protocol> protocols) {
        this.protocolMap = new EnumMap<>(CommandType.class);

        for (Protocol protocol : protocols) {
            for (CommandType type : CommandType.values()) {
                if (protocol.supports(type)) {
                    protocolMap.put(type, protocol);
                }
            }
        }
    }

    @Override
    public void dispatch(Command command, ConnectionContext context,  Direction direction) {
        Protocol protocol = protocolMap.get(command.getCommandType());
        if (protocol == null) {
            log.warn("Не найден обработчик для типа {}", command.getCommandType());
            return;
        }

        if (direction == Direction.INBOUND) {
            protocol.read(context, command);
        } else {
            protocol.write(context,command);
        }
    }
}
