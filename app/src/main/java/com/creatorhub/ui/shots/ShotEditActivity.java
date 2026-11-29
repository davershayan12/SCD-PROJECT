package com.creatorhub.ui.shots;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.creatorhub.R;
import com.creatorhub.data.model.Shot;
import com.creatorhub.util.FileUtils;
import com.creatorhub.viewmodel.ShotViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;

/**
 * Add or edit one shot. The storyboard image can be captured with the camera.
 */
public class ShotEditActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";
    public static final String EXTRA_SHOT_ID = "extra_shot_id";

    private ShotViewModel viewModel;
    private TextInputEditText descriptionInput;
    private TextInputEditText angleInput;
    private TextInputEditText locationInput;
    private TextInputEditText durationInput;
    private TextInputEditText captionInput;

    private long projectId;
    private Long editingShotId;
    private String capturedImagePath;
    private File pendingPhotoFile;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success) {
                    capturedImagePath = pendingPhotoFile.getAbsolutePath();
                    Toast.makeText(this, "Frame image captured", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shot_edit);

        viewModel = new ViewModelProvider(this).get(ShotViewModel.class);

        projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);
        editingShotId = getIntent().hasExtra(EXTRA_SHOT_ID)
                ? getIntent().getLongExtra(EXTRA_SHOT_ID, -1) : null;

        descriptionInput = findViewById(R.id.inputShotDescription);
        angleInput = findViewById(R.id.inputShotAngle);
        locationInput = findViewById(R.id.inputShotLocation);
        durationInput = findViewById(R.id.inputShotDuration);
        captionInput = findViewById(R.id.inputShotCaption);

        findViewById(R.id.buttonCaptureShotImage).setOnClickListener(v -> captureImage());

        if (editingShotId != null) {
            viewModel.loadShot(editingShotId, shot -> {
                if (shot != null && !isFinishing()) {
                    descriptionInput.setText(shot.description);
                    angleInput.setText(shot.cameraAngle);
                    locationInput.setText(shot.location);
                    captionInput.setText(shot.caption);
                    durationInput.setText(String.valueOf(shot.durationSec));
                    capturedImagePath = shot.imagePath;
                }
            });
        }

        findViewById(R.id.buttonSaveShot).setOnClickListener(v -> save());
        findViewById(R.id.buttonShotDone).setOnClickListener(v -> {
            Toast.makeText(this, "Marked as done when saved", Toast.LENGTH_SHORT).show();
        });
    }

    private void captureImage() {
        pendingPhotoFile = FileUtils.newImageFile(this, "shots");
        Uri photoUri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".fileprovider", pendingPhotoFile);
        takePicture.launch(photoUri);
    }

    private void save() {
        String description = text(descriptionInput);
        if (description.isEmpty()) {
            Toast.makeText(this, "Description is required", Toast.LENGTH_SHORT).show();
            return;
        }
        int duration;
        try {
            duration = Math.max(1, Integer.parseInt(text(durationInput).isEmpty() ? "5" : text(durationInput)));
        } catch (NumberFormatException e) {
            duration = 5;
        }
        final int durationSec = duration;

        if (editingShotId != null) {
            viewModel.loadShot(editingShotId, shot -> {
                if (shot == null) {
                    return;
                }
                shot.description = description;
                shot.cameraAngle = text(angleInput);
                shot.location = text(locationInput);
                shot.caption = text(captionInput);
                shot.durationSec = durationSec;
                if (capturedImagePath != null) {
                    shot.imagePath = capturedImagePath;
                }
                viewModel.update(shot);
                finish();
            });
        } else {
            Shot shot = new Shot();
            shot.projectId = projectId;
            shot.description = description;
            shot.cameraAngle = text(angleInput);
            shot.location = text(locationInput);
            shot.caption = text(captionInput);
            shot.durationSec = duration;
            shot.imagePath = capturedImagePath;
            viewModel.insert(shot);
            finish();
        }
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
