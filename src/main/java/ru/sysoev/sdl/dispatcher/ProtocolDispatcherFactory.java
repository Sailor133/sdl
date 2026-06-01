package ru.sysoev.sdl.dispatcher;

import ru.sysoev.sdl.connection.ConnectionManager;
import ru.sysoev.sdl.dispatcher.impl.ProtocolDispatcher;
import ru.sysoev.sdl.protocol.local.ConnectionsProtocol;
import ru.sysoev.sdl.protocol.local.ResetConnectionProtocol;
import ru.sysoev.sdl.protocol.remote.DiscoveryProtocol;
import ru.sysoev.sdl.protocol.remote.HandshakeProtocol;
import ru.sysoev.sdl.protocol.Protocol;
import ru.sysoev.sdl.protocol.remote.SendProtocol;
import ru.sysoev.sdl.service.AckService;

import java.util.ArrayList;
import java.util.List;

public class ProtocolDispatcherFactory {

    public static ProtocolDispatcher create(AckService ackService, ConnectionManager connectionManager) {

        List<Protocol> protocols = new ArrayList<>();

        protocols.add(new HandshakeProtocol(ackService, connectionManager));
        protocols.add(new SendProtocol(ackService));
        protocols.add(new DiscoveryProtocol());
        protocols.add(new ConnectionsProtocol(connectionManager));
        protocols.add(new ResetConnectionProtocol(connectionManager));
        //TODO добавлять протоколы по мере необходимости

        return new ProtocolDispatcher(protocols);
    }
}
