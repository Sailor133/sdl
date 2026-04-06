package ru.sysoev.sdl.model;

import lombok.Getter;
import lombok.Setter;

import java.net.InetAddress;
import java.util.UUID;

@Getter
@Setter
public class DiscoveryMessage {

    private final UUID nodeId;
    private final String nodeName;
    private final int tcpPort;
    private final InetAddress address;

    private volatile long lastSeen;

    public DiscoveryMessage(String nodeName, int tcpPort, InetAddress address) {
        this(UUID.randomUUID(), nodeName, tcpPort, address);
    }

    public DiscoveryMessage(UUID nodeId, String nodeName, int tcpPort, InetAddress address) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.tcpPort = tcpPort;
        this.address = address;
        this.lastSeen = System.currentTimeMillis();
    }

    public void updateLastSeen() {
        this.lastSeen = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "NodeId: " + this.nodeId + "\n" +
                "NodeName: " + this.nodeName + "\n" +
                "TCP Port: " + this.tcpPort + "\n" +
                "Address: " + this.address;
    }
}
