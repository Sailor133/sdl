package ru.sysoev.sdl.connection;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import ru.sysoev.sdl.model.PeerModel;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Path;

@Getter
@Setter
@RequiredArgsConstructor
public class ConnectionContext {
    private final DataInputStream in;
    private final DataOutputStream out;
    private final PeerModel self;
    private final Path storageDir;
    private final boolean isOutbound;
    private final String remoteHost;

    private PeerModel remote;

    public static ConnectionContext init(Socket socket, PeerModel self, Path storageDir, boolean isOutbound) throws IOException {
        return new ConnectionContext(
                new DataInputStream(socket.getInputStream()),
                new DataOutputStream(socket.getOutputStream()),
                self,
                storageDir,
                isOutbound,
                socket.getInetAddress().getHostAddress() );
    }
}
