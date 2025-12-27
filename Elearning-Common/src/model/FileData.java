package model;

import java.io.Serializable;

public class FileData implements Serializable {
    private final String fileName;
    private final byte[] data;

    public FileData(String fileName, byte[] data) {
        this.fileName = fileName;
        this.data = data;
    }
    public String getFileName() { return fileName; }
    public byte[] getData() { return data; }
}
