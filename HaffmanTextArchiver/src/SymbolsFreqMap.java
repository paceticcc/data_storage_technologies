import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;

public class SymbolsFreqMap extends HashMap<Character, Integer> {
    public void fillFromFile(Path filePath) {
        try (Reader reader = Files.newBufferedReader(filePath)) {
            int ch;
            while ((ch = reader.read()) != -1){
                Integer symbolCount = this.get((char) ch);
                if (symbolCount != null) {
                    symbolCount++;
                    this.put((char) ch, symbolCount);
                } else {
                    this.put((char) ch, 1);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
