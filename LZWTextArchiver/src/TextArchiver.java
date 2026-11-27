import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;

public class TextArchiver {
    private InitialAlphabet initialAlphabet;
    private int totalBitsCount;

    public Path archiveTextFile(Path inputFilePath, byte startCodesLength) throws IOException {
        try {
            initialAlphabet = initializeCodesTable(inputFilePath, startCodesLength);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Path compressedFile = Path.of("compressed.bin");
        if (!Files.exists(compressedFile)) {
            Files.createFile(compressedFile);
        }
        archiveByLZW(inputFilePath, compressedFile);

        return compressedFile;
    }

    public Path decompressByLZW(Path compressedFilePath) throws IOException {
        Path decompressedFile = Path.of("decompressed.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(
                decompressedFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            BitInputStream inputStream = new BitInputStream(new FileInputStream(compressedFilePath.toFile()));
            int readedBitsCount = 0;
            HashMap<String, String> codesTable = new HashMap<>();
            for (Map.Entry<String, String> entry : initialAlphabet.getInitialAlphabet().entrySet()) {
                codesTable.put(entry.getValue(), entry.getKey());
            }
            int currCode = initialAlphabet.getCurrCode();
            int currCodesLength = initialAlphabet.getCurrCodesLength();
            int availableCodesCount = (int) Math.pow(2, currCodesLength);
            StringBuilder currStrBuilder = new StringBuilder();

            while (readedBitsCount <= totalBitsCount) {
                // увеличиваем длину кода на 1 бит
                if (currCode == availableCodesCount - 1) {
                    currCodesLength++;
                    availableCodesCount = (int) Math.pow(2, currCodesLength);
                }

                //читаем код и ищем соответствующую строку в таблице
                StringBuilder nextCode = new StringBuilder(readCode(inputStream, currCodesLength));
                readedBitsCount += nextCode.length();
                String strByCode = codesTable.get(nextCode.toString());
                while (strByCode == null) {
                    nextCode.deleteCharAt(0);
                    strByCode = codesTable.get(nextCode.toString());
                }

                if ((currStrBuilder.toString() + strByCode).equals("ка")) {
                    System.out.println("#");
                }

                if (!codesTable.containsValue(currStrBuilder.toString() + strByCode)) {
                    currCode++;

                    writer.write(currStrBuilder.toString());

                    String newCode = Integer.toBinaryString(currCode);
                    newCode = fillCodeByZeros(newCode, currCodesLength);
                    codesTable.put(newCode, currStrBuilder.toString() + strByCode);
                    currStrBuilder.setLength(0);
                    currStrBuilder.append(strByCode);
                } else {
                    currStrBuilder.append(strByCode);
                }
            }
        }

        return decompressedFile;
    }

    private String readCode(BitInputStream inputStream, int codeLength) throws IOException{
        StringBuilder readedCodeBuilder = new StringBuilder();
        for (int i = 0; i < codeLength; i++) {
            int bit = inputStream.readBit();
            if (bit != -1) {
                readedCodeBuilder.append(bit);
            } else {
                break;
            }
        }

        return readedCodeBuilder.toString();
    }

    private void archiveByLZW(Path inputFilePath, Path compressedFilePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(inputFilePath)) {
            try (BitOutputStream outputStream = new BitOutputStream(new FileOutputStream(compressedFilePath.toFile()))) {
                HashMap<String, String> codesTable = initialAlphabet.getInitialAlphabet();
                int currCode = initialAlphabet.getCurrCode();
                int currCodesLength = initialAlphabet.getCurrCodesLength();
                int availableCodesCount = (int) Math.pow(2, currCodesLength);

                StringBuilder currStrBuilder = new StringBuilder();
                int chNum = reader.read();
                char ch = (char) chNum;
                if (chNum != -1) {
                    currStrBuilder.append(ch);
                }

                while ((chNum = reader.read()) != -1) {
                    if (currCode == availableCodesCount) {
                        currCodesLength++;
                        availableCodesCount = (int) Math.pow(2, currCodesLength);
                    }

                    ch = (char) chNum;
                    if (!codesTable.containsKey(currStrBuilder.toString() + ch)) {
                        currCode++;

                        String currStr = currStrBuilder.toString();
                        String currStrCode = codesTable.get(currStr);
                        currStrBuilder.setLength(0);
                        currStrCode = fillCodeByZeros(currStrCode, currCodesLength);

                        for (int i = 0; i < currStrCode.length(); i++) {
                            int bit = Integer.parseInt("" + currStrCode.charAt(i));
                            outputStream.writeBit(bit);
                            totalBitsCount++;
                        }

                        currStr += ch;
                        String newCode = Integer.toBinaryString(currCode);
                        newCode = fillCodeByZeros(newCode, currCodesLength);
                        codesTable.put(currStr, newCode);
                        currStrBuilder.append(ch);
                    } else {
                        currStrBuilder.append(ch);
                    }
                }

                if (!currStrBuilder.isEmpty()) {
                    String currStrCode = codesTable.get(currStrBuilder.toString());
                    currStrBuilder.setLength(0);
                    currStrCode = fillCodeByZeros(currStrCode, currCodesLength);

                    for (int i = 0; i < currStrCode.length(); i++) {
                        int bit = Integer.parseInt("" + currStrCode.charAt(i));
                        outputStream.writeBit(bit);
                        totalBitsCount++;
                    }
                }
            }
        }
    }

    private InitialAlphabet initializeCodesTable(Path inputFilePath, byte startCodesLength) throws IOException {
        int currCodesLength = startCodesLength;
        int currCode = -1; // интовое представление кода, все равно что индекс
        int availableCodesCount = (int) Math.pow(2, currCodesLength);
        HashMap<String, String> codesTable = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(inputFilePath)) {
            int ch;
            while ((ch = reader.read()) != -1) {
                String s = "" + (char) ch;
                if (!codesTable.containsKey(s)) {
                    if (currCode == availableCodesCount) {
                        currCodesLength++;
                        availableCodesCount = (int) Math.pow(2, currCodesLength);
                    }

                    currCode++;
                    String currCodeStr = Integer.toBinaryString(currCode); // строчное представление кода, последовательность бит
                    currCodeStr = fillCodeByZeros(currCodeStr, currCodesLength);

                    codesTable.put(s, currCodeStr);
                }
            }
        }

        return new InitialAlphabet(codesTable, currCode, currCodesLength);
    }

    private String fillCodeByZeros(String codeToFill, int currCodesLength) {
        if (codeToFill.length() <= currCodesLength) {
            codeToFill = "0".repeat(currCodesLength - codeToFill.length()) + codeToFill;
        }

        return codeToFill;
    }
}
