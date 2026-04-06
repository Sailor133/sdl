package ru.sysoev.sdl.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class PeerModel {
    private final UUID nodeId;
    private final String nodeName;
    private final int port;

    public PeerModel(String nodeName, int port) {
        this(UUID.randomUUID(), nodeName, port);
    }
    public PeerModel(UUID nodeId, String nodeName, int port) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.port = port;
    }
}
