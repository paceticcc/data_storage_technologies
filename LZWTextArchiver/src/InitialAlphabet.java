import java.util.HashMap;

public class InitialAlphabet {
    private final HashMap<String, String> initialAlphabet;
    private final int currCode;
    private final int currCodesLength;

    public InitialAlphabet(HashMap<String, String> initialAlphabet, int lastCode, int currCodesLength) {
        this.initialAlphabet = initialAlphabet;
        this.currCode = lastCode;
        this.currCodesLength = currCodesLength;
    }

    public int getCurrCodesLength() {
        return currCodesLength;
    }

    public HashMap<String, String> getInitialAlphabet() {
        return new HashMap<>(initialAlphabet);
    }

    public int getCurrCode() {
        return currCode;
    }
}
