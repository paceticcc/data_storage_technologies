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
        totalBitsCount = 0;
        initialAlphabet = initializeCodesTable(inputFilePath, startCodesLength);

        Path compressedFile = Path.of("compressed.bin");
        Files.deleteIfExists(compressedFile);
        Files.createFile(compressedFile);

        archiveByLZW(inputFilePath, compressedFile);
        return compressedFile;
    }

    public Path decompressByLZW(Path compressedFilePath) throws IOException {
        Path decompressedFile = Path.of("decompressed.txt");
        Files.deleteIfExists(decompressedFile);

        try (BufferedWriter writer = Files.newBufferedWriter(
                decompressedFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE);
             BitInputStream inputStream = new BitInputStream(new FileInputStream(compressedFilePath.toFile()))) {

            if (totalBitsCount == 0) {
                return decompressedFile;
            }

            // Словарь декодера: Код (Integer) -> Строка (String)
            HashMap<Integer, String> codesTable = new HashMap<>();
            for (Map.Entry<String, Integer> entry : initialAlphabet.getInitialAlphabet().entrySet()) {
                codesTable.put(entry.getValue(), entry.getKey());
            }

            int nextAvailableCode = initialAlphabet.getCurrCode() + 1;
            int currCodesLength = initialAlphabet.getCurrCodesLength();
            int availableCodesCount = (int) Math.pow(2, currCodesLength);
            int readedBitsCount = 0;

            // 1. Читаем самый первый код
            int firstCode = readCodeAsInt(inputStream, currCodesLength);
            readedBitsCount += currCodesLength;

            String prevStr = codesTable.get(firstCode);
            writer.write(prevStr);

            // 2. Основной цикл декодирования
            while (readedBitsCount < totalBitsCount) {
                // Увеличиваем разрядность синхронно с кодером
                if (nextAvailableCode >= availableCodesCount) {
                    currCodesLength++;
                    availableCodesCount = (int) Math.pow(2, currCodesLength);
                }

                int currCode = readCodeAsInt(inputStream, currCodesLength);
                readedBitsCount += currCodesLength;

                String entry;
                if (codesTable.containsKey(currCode)) {
                    entry = codesTable.get(currCode);
                } else if (currCode == nextAvailableCode) {
                    // ИСПРАВЛЕНИЕ ОШИБКИ KwKwK:
                    // Кода еще нет в словаре, так как кодер только что его создал и сразу отправил
                    entry = prevStr + prevStr.charAt(0);
                } else {
                    throw new IOException("Поврежденный сжатый поток: неизвестный код " + currCode);
                }

                writer.write(entry);

                // Добавляем новую фразу в словарь: предыдущая строка + первый символ текущей
                codesTable.put(nextAvailableCode, prevStr + entry.charAt(0));
                nextAvailableCode++;

                prevStr = entry;
            }
        }

        return decompressedFile;
    }

    private int readCodeAsInt(BitInputStream inputStream, int codeLength) throws IOException {
        int code = 0;
        for (int i = 0; i < codeLength; i++) {
            int bit = inputStream.readBit();
            if (bit == -1) {
                throw new EOFException("Неожиданный конец файла при чтении кода");
            }
            code = (code << 1) | bit;
        }
        return code;
    }

    private void archiveByLZW(Path inputFilePath, Path compressedFilePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(inputFilePath, StandardCharsets.UTF_8);
             BitOutputStream outputStream = new BitOutputStream(new FileOutputStream(compressedFilePath.toFile()))) {

            HashMap<String, Integer> codesTable = initialAlphabet.getInitialAlphabet();
            int nextAvailableCode = initialAlphabet.getCurrCode() + 1;
            int currCodesLength = initialAlphabet.getCurrCodesLength();
            int availableCodesCount = (int) Math.pow(2, currCodesLength);

            StringBuilder currStrBuilder = new StringBuilder();
            int chNum = reader.read();
            if (chNum != -1) {
                currStrBuilder.append((char) chNum);
            }

            while ((chNum = reader.read()) != -1) {
                char ch = (char) chNum;
                String combined = currStrBuilder.toString() + ch;

                if (codesTable.containsKey(combined)) {
                    currStrBuilder.append(ch);
                } else {
                    // Записываем код текущей найденной строки
                    int codeToWrite = codesTable.get(currStrBuilder.toString());
                    writeCode(outputStream, codeToWrite, currCodesLength);

                    // Добавляем новую комбинацию в словарь
                    codesTable.put(combined, nextAvailableCode);
                    nextAvailableCode++;

                    // Проверяем, не пора ли увеличить длину кода для следующих записей
                    if (nextAvailableCode > availableCodesCount) {
                        currCodesLength++;
                        availableCodesCount = (int) Math.pow(2, currCodesLength);
                    }

                    currStrBuilder.setLength(0);
                    currStrBuilder.append(ch);
                }
            }

            // Записываем остаток буфера
            if (!currStrBuilder.isEmpty()) {
                int codeToWrite = codesTable.get(currStrBuilder.toString());
                writeCode(outputStream, codeToWrite, currCodesLength);
            }
        }
    }

    private void writeCode(BitOutputStream outputStream, int code, int codeLength) throws IOException {
        String binary = Integer.toBinaryString(code);
        binary = fillCodeByZeros(binary, codeLength);
        for (int i = 0; i < binary.length(); i++) {
            outputStream.writeBit(binary.charAt(i) - '0');
            totalBitsCount++;
        }
    }

    private InitialAlphabet initializeCodesTable(Path inputFilePath, byte startCodesLength) throws IOException {
        int currCodesLength = startCodesLength;
        int currCode = -1;
        int availableCodesCount = (int) Math.pow(2, currCodesLength);
        HashMap<String, Integer> codesTable = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(inputFilePath, StandardCharsets.UTF_8)) {
            int ch;
            while ((ch = reader.read()) != -1) {
                String s = String.valueOf((char) ch);
                if (!codesTable.containsKey(s)) {
                    currCode++;
                    if (currCode >= availableCodesCount) {
                        currCodesLength++;
                        availableCodesCount = (int) Math.pow(2, currCodesLength);
                    }
                    codesTable.put(s, currCode);
                }
            }
        }

        return new InitialAlphabet(codesTable, currCode, currCodesLength);
    }

    private String fillCodeByZeros(String codeToFill, int currCodesLength) {
        if (codeToFill.length() < currCodesLength) {
            return "0".repeat(currCodesLength - codeToFill.length()) + codeToFill;
        }
        return codeToFill;
    }
}
