import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

public class BitInputStream implements Closeable {
    private InputStream inputStream;
    private int currentByte = 0;
    private int currentOffset = 7;

    public BitInputStream(InputStream stream) {
        this.inputStream = stream;
    }

    public int readBit() throws IOException {
        if (currentOffset == 7) {
            this.currentByte = this.inputStream.read();
        }

        if (this.currentByte != -1) {
            int bit = (currentByte >> currentOffset) & 1;
            currentOffset--;
            if (currentOffset < 0) {
                currentOffset = 7;
                currentByte = 0;
            }

            return bit;
        } else {
            return -1;
        }
    }

    public void close() throws IOException {
        currentByte = 0;
        currentOffset = 7;
        inputStream.close();
    }
}
