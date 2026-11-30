import java.util.HashMap;

public class InitialAlphabet {
    private final HashMap<String, Integer> initialAlphabet;
    private final int currCode;
    private final int currCodesLength;

    public InitialAlphabet(HashMap<String, Integer> initialAlphabet, int lastCode, int currCodesLength) {
        this.initialAlphabet = initialAlphabet;
        this.currCode = lastCode;
        this.currCodesLength = currCodesLength;
    }

    public int getCurrCodesLength() {
        return currCodesLength;
    }

    public HashMap<String, Integer> getInitialAlphabet() {
        return new HashMap<>(initialAlphabet);
    }

    public int getCurrCode() {
        return currCode;
    }
}
