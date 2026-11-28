package com.creatorhub.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Share Intents with FileProvider URIs: one asset, several assets, or a whole
 * project zip. No server, no cost (Phase 6).
 */
public final class ShareHelper {

    private ShareHelper() {
    }

    public static Uri contentUri(Context context, File file) {
        return FileProvider.getUriForFile(context,
                context.getPackageName() + ".fileprovider", file);
    }

    /** ACTION_SEND for a single file. */
    public static void shareSingle(Context context, File file, String title) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(FileUtils.mimeTypeFor(file.getName()));
        intent.putExtra(Intent.EXTRA_STREAM, contentUri(context, file));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, title));
    }

    /** ACTION_SEND_MULTIPLE for a list of files. */
    public static void shareMultiple(Context context, List<File> files, String title) {
        if (files == null || files.isEmpty()) {
            return;
        }
        if (files.size() == 1) {
            shareSingle(context, files.get(0), title);
            return;
        }
        ArrayList<Uri> uris = new ArrayList<>();
        for (File file : files) {
            uris.add(contentUri(context, file));
        }
        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
        intent.setType("*/*");
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, title));
    }
}
