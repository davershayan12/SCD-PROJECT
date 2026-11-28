package com.creatorhub.ui.assets;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.creatorhub.R;
import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.Repositories;
import com.creatorhub.util.FileUtils;

import java.io.File;

/**
 * Preview screen: images inline, videos in a VideoView, audio and documents
 * opened with an external Intent (Phase 5).
 */
public class AssetPreviewActivity extends AppCompatActivity {

    public static final String EXTRA_ASSET_ID = "extra_asset_id";

    private Asset asset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asset_preview);

        long assetId = getIntent().getLongExtra(EXTRA_ASSET_ID, -1);
        loadAsset(assetId);

        findViewById(R.id.buttonOpenExternal).setOnClickListener(v -> openExternally());
    }

    private void loadAsset(long assetId) {
        Repositories.runAsync(() -> {
            Asset loaded = AppRepositories.get(getApplicationContext()).assets().getById(assetId);
            runOnUiThread(() -> {
                if (loaded == null) {
                    Toast.makeText(this, "Asset not found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                asset = loaded;
                show();
            });
        });
    }

    private void show() {
        TextView nameView = findViewById(R.id.previewName);
        nameView.setText(asset.name);

        File file = asset.path == null ? null : new File(asset.path);
        AssetType type = asset.type;

        if (file == null || !file.exists()) {
            // Edge case: the file behind the record was deleted.
            findViewById(R.id.previewFallback).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.previewFallback)).setText(
                    "File is missing on disk. Delete this asset from the library.");
            findViewById(R.id.buttonOpenExternal).setEnabled(false);
            return;
        }

        if (type == AssetType.IMAGE) {
            findViewById(R.id.previewImage).setVisibility(View.VISIBLE);
            android.widget.ImageView imageView = findViewById(R.id.previewImage);
            Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            } else {
                findViewById(R.id.previewFallback).setVisibility(View.VISIBLE);
            }
        } else if (type == AssetType.VIDEO) {
            VideoView videoView = findViewById(R.id.previewVideo);
            videoView.setVisibility(View.VISIBLE);
            videoView.setVideoPath(file.getAbsolutePath());
            videoView.setMediaController(new MediaController(this));
            videoView.start();
        } else {
            findViewById(R.id.previewFallback).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.previewFallback)).setText(
                    "This " + (type == null ? "" : type.name().toLowerCase())
                            + " opens with another app.");
        }
    }

    private void openExternally() {
        if (asset == null || asset.path == null) {
            return;
        }
        File file = new File(asset.path);
        Uri uri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, FileUtils.mimeTypeFor(file.getName()));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "No app can open this file", Toast.LENGTH_SHORT).show();
        }
    }
}
