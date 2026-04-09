package ru.sysoev.sdl;

import ru.sysoev.sdl.config.ApplicationContext;
import ru.sysoev.sdl.config.ApplicationFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class SdlApplication {


    public static void main(String[] args) {
        int port;
        System.out.println("Введи порт");
        Scanner scanner = new Scanner(System.in);
        while (true) {
            try {
                port = Integer.parseInt(scanner.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введи нормальный порт.");
            }
        }

        Path storageDir;
        while (true) {
            System.out.println("Введи путь куда сохранять");
            String input = scanner.nextLine();
            storageDir = Paths.get(input).toAbsolutePath().normalize();
            System.out.println("Ты уверен, что сюда " + storageDir + " ? (y/n)");
            if (!scanner.nextLine().equalsIgnoreCase("y")) {
                continue;
            }
            try {
                if(!Files.isDirectory(storageDir)) {
                    System.out.println("Путь до ПАПКИ!");
                    continue;
                }
                Files.createDirectories(storageDir);
                break;
            } catch (IOException e) {
                System.out.println("Не удалось создать директорию: " + e.getMessage());
            }
        }

        ApplicationContext context = ApplicationFactory.create(port, storageDir);

        context.getTcpController().start();
        context.getConsoleController().start();
        context.getDiscoveryController().start();
    }
}
