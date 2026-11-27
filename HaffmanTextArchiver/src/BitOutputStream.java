import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;

public class BitOutputStream implements Closeable {
    private OutputStream outputStream;
    private int current = 0;
    private int filledBitsCount = 0;

    public BitOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    public void writeBit(int bit) throws IOException {
        if (bit != 1 && bit != 0) throw new IllegalArgumentException();

        current = (current << 1) | bit;
        filledBitsCount++;

        if (filledBitsCount == 8) {
            outputStream.write(current);
            current = 0;
            filledBitsCount = 0;
        }
    }

    public void close() throws IOException {
        while (filledBitsCount < 8) {
            current = current << 1;
            filledBitsCount++;
        }
        outputStream.write(current);
        outputStream.close();
    }
}
