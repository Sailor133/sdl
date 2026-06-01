package ru.sysoev.sdl.dispatcher;

import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.model.Direction;

public interface Dispatcher {
    void dispatch(Command inputCommand, ConnectionContext context, Direction direction);
}
