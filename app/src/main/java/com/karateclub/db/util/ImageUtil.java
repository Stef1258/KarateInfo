package com.karateclub.db.util;

import android.content.Context;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Помощни методи за снимките на състезателите.
 * Всички снимки се пазят във вътрешната памет на приложението (getFilesDir/images),
 * а в базата се записва само абсолютният път.
 */
public final class ImageUtil {

    private ImageUtil() {
    }

    private static File imagesDir(Context context) {
        File dir = new File(context.getFilesDir(), "images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Създава нов празен файл за изхода на камерата и връща content:// Uri чрез FileProvider.
     * Пътят до файла се връща през holder, за да го запазим после в базата.
     */
    public static Uri createCameraImageUri(Context context, String[] outAbsolutePath) {
        File file = new File(imagesDir(context), "IMG_" + System.currentTimeMillis() + ".jpg");
        outAbsolutePath[0] = file.getAbsolutePath();
        String authority = context.getPackageName() + ".fileprovider";
        return FileProvider.getUriForFile(context, authority, file);
    }

    /**
     * Копира избрано от галерията изображение във вътрешната памет и връща абсолютния път.
     * Връща null при грешка.
     */
    public static String copyGalleryImage(Context context, Uri source) {
        File dest = new File(imagesDir(context), "IMG_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = context.getContentResolver().openInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            if (in == null) {
                return null;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return dest.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    /** Изтрива стар файл със снимка (при смяна), ако съществува и е в нашата папка. */
    public static void deleteImage(String absolutePath) {
        if (absolutePath == null) {
            return;
        }
        File f = new File(absolutePath);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    /** Трие стария файл само ако е различен от новия (за да не оставяме сираци). */
    public static void deleteImageIfReplaced(String oldPath, String newPath) {
        if (oldPath == null || oldPath.equals(newPath)) {
            return;
        }
        deleteImage(oldPath);
    }
}
