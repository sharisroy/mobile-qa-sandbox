package com.haris.testapp;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.animation.ArgbEvaluator;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class FeaturesActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "test_app_channel";
    private static final int NOTIF_ID = 1001;

    private final List<String> allContacts = new ArrayList<>();
    private ArrayAdapter<String> contactsAdapter;
    private ListView lvContacts;
    private TextInputEditText etSearch;
    private ImageView ivSelectedImage;

    private ActivityResultLauncher<String[]> multiPermLauncher;
    private ActivityResultLauncher<String>   singlePermLauncher;
    private ActivityResultLauncher<Intent>   cameraLauncher;
    private ActivityResultLauncher<Intent>   galleryLauncher;

    private enum PendingAction { NONE, CAMERA, GALLERY, CONTACTS }
    private PendingAction pendingAction = PendingAction.NONE;

    private final Handler   holdHandler        = new Handler(Looper.getMainLooper());
    private final int[]     holdProgress        = {0};
    private Runnable        holdRunnable;
    private float           swipeStartX         = 0f;
    private static final int SWIPE_COLOR_START  = 0xFF3700B3;
    private static final int SWIPE_COLOR_END    = 0xFF388E3C;
    private final ArgbEvaluator argbEvaluator   = new ArgbEvaluator();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_features);

        Toolbar toolbar = findViewById(R.id.toolbar_features);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        registerLaunchers();
        createNotificationChannel();

        setupLongPressButton();
        setupSwipeArea();
        setupContactsSection();
        setupCameraButton();
        setupGalleryButton();
        setupNotificationSection();
    }

    // ── Activity result launchers ────────────────────────────────────────

    private void registerLaunchers() {
        multiPermLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean allGranted = true;
                for (Boolean v : result.values()) {
                    if (!v) { allGranted = false; break; }
                }
                PendingAction action = pendingAction;
                pendingAction = PendingAction.NONE;
                if (action == PendingAction.CONTACTS) {
                    if (allGranted) loadContacts();
                    else Toast.makeText(this, "Contacts permission denied", Toast.LENGTH_SHORT).show();
                } else if (action == PendingAction.CAMERA) {
                    if (allGranted) launchCamera();
                    else Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                } else if (action == PendingAction.GALLERY) {
                    if (allGranted) launchGallery();
                    else Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
                }
            }
        );

        singlePermLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) sendNotification();
                else Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        );

        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Toast.makeText(this, "Photo captured successfully!", Toast.LENGTH_SHORT).show();
                }
            }
        );

        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        ivSelectedImage.setImageURI(imageUri);
                        ivSelectedImage.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Image selected from gallery!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );
    }

    // ── 1. Hold button → circular progress → dialog at 100 % ────────────

    private void setupLongPressButton() {
        MaterialButton btn = findViewById(R.id.btn_long_press);
        CircularProgressIndicator ring = findViewById(R.id.progress_long_press);

        // Tick every 20 ms → 100 ticks = 2 seconds to reach 100 %
        holdRunnable = () -> {
            holdProgress[0]++;
            ring.setProgressCompat(holdProgress[0], false);
            if (holdProgress[0] >= 100) {
                new AlertDialog.Builder(this)
                    .setTitle("Hold Complete!")
                    .setMessage("You held the button for the full duration. Great job!")
                    .setPositiveButton("Got it", (d, w) -> {
                        ring.setProgressCompat(0, true);
                        holdProgress[0] = 0;
                    })
                    .show();
            } else {
                holdHandler.postDelayed(holdRunnable, 20);
            }
        };

        btn.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    holdProgress[0] = 0;
                    ring.setProgressCompat(0, false);
                    holdHandler.postDelayed(holdRunnable, 20);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    holdHandler.removeCallbacks(holdRunnable);
                    ring.setProgressCompat(0, true);
                    holdProgress[0] = 0;
                    return true;
            }
            return false;
        });
    }

    // ── 2. Swipe: icon travels left → right, message fires at 100 % ─────

    private void setupSwipeArea() {
        MaterialCardView swipeCard = findViewById(R.id.card_swipe);
        TextView swipeIcon = findViewById(R.id.tv_swipe_icon);
        boolean[] successFired = {false};

        swipeCard.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    swipeStartX = event.getX();
                    successFired[0] = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float progress = clamp((event.getX() - swipeStartX) / v.getWidth());
                    // Blend background purple → green
                    swipeCard.setCardBackgroundColor(
                        (int) argbEvaluator.evaluate(progress, SWIPE_COLOR_START, SWIPE_COLOR_END));
                    // Slide the arrow icon left → right
                    float maxTravel = v.getWidth() - swipeIcon.getWidth() - dpToPx(16);
                    swipeIcon.setTranslationX(progress * maxTravel);
                    // Fire success when icon reaches the right edge
                    if (progress >= 0.95f && !successFired[0]) {
                        successFired[0] = true;
                        Snackbar.make(swipeCard, "Swipe complete! Well done!", Snackbar.LENGTH_SHORT).show();
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    resetSwipeCard(swipeCard, swipeIcon);
                    successFired[0] = false;
                    return true;
            }
            return false;
        });
    }

    private float clamp(float value) {
        return Math.min(1f, Math.max(0f, value));
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void resetSwipeCard(MaterialCardView card, TextView icon) {
        card.setCardBackgroundColor(SWIPE_COLOR_START);
        icon.animate().translationX(0).setDuration(250).start();
    }

    // ── 3 & 4. Contacts permission + search list ─────────────────────────

    private void setupContactsSection() {
        lvContacts = findViewById(R.id.lv_contacts);
        etSearch   = findViewById(R.id.et_contact_search);
        ivSelectedImage = findViewById(R.id.iv_selected_image);

        contactsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        lvContacts.setAdapter(contactsAdapter);

        MaterialButton btnPerm = findViewById(R.id.btn_contacts_permission);
        btnPerm.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                    == PackageManager.PERMISSION_GRANTED) {
                loadContacts();
            } else {
                pendingAction = PendingAction.CONTACTS;
                multiPermLauncher.launch(new String[]{Manifest.permission.READ_CONTACTS});
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                filterContacts(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadContacts() {
        allContacts.clear();
        Cursor cursor = getContentResolver().query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME},
            null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);
                if (name != null && !allContacts.contains(name)) {
                    allContacts.add(name);
                }
            }
            cursor.close();
        }
        filterContacts(etSearch.getText() == null ? "" : etSearch.getText().toString());
        Toast.makeText(this, allContacts.size() + " contacts loaded", Toast.LENGTH_SHORT).show();
    }

    private void filterContacts(String query) {
        contactsAdapter.clear();
        if (query.isEmpty()) {
            contactsAdapter.addAll(allContacts);
        } else {
            String lower = query.toLowerCase();
            for (String contact : allContacts) {
                if (contact.toLowerCase().contains(lower)) {
                    contactsAdapter.add(contact);
                }
            }
        }
        contactsAdapter.notifyDataSetChanged();
    }

    // ── 5. Camera permission + capture photo ─────────────────────────────

    private void setupCameraButton() {
        MaterialButton btn = findViewById(R.id.btn_camera);
        btn.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                pendingAction = PendingAction.CAMERA;
                multiPermLauncher.launch(new String[]{Manifest.permission.CAMERA});
            }
        });
    }

    private void launchCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(intent);
        } else {
            Toast.makeText(this, "No camera app found on this device", Toast.LENGTH_SHORT).show();
        }
    }

    // ── 6. Pick from Gallery ─────────────────────────────────────────────

    private void setupGalleryButton() {
        MaterialButton btn = findViewById(R.id.btn_gallery);
        btn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launchGallery();
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                        == PackageManager.PERMISSION_GRANTED) {
                    launchGallery();
                } else {
                    pendingAction = PendingAction.GALLERY;
                    multiPermLauncher.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
                }
            }
        });
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    // ── 7. Push notification permission + send ───────────────────────────

    private void setupNotificationSection() {
        MaterialButton btnPerm = findViewById(R.id.btn_notification_permission);
        MaterialButton btnSend = findViewById(R.id.btn_send_notification);

        btnPerm.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Notification permission already granted!", Toast.LENGTH_SHORT).show();
                } else {
                    singlePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                }
            } else {
                Toast.makeText(this, "Notification permission auto-granted on Android 12 and below",
                    Toast.LENGTH_SHORT).show();
            }
        });

        btnSend.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Please grant notification permission first", Toast.LENGTH_SHORT).show();
            } else {
                sendNotification();
            }
        });
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "Test App Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Notifications from the Features screen");
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(channel);
    }

    private void sendNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Test App")
            .setContentText("Hello! This is a push notification from the Features screen.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true);

        NotificationManagerCompat nm = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            nm.notify(NOTIF_ID, builder.build());
            Toast.makeText(this, "Push notification sent!", Toast.LENGTH_SHORT).show();
        }
    }
}
