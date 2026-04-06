package ru.sysoev.sdl.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileMetadataModle {

    private final String fileName;
    private final long fileSize;

    public FileMetadataModle(String fileName, long fileSize) {
        this.fileName = fileName;
        this.fileSize = fileSize;
    }
}
