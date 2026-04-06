package ru.sysoev.sdl.utils;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.Map;

public class PayloadCodec {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static byte[] encode(Map<String, Object> payload){
        if (payload == null) {
            return new byte[0];
        }
        return MAPPER.writeValueAsBytes(payload);
    }

    public static Map<String, Object> decode(byte[] bytes){
        if (bytes == null || bytes.length == 0) {
            return Collections.emptyMap();
        }
        return MAPPER.readValue(bytes, new TypeReference<>() {});
    }
}
