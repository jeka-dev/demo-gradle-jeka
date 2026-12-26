package dev.jeka.demo.qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

/**
 * Prints a text or a URL as a QR code in the terminal.
 */
public class QrCode {

    // Black on white whatever the colors of the terminal: most scanners don't read inverted codes
    private static final String BLACK_ON_WHITE = "\u001B[38;5;16;48;5;231m";
    private static final String RESET = "\u001B[0m";

    private static final int MARGIN = 4;  // in cells, as the standard asks

    public static void main(String[] args) {
        String text = String.join(" ", args);
        if (text.isBlank()) {
            System.err.println("Usage: qrcode <text or URL>");
            System.exit(1);
        }
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try {
            render(encode(text)).lines().forEach(line -> out.println(BLACK_ON_WHITE + line + RESET));
            out.println(text);
        } catch (WriterException e) {
            System.err.println("This text can't be encoded: " + e.getMessage());
            System.exit(1);
        }
    }

    static BitMatrix encode(String text) throws WriterException {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, MARGIN);
        if (!StandardCharsets.US_ASCII.newEncoder().canEncode(text)) {  // declared only when needed: it makes a bigger code
            hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        }
        return new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints);  // 0: one cell per module
    }

    /**
     * A character is twice as high as wide: each one draws two cells, one above the other.
     */
    static String render(BitMatrix matrix) {
        StringBuilder result = new StringBuilder();
        for (int y = 0; y < matrix.getHeight(); y += 2) {
            for (int x = 0; x < matrix.getWidth(); x++) {
                boolean top = matrix.get(x, y);
                boolean bottom = y + 1 < matrix.getHeight() && matrix.get(x, y + 1);
                result.append(top && bottom ? '█' : top ? '▀' : bottom ? '▄' : ' ');
            }
            result.append('\n');
        }
        return result.toString();
    }
}
