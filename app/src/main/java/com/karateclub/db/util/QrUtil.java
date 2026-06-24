package com.karateclub.db.util;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

/**
 * Помощни методи за QR кода.
 * Форматът на съдържанието е "KARATECLUB:<id>", за да можем при сканиране
 * да разпознаем нашите кодове и да отворим точния състезател.
 */
public final class QrUtil {

    private static final String PREFIX = "KARATECLUB:";

    private QrUtil() {
    }

    /** Текстът, който кодираме в QR кода за даден състезател. */
    public static String contentForCompetitor(long competitorId) {
        return PREFIX + competitorId;
    }

    /** Генерира QR bitmap за даден състезател. */
    public static Bitmap generate(long competitorId, int sizePx) throws WriterException {
        BarcodeEncoder encoder = new BarcodeEncoder();
        return encoder.encodeBitmap(contentForCompetitor(competitorId),
                BarcodeFormat.QR_CODE, sizePx, sizePx);
    }

    /**
     * Опитва се да извлече id на състезател от сканиран текст.
     * Връща -1, ако кодът не е наш или не е валиден.
     */
    public static long parseCompetitorId(String scanned) {
        if (scanned == null || !scanned.startsWith(PREFIX)) {
            return -1;
        }
        try {
            return Long.parseLong(scanned.substring(PREFIX.length()).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
