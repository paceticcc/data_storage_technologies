import java.io.IOException;
import java.nio.file.Path;

public class Main {
    private static TextArchiver archiver = new TextArchiver();
    public static void main(String[] args) {
        try {
            Path comepressedFilePath = archiver.archiveTextFile(Path.of(args[0]), (byte) 3);
            Path decompressedFilePath = archiver.decompressByLZW(comepressedFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка архивации: " + e.getMessage());
            e.printStackTrace();
        }
    }
}