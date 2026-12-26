package dev.jeka.demo.qrcode;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QrCodeTest {

    private static final int SCALE = 8;  // pixels per cell

    @ParameterizedTest
    @ValueSource(strings = {"https://jeka.dev", "Déjà vu, 日本", "a"})
    void printedCode_scanned_givesTheText(String text) throws Exception {
        String printed = QrCode.render(QrCode.encode(text));

        assertEquals(text, scan(printed.lines().toList()));
    }

    // Reads the printed characters back, as a phone would
    private static String scan(List<String> lines) throws Exception {
        int width = lines.get(0).length() * SCALE;
        int height = lines.size() * 2 * SCALE;
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int cellY = y / SCALE;
                char c = lines.get(cellY / 2).charAt(x / SCALE);
                boolean white = c == '█' || c == (cellY % 2 == 0 ? '▀' : '▄');
                pixels[y * width + x] = white ? 0xFFFFFF : 0x000000;
            }
        }
        BinaryBitmap image = new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(width, height, pixels)));
        return new QRCodeReader().decode(image, Map.of(DecodeHintType.TRY_HARDER, true)).getText();
    }
}
