package com.example.almostfree;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.almostfree.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class AddProductActivity extends AppCompatActivity {
    private String Tag = this.getClass().getSimpleName();
    private ImageView productImageView;
    private Button selectImageButton, publishButton, cancelButton;
    private EditText titleInput, priceInput, locationInput, descriptionInput;
    private Spinner categorySpinner;
    private RadioGroup conditionRadioGroup;
    private CheckBox fastDeliveryCheckbox;
    private ProgressBar uploadProgressBar;
    private Toolbar toolbar;

    private Uri imageUri;
    private String existingImageUrl = "";
    private Product editingProduct;

    private FirebaseAuth auth;
    private DatabaseReference productsRef;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        auth = FirebaseAuth.getInstance();
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "יש להתחבר כדי לפרסם מוצר", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        toolbar = findViewById(R.id.addProductToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("פרסום מוצר חדש");
        }
        toolbar.setNavigationOnClickListener(v -> handleCancel());

        productImageView = findViewById(R.id.productImageView);
        selectImageButton = findViewById(R.id.selectImageButton);
        publishButton = findViewById(R.id.publishButton);
        cancelButton = findViewById(R.id.cancelButton);
        titleInput = findViewById(R.id.titleInput);
        priceInput = findViewById(R.id.priceInput);
        locationInput = findViewById(R.id.locationInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        conditionRadioGroup = findViewById(R.id.conditionRadioGroup);
        fastDeliveryCheckbox = findViewById(R.id.fastDeliveryCheckbox);
        uploadProgressBar = findViewById(R.id.uploadProgressBar);

        setupCategorySpinner();

        // Check if editing
        if (getIntent().hasExtra("product")) {
            editingProduct = (Product) getIntent().getSerializableExtra("product");
            if (editingProduct != null) {
                titleInput.setText(editingProduct.getTitle());
                priceInput.setText(String.valueOf(editingProduct.getPrice()));
                locationInput.setText(editingProduct.getLocation());
                descriptionInput.setText(editingProduct.getDescription());
                existingImageUrl = editingProduct.getImageUrl();

                if (editingProduct.getCondition() != null) {
                    if (editingProduct.getCondition().equals("כמו חדש")) {
                        conditionRadioGroup.check(R.id.radioLikeNew);
                    } else if (editingProduct.getCondition().equals("משומש")) {
                        conditionRadioGroup.check(R.id.radioUsed);
                    } else {
                        conditionRadioGroup.check(R.id.radioNew);
                    }
                }
                fastDeliveryCheckbox.setChecked(editingProduct.isFastDelivery());

                if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                    Glide.with(this).load(existingImageUrl).centerCrop().into(productImageView);
                }
                publishButton.setText("עדכן מוצר");
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("עריכת מוצר");
                }
            }
        }

        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                imageUri = uri;
                Glide.with(this).load(imageUri).centerCrop().into(productImageView);
            }
        });

        selectImageButton.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        publishButton.setOnClickListener(v -> saveProduct());

        cancelButton.setOnClickListener(v -> handleCancel());
    }

    private void handleCancel() {
        if (editingProduct != null) {
            new AlertDialog.Builder(this)
                    .setTitle("ביטול עריכה")
                    .setMessage("האם אתה בטוח שברצונך לצאת מבלי לשמור את השינויים?")
                    .setPositiveButton("צא", (dialog, which) -> finish())
                    .setNegativeButton("המשך עריכה", null)
                    .show();
        } else {
            finish();
        }
    }

    private void setupCategorySpinner() {
        String[] categories = {"אלקטרוניקה", "אופנה וביגוד", "ריהוט ובית", "ספורט ופנאי", "אחר"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        if (editingProduct != null && editingProduct.getCategory() != null) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(editingProduct.getCategory())) {
                    categorySpinner.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveProduct() {
        String title = titleInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();

        String condition = "חדש";
        int selectedId = conditionRadioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.radioLikeNew) condition = "כמו חדש";
        else if (selectedId == R.id.radioUsed) condition = "משומש";

        boolean fastDelivery = fastDeliveryCheckbox.isChecked();

        if (TextUtils.isEmpty(title)) {
            titleInput.setError("נא להזין כותרת מוצר");
            return;
        }

        if (TextUtils.isEmpty(priceStr)) {
            priceInput.setError("נא להזין מחיר");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            priceInput.setError("מחיר לא תקין");
            return;
        }

        if (TextUtils.isEmpty(location)) {
            locationInput.setError("נא להזין מיקום");
            return;
        }

        if (TextUtils.isEmpty(description)) {
            descriptionInput.setError("נא להזין תיאור מוצר");
            return;
        }

        String finalCondition = condition;
        if (editingProduct != null) {
            new AlertDialog.Builder(this)
                    .setTitle("שמירת שינויים")
                    .setMessage("האם אתה בטוח שברצונך לשמור את השינויים שביצעת?")
                    .setPositiveButton("שמור שינויים", (dialog, which) -> uploadAndSaveProduct(title, price, category, location, description, finalCondition, fastDelivery))
                    .setNegativeButton("ביטול", null)
                    .show();
        } else {
            uploadAndSaveProduct(title, price, category, location, description, finalCondition, fastDelivery);
        }
    }

    private void uploadAndSaveProduct(String title, double price, String category, String location, String description, String finalCondition, boolean fastDelivery) {
        publishButton.setEnabled(false);
        uploadProgressBar.setVisibility(View.VISIBLE);

        // Process image in background thread with optimized size/quality for instant upload
        new Thread(() -> {
            String finalImageUrl = existingImageUrl != null ? existingImageUrl : "";

            if (imageUri != null) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    if (bitmap != null) {
                        int maxDim = 300;
                        if (bitmap.getWidth() > maxDim || bitmap.getHeight() > maxDim) {
                            float ratio = (float) bitmap.getWidth() / bitmap.getHeight();
                            int width = maxDim;
                            int height = maxDim;
                            if (ratio > 1) {
                                height = (int) (maxDim / ratio);
                            } else {
                                width = (int) (maxDim * ratio);
                            }
                            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
                        }

                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
                        byte[] bytes = baos.toByteArray();
                        finalImageUrl = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT);
                    }
                } catch (Exception e) {
                    Log.e(Tag,"Error while add image url:" + e.getMessage());
                }
            }

            String imgUrlFinal = finalImageUrl;
            runOnUiThread(() -> storeProductInRealtimeDb(title, price, category, location, description, imgUrlFinal, finalCondition, fastDelivery));
        }).start();
    }

    private void storeProductInRealtimeDb(String title, double price, String category, String location, String description, String imageUrl, String condition, boolean fastDelivery) {
        String sellerId = auth.getCurrentUser().getUid();
        String sellerName = auth.getCurrentUser().getDisplayName() != null ? auth.getCurrentUser().getDisplayName() : "משתמש";

        String productId = editingProduct != null && editingProduct.getId() != null
                ? editingProduct.getId()
                : productsRef.push().getKey();

        if (productId == null) {
            uploadProgressBar.setVisibility(View.GONE);
            publishButton.setEnabled(true);
            Toast.makeText(this, "שגיאה ביצירת מזהה מוצר", Toast.LENGTH_SHORT).show();
            return;
        }

        long createdAt = editingProduct != null ? editingProduct.getCreatedAt() : System.currentTimeMillis();

        Product product = new Product(
                productId, title, description, price, category, imageUrl,
                sellerId, sellerName, location, createdAt, "active", condition, fastDelivery
        );

        productsRef.child(productId).setValue(product)
                .addOnSuccessListener(aVoid -> {
                    uploadProgressBar.setVisibility(View.GONE);
                    publishButton.setEnabled(true);
                    Toast.makeText(this, editingProduct != null ? "המוצר עודכן בהצלחה!" : "המוצר פורסם בהצלחה!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    uploadProgressBar.setVisibility(View.GONE);
                    publishButton.setEnabled(true);
                    Toast.makeText(this, "שגיאה בשמירת מוצר: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
