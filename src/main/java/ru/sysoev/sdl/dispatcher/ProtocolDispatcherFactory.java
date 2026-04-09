package ru.sysoev.sdl.dispatcher;

import ru.sysoev.sdl.dispatcher.impl.ProtocolDispatcher;
import ru.sysoev.sdl.protocol.DiscoveryProtocol;
import ru.sysoev.sdl.protocol.HandshakeProtocol;
import ru.sysoev.sdl.protocol.Protocol;
import ru.sysoev.sdl.protocol.SendProtocol;
import ru.sysoev.sdl.service.AckService;

import java.util.ArrayList;
import java.util.List;

public class ProtocolDispatcherFactory {

    public static ProtocolDispatcher create(AckService ackService) {

        List<Protocol> protocols = new ArrayList<>();

        protocols.add(new HandshakeProtocol(ackService));
        protocols.add(new SendProtocol(ackService));
        protocols.add(new DiscoveryProtocol());
        //TODO добавлять протоколы по мере необходимости

        return new ProtocolDispatcher(protocols);
    }
}
