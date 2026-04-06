package ru.sysoev.sdl.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class Command {

    private CommandType commandType;
    private UUID commandId;
    private Map<String, Object> payload;

    public Command(CommandType commandType, UUID commandId){
        this.commandType = commandType;
        this.commandId = commandId;
    }
    public Command(CommandType commandType, UUID commandId, Map<String, Object> payload){
        this.commandType = commandType;
        this.commandId = commandId;
        this.payload = payload;
    }
}
