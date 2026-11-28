package com.creatorhub.util;

import android.content.Context;
import android.net.Uri;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * File handling: copying picked files into app storage, creating image files
 * for the camera, deleting files and building JSON snapshots for export.
 */
public final class FileUtils {

    private FileUtils() {
    }

    /** A new uniquely named file inside {@code filesDir/subDir}. */
    public static File newImageFile(Context context, String subDir) {
        File dir = new File(context.getFilesDir(), subDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        return new File(dir, "IMG_" + stamp + "_" + UUID.randomUUID().toString()
                .substring(0, 6) + ".jpg");
    }

    /**
     * Copies a file selected through the Storage Access Framework into app
     * storage so the app does not depend on the temporary picker URI.
     *
     * @return the copied file, or null when the copy failed.
     */
    public static File copyUriToAppStorage(Context context, Uri uri, String subDir) {
        InputStream in = null;
        OutputStream out = null;
        try {
            File dir = new File(context.getFilesDir(), subDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String displayName = queryDisplayName(context, uri);
            if (displayName == null) {
                displayName = "import_" + UUID.randomUUID();
            }
            // Make the file name unique so repeated imports never collide.
            String safeName = UUID.randomUUID().toString().substring(0, 6) + "_" + displayName;
            File target = new File(dir, safeName);

            in = context.getContentResolver().openInputStream(uri);
            out = new FileOutputStream(target);
            if (in == null) {
                return null;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return target;
        } catch (IOException | SecurityException e) {
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException ignored) {
            }
        }
    }

    private static String queryDisplayName(Context context, Uri uri) {
        android.database.Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (index >= 0 && cursor.getString(index) != null) {
                    return cursor.getString(index);
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public static boolean deleteQuietly(String path) {
        if (path == null) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.delete();
    }

    /** Guesses a MIME type from a file name, used by share intents. */
    public static String mimeTypeFor(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "application/octet-stream";
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return type == null ? "application/octet-stream" : type;
    }
}
