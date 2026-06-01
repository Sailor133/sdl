package ru.sysoev.sdl.connection;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    private final Map<String, ConnectionContext> connections = new ConcurrentHashMap<>();
    private volatile ConnectionContext activeContext;

    public void add(ConnectionContext context) {
        connections.put(context.getRemote().getNodeName(), context);
    }

    public Collection<ConnectionContext> getAll() {
        return connections.values();
    }

    public ConnectionContext getActive() {
        return activeContext == null ? null : activeContext;
    }

    public void setActive(String nodeName) {
        this.activeContext = connections.get(nodeName);
    }

    public ConnectionContext getByNodeName(String nodeName) {
        return connections.get(nodeName);
    }

    public int size() {
        return connections.size();
    }
}