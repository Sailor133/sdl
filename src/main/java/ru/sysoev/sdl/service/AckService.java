package ru.sysoev.sdl.service;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.connection.ConnectionContext;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Log4j2
public class AckService {

    private final ConcurrentHashMap<UUID, CompletableFuture<Void>> waiters = new ConcurrentHashMap<>();

    private static final int ACK_AWAIT_SECONDS = 10;

    public void await(UUID id) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        waiters.put(id, future);

        try {
            future.get(ACK_AWAIT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Ошибка ожиадния ответа от ASK", e);
            throw new RuntimeException(e);
        } finally {
            waiters.remove(id);
        }
    }

    public void complete(UUID id) {
        CompletableFuture<Void> future = waiters.remove(id);
        if (future != null) {
            future.complete(null);
        }
    }

    public void sendAck(ConnectionContext context, UUID commandId) {
        try {
            DataOutputStream out = context.getOut();
            out.writeByte(CommandType.ACK.ordinal());
            out.writeLong(commandId.getMostSignificantBits());
            out.writeLong(commandId.getLeastSignificantBits());
            out.flush();
            log.debug("Удачная отпрвка ASK");
        } catch (IOException e) {
            log.error("Ошибка отправки подтверждающего ASK", e);
            throw new RuntimeException(e);
        }
    }
}