package ru.sysoev.sdl.protocol;

import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.connection.ConnectionContext;

public interface Protocol {
    boolean supports(CommandType commandType);

    void write(ConnectionContext context, Command command);

    void read(ConnectionContext context, Command command);
}
