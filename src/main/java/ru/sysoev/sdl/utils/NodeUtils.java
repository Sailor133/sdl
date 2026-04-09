package ru.sysoev.sdl.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class NodeUtils {
    public static String resolveNodeName() {
        try {
            return System.getProperty("user.name") + "@" + java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-node";
        }
    }

    public static String resolveNodeHost() throws UnknownHostException {
        return InetAddress.getLocalHost().getHostAddress();
    }
}
