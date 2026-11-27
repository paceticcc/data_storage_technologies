import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class Main {
    private static final TextArchiver archiver = new TextArchiver();

    public static void main(String[] args) {
        try {
            Path inFile = Path.of(args[0]);
            Path compressedFile = archiver.archiveTextFile(inFile);
            Path decompressedFile = archiver.decompressFile(compressedFile);

            System.out.println("Файлы идентичны: " + (Files.mismatch(inFile, decompressedFile) == -1));
            long inFileSize = Files.size(inFile);
            long compressedFileSize = Files.size(compressedFile);
            double compressionRatio = inFileSize / (double) compressedFileSize;
            System.out.println("Размер входного файла: " + inFileSize + "; размер сжатого файла: " + compressedFileSize);
            System.out.println("Степень сжатия: " + compressionRatio);
        } catch (InvalidPathException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}