import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;

public class TextArchiver {
    private HuffmanCodeTree huffmanCodeTree = new HuffmanCodeTree();
    private int bitsCount = 0;
    private HashMap<Character, String> codesTable = new HashMap<>();

    public Path archiveTextFile(Path inputFilePath) {
        SymbolsFreqMap symbolsFreqMap = new SymbolsFreqMap();
        symbolsFreqMap.fillFromFile(inputFilePath);
        this.huffmanCodeTree.build(symbolsFreqMap);
        this.codesTable = this.huffmanCodeTree.getCodesTable();
        System.out.println(this.codesTable);
        Path compressedFile = Path.of("compressed.bin");
        try (Reader reader = Files.newBufferedReader(inputFilePath)) {
            if (!Files.exists(compressedFile)) {
                Files.createFile(compressedFile);
            }

            BitOutputStream bitOutputStream = new BitOutputStream(new FileOutputStream(compressedFile.toFile()));
            int ch;
            while ((ch = reader.read()) != -1) {
                String characterCode = codesTable.get((char) ch);
                for (int i = 0; i < characterCode.length(); i++) {
                    this.bitsCount++;
                    int bit = (characterCode.charAt(i) == '0') ? 0 : 1;
                    bitOutputStream.writeBit(bit);
                }
            }

            bitOutputStream.close();
        } catch(IOException e) {
            e.printStackTrace();
        }

        return compressedFile;
    }

    public Path decompressFile(Path compressedFilePath) {
        Path decompressedFile = Path.of("decompressed.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(
                decompressedFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            BitInputStream bitInputStream = new BitInputStream(new FileInputStream(compressedFilePath.toFile()));
            int bit;
            int readedBitsCount = 0;
            TreeNode node = this.huffmanCodeTree.root;
            while (readedBitsCount <= this.bitsCount) {
                if (node.left != null) {
                    bit = bitInputStream.readBit();
                    readedBitsCount++;
                    if (bit == 0) {
                        node = node.left;
                    } else {
                        node = node.right;
                    }
                } else {
                    writer.write(node.name.charAt(0));
                    node = this.huffmanCodeTree.root;
                }
            }

            bitInputStream.close();
        } catch(IOException e) {
            e.printStackTrace();
        }

        return decompressedFile;
    }
}
