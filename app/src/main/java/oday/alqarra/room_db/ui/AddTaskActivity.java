package oday.alqarra.room_db.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Date;
import java.util.Locale;

import oday.alqarra.room_db.R;
import oday.alqarra.room_db.data.local.entity.TaskEntity;
import oday.alqarra.room_db.data.local.model.Priority;
import oday.alqarra.room_db.data.repository.TaskRepository;

public class AddTaskActivity extends AppCompatActivity {
    private TextInputLayout titleLayout;
    private TextInputLayout locationLayout;
    private TextInputEditText titleInput;
    private TextInputEditText locationInput;
    private Spinner statusSpinner;
    private Spinner prioritySpinner;
    private ImageView photoPreview;
    private TextView photoHint;
    private MaterialButton saveButton;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePicker;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        WindowInsetsHelper.apply(getWindow(), findViewById(R.id.root));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.add_task_title);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        toolbar.setNavigationContentDescription(R.string.back);
        toolbar.setNavigationOnClickListener(view -> finish());

        titleLayout = findViewById(R.id.titleLayout);
        locationLayout = findViewById(R.id.locationLayout);
        titleInput = findViewById(R.id.titleInput);
        locationInput = findViewById(R.id.locationInput);
        statusSpinner = findViewById(R.id.statusSpinner);
        prioritySpinner = findViewById(R.id.prioritySpinner);
        photoPreview = findViewById(R.id.photoPreview);
        photoHint = findViewById(R.id.photoHint);
        saveButton = findViewById(R.id.saveTaskButton);

        configureSpinner(statusSpinner, R.array.task_statuses);
        configureSpinner(prioritySpinner, R.array.task_priorities);

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                    Uri uri = result.getData().getData();
                    if (uri == null) return;
                    try {
                        int grantedFlags = result.getData().getFlags()
                                & Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        getContentResolver().takePersistableUriPermission(uri, grantedFlags);
                    } catch (SecurityException ignored) {
                        // Some document providers grant access only for the current session.
                    }
                    selectedImageUri = uri;
                    photoPreview.setImageURI(uri);
                    photoPreview.setImageTintList(null);
                    photoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    photoHint.setText(R.string.change_photo);
                });

        findViewById(R.id.choosePhotoButton).setOnClickListener(view -> openImagePicker());
        saveButton.setOnClickListener(this::saveTask);
    }

    private void configureSpinner(Spinner spinner, int optionsId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, optionsId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePicker.launch(intent);
    }

    private void saveTask(View ignored) {
        String title = valueOf(titleInput);
        String location = valueOf(locationInput);
        titleLayout.setError(null);
        locationLayout.setError(null);
        boolean valid = true;
        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.title_required));
            valid = false;
        }
        if (location.isEmpty()) {
            locationLayout.setError(getString(R.string.location_required));
            valid = false;
        }
        if (!valid) return;

        String status = statusSpinner.getSelectedItem().toString();
        Priority priority = Priority.valueOf(
                prioritySpinner.getSelectedItem().toString().toUpperCase(Locale.ROOT));
        TaskEntity task = new TaskEntity(title, location, status, priority, new Date(),
                selectedImageUri == null ? null : selectedImageUri.toString());

        saveButton.setEnabled(false);
        TaskRepository.getInstance(getApplication()).insert(task, (insertedId, error) -> {
            if (isFinishing() || isDestroyed()) return;
            saveButton.setEnabled(true);
            if (error == null && insertedId > 0) {
                Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.save_failed, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String valueOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
