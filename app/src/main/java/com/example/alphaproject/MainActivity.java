package com.example.alphaproject;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.Blob;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

public class MainActivity extends AppCompatActivity {
    private static final int MAX_PHOTO_BYTES = 800 * 1024;
    private TextView status;
    private ImageView photo;
    private Button takePhoto;
    private Button download;

    private final ActivityResultLauncher<Void> camera = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), this::savePhoto);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int margin = (int) (20 * getResources().getDisplayMetrics().density);
            view.setPadding(bars.left + margin, bars.top + margin,
                    bars.right + margin, bars.bottom + margin);
            return insets;
        });
        status = findViewById(R.id.photo_status);
        photo = findViewById(R.id.profile_photo);
        takePhoto = findViewById(R.id.take_photo);
        download = findViewById(R.id.download_photo);

        takePhoto.setOnClickListener(v -> {
            try {
                camera.launch(null);
            } catch (ActivityNotFoundException e) {
                status.setText(R.string.no_camera);
            }
        });
        download.setOnClickListener(v -> downloadPhoto());
        ScreenMenu.bind(this, MainActivity.class);
        if (!hasFirebase()) status.setText(R.string.missing_firebase);
    }

    private boolean hasFirebase() {
        return !FirebaseApp.getApps(this).isEmpty();
    }

    private Task<DocumentReference> photoDocument() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) return Tasks.forResult(photoDocumentFor(user.getUid()));
        return auth.signInAnonymously().continueWith(task -> {
            FirebaseUser signedIn = task.getResult().getUser();
            if (signedIn == null) throw new IllegalStateException("Firebase sign-in returned no user");
            return photoDocumentFor(signedIn.getUid());
        });
    }

    private DocumentReference photoDocumentFor(String uid) {
        return FirebaseFirestore.getInstance()
                .collection("alphaProfilePhotos").document(uid);
    }

    private void savePhoto(Bitmap bitmap) {
        if (bitmap == null) {
            status.setText(R.string.photo_cancelled);
            return;
        }
        if (!hasFirebase()) {
            status.setText(R.string.missing_firebase);
            return;
        }

        // The external camera returns a small preview suitable for the profile photo demo.
        setBusy(true, R.string.saving_photo);
        CompletableFuture.supplyAsync(() -> encodePhoto(bitmap))
                .whenComplete((bytes, error) -> runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (bytes == null || error != null) {
                        setBusy(false, R.string.photo_encode_failed);
                        return;
                    }
                    uploadPhoto(bytes);
                }));
    }

    private byte[] encodePhoto(Bitmap bitmap) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
                || output.size() == 0 || output.size() > MAX_PHOTO_BYTES) {
            return null;
        }
        return output.toByteArray();
    }

    private void uploadPhoto(byte[] bytes) {
        Blob photoBytes = Blob.fromBytes(bytes);
        photoDocument()
                .onSuccessTask(ref -> ref.set(Collections.singletonMap("jpeg", photoBytes)))
                .addOnSuccessListener(ignored -> setBusy(false, R.string.photo_saved))
                .addOnFailureListener(error -> setBusy(false, R.string.photo_save_failed));
    }

    private void downloadPhoto() {
        if (!hasFirebase()) {
            status.setText(R.string.missing_firebase);
            return;
        }
        photo.setImageDrawable(null);
        setBusy(true, R.string.downloading_photo);
        photoDocument().onSuccessTask(ref -> ref.get(Source.SERVER))
                .addOnSuccessListener(snapshot -> {
                    if (isDestroyed()) return;
                    Blob imageData = snapshot.getBlob("jpeg");
                    if (imageData == null) {
                        setBusy(false, R.string.no_saved_photo);
                        return;
                    }
                    byte[] bytes = imageData.toBytes();
                    Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (bitmap == null) {
                        setBusy(false, R.string.photo_download_failed);
                        return;
                    }
                    photo.setImageBitmap(bitmap);
                    setBusy(false, R.string.photo_downloaded);
                })
                .addOnFailureListener(error -> setBusy(false, R.string.photo_download_failed));
    }

    private void setBusy(boolean busy, int statusText) {
        if (isDestroyed()) return;
        takePhoto.setEnabled(!busy);
        download.setEnabled(!busy);
        status.setText(statusText);
    }
}
