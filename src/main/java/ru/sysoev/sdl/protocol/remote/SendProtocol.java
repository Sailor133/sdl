package ru.sysoev.sdl.protocol.remote;

import lombok.extern.log4j.Log4j2;
import ru.sysoev.sdl.model.Command;
import ru.sysoev.sdl.model.CommandType;
import ru.sysoev.sdl.connection.ConnectionContext;
import ru.sysoev.sdl.protocol.Protocol;
import ru.sysoev.sdl.service.AckService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;

@Log4j2
public class SendProtocol implements Protocol {

    private final static int BUFFER_SIZE = 8192;

    private final AckService ackService;

    public SendProtocol(AckService ackService) {
        this.ackService = ackService;
    }

    @Override
    public boolean supports(CommandType commandType) {
        return commandType == CommandType.SEND_FILE;
    }

    @Override
    public void write(ConnectionContext context, Command command) {
        if (context == null) {
            log.error("Перед отправкой файлов выбери подключение");
            return;
        }
        DataOutputStream out = context.getOut();

        UUID commandId = command.getCommandId();
        String filePath = (String) command.getPayload().get("path");
        File file = new File(filePath);

        if (!validateFile(file, filePath)) return;

        try (FileInputStream fis = new FileInputStream(file)) {

            out.writeByte(command.getCommandType().ordinal());

            out.writeLong(commandId.getMostSignificantBits());
            out.writeLong(commandId.getLeastSignificantBits());

            //имя файла
            byte[] fileName = file.getName().getBytes(StandardCharsets.UTF_8);
            out.writeInt(fileName.length);
            out.write(fileName);

            //размер файла
            out.writeLong(file.length());

            //тело файла
            int read;
            byte[] buffer = new byte[BUFFER_SIZE];

            while ((read = fis.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            log.debug("Отправка SEND id={}", commandId);
            out.flush();
            if (context.isOutbound()) ackService.await(commandId);

        } catch (Exception e) {
            log.error("Ошибка отравки файла. {}", e.getMessage());
        }

    }

    @Override
    public void read(ConnectionContext context, Command command) {

        DataInputStream in = context.getIn();
        UUID commandId = command.getCommandId();

        try {
            int fileNameSize = in.readInt();
            byte[] fileNameBytes = new byte[fileNameSize];

            in.readFully(fileNameBytes);
            String fileName = new String(fileNameBytes, StandardCharsets.UTF_8);

            // размер файла
            long fileSize = in.readLong();

            Path outputPath = context.getStorageDir().resolve(fileName);

            byte[] buffer = new byte[BUFFER_SIZE];
            long remaining = fileSize;
            boolean isSuccess = true;

            try (FileOutputStream fos = new FileOutputStream(outputPath.toFile())) {
                //читаем файл
                while (remaining > 0) {
                    int read = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                    if (read == -1) {
                        isSuccess = false;
                        break;
                    }

                    fos.write(buffer, 0, read);
                    remaining -= read;
                }
                log.info("Пришел файл {} и сохранен в папку {}", fileName, context.getStorageDir().toString());
            }

            //При неисправности дочитываем поток до конца, чтобы освободить место под новые команды
            while (remaining > 0) {
                int skip = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                if (skip == -1) break;
                remaining -= skip;
            }

            if (isSuccess && remaining == 0) {
                log.info("Файл {} успешно получен", fileName);
            } else {
                log.warn("Файл {} получен некорректно (обрезан)", fileName);
            }

            ackService.sendAck(context, commandId);
        } catch (Exception e) {
            log.error("Ошибка приемки файла. {}", e.getMessage());
        }
    }

    private boolean validateFile(File file, String filePath) {
        if (!file.exists()) {
            log.error("Файл не существует {}", filePath);
            return false;
        }

        if (!file.isFile()) {
            log.error("Это не файл {}", filePath);
            return false;
        }

        if (!file.canRead()) {
            log.error("Нет доступа к файлу {}", filePath);
            return false;
        }
        return true;
    }

}
