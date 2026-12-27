package dev.jeka.demo.qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

/**
 * Prints a text or a URL as a QR code in the terminal.
 */
public class QrCode {

    private static final int MARGIN = 4;  // in cells, as the standard asks

    // White on black, whatever the colors of the terminal: the white cells are the ones drawn
    private static final String WHITE_ON_BLACK = "\u001B[38;5;231;48;5;16m";
    private static final String RESET = "\u001B[0m";

    public static void main(String[] args) {
        String text = String.join(" ", args);
        if (text.isBlank()) {
            System.err.println("Usage: qrcode <text or URL>");
            System.exit(1);
        }
        try {
            BitMatrix matrix = encode(text);
            // On Windows, a native executable writes in UTF-8 whatever the encoding of the console: only ASCII is safe
            boolean blocks = !(isWindows() && isNativeExecutable()) && System.out.charset().newEncoder().canEncode("█▀▄");
            String code = blocks ? render(matrix) : renderAscii(matrix);
            boolean colors = !isWindows();  // some of its consoles print color codes as text
            code.lines().forEach(line -> System.out.println(colors ? WHITE_ON_BLACK + line + RESET : line));
            System.out.println(text);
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
     * Draws the white cells. A character is twice as high as wide: each one holds two cells, one above the other.
     */
    static String render(BitMatrix matrix) {
        StringBuilder result = new StringBuilder();
        for (int y = 0; y < matrix.getHeight(); y += 2) {
            for (int x = 0; x < matrix.getWidth(); x++) {
                boolean top = !matrix.get(x, y);
                boolean bottom = y + 1 < matrix.getHeight() && !matrix.get(x, y + 1);
                result.append(top && bottom ? '█' : top ? '▀' : bottom ? '▄' : ' ');
            }
            result.append('\n');
        }
        return result.toString();
    }

    /**
     * The same for a terminal that can't display blocks: two characters per cell.
     */
    static String renderAscii(BitMatrix matrix) {
        StringBuilder result = new StringBuilder();
        for (int y = 0; y < matrix.getHeight(); y++) {
            for (int x = 0; x < matrix.getWidth(); x++) {
                result.append(matrix.get(x, y) ? "  " : "##");
            }
            result.append('\n');
        }
        return result.toString();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").startsWith("Windows");
    }

    private static boolean isNativeExecutable() {
        return "runtime".equals(System.getProperty("org.graalvm.nativeimage.imagecode"));
    }
}
