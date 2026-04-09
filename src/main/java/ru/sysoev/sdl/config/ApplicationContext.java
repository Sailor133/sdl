package ru.sysoev.sdl.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import ru.sysoev.sdl.controller.ConsoleController;
import ru.sysoev.sdl.controller.DiscoveryController;
import ru.sysoev.sdl.controller.TcpController;

@Getter
@Setter
@RequiredArgsConstructor
public class ApplicationContext {

    private final TcpController tcpController;
    private final ConsoleController consoleController;
    private final DiscoveryController discoveryController;
}