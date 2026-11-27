import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;

public class BitOutputStream implements Closeable {
    private final OutputStream outputStream;
    private byte currentByte = 0;
    private int filledBitsCount = 0;

    public BitOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    public void writeBit(int bit) throws IllegalArgumentException, IOException {
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("Bit must be 0 or 1");
        }

        currentByte = (byte) ((currentByte << 1) | bit);
        filledBitsCount++;

        if (filledBitsCount == 8) {
            outputStream.write(currentByte);
            currentByte = 0;
            filledBitsCount = 0;
        }
    }

    public void close() throws IOException {
        while (filledBitsCount < 8) {
            currentByte = (byte) ((currentByte << 1));
            filledBitsCount++;
        }
        outputStream.write(currentByte);

        outputStream.close();
    }
}
