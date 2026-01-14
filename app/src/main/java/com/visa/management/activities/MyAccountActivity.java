package com.visa.management.activities;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Admin;
import com.visa.management.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MyAccountActivity extends AppCompatActivity {
    
    private ImageView imgProfile;
    private TextInputEditText edtNickname, edtCurrentPassword, edtNewPassword, edtConfirmPassword;
    private MaterialButton btnUploadPhoto, btnSaveProfile, btnChangePassword;
    
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private ActivityResultLauncher<String> pickImage;
    
    private Uri profileImageUri;
    private String profileImageBase64;
    private String adminUsername;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Account");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = SessionManager.getInstance(this);
        adminUsername = sessionManager.getUsername();
        
        setupImagePicker();
        initializeViews();
        loadAdminProfile();
    }
    
    private void setupImagePicker() {
        pickImage = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                profileImageUri = uri;
                profileImageBase64 = convertUriToBase64(uri);
                if (profileImageBase64 != null) {
                    imgProfile.setImageURI(uri);
                    Toast.makeText(this, "Image selected. Click 'Save Profile' to update", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void initializeViews() {
        imgProfile = findViewById(R.id.imgProfile);
        edtNickname = findViewById(R.id.edtNickname);
        edtCurrentPassword = findViewById(R.id.edtCurrentPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        
        btnUploadPhoto.setOnClickListener(v -> pickImage.launch("image/*"));
        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnChangePassword.setOnClickListener(v -> changePassword());
    }
    
    private void loadAdminProfile() {
        firebaseHelper.getAdminByUsername(adminUsername, new FirebaseHelper.OnAdminLoadListener() {
            @Override
            public void onSuccess(Admin admin) {
                if (admin.getNickname() != null) {
                    edtNickname.setText(admin.getNickname());
                }
                if (admin.getProfilePicUrl() != null) {
                    String profilePic = admin.getProfilePicUrl();
                    // Check if Base64 or URL
                    if (profilePic.startsWith("http://") || profilePic.startsWith("https://")) {
                        // Old URL format
                        Glide.with(MyAccountActivity.this)
                            .load(profilePic)
                            .placeholder(R.drawable.ic_admin)
                            .circleCrop()
                            .into(imgProfile);
                    } else {
                        // Base64 format
                        try {
                            byte[] decodedBytes = Base64.decode(profilePic, Base64.DEFAULT);
                            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                            imgProfile.setImageBitmap(bitmap);
                        } catch (Exception e) {
                            Log.e("MyAccount", "Error decoding profile image: " + e.getMessage());
                            imgProfile.setImageResource(R.drawable.ic_admin);
                        }
                    }
                    profileImageBase64 = profilePic;
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(MyAccountActivity.this, "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void saveProfile() {
        String nickname = edtNickname.getText().toString().trim();
        
        if (nickname.isEmpty()) {
            Toast.makeText(this, "Please enter a nickname", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Use new Base64 image if selected, otherwise keep existing
        String profilePicData = profileImageBase64;
        
        updateProfile(nickname, profilePicData);
    }
    
    private void updateProfile(String nickname, String profilePicData) {
        firebaseHelper.updateAdminProfile(adminUsername, nickname, profilePicData, 
            new FirebaseHelper.OnUpdateListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(MyAccountActivity.this, 
                        "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    profileImageUri = null; // Reset after successful update
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(MyAccountActivity.this, 
                        "Failed to update profile: " + error, Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private void changePassword() {
        String currentPassword = edtCurrentPassword.getText().toString().trim();
        String newPassword = edtNewPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();
        
        if (currentPassword.isEmpty()) {
            edtCurrentPassword.setError("Current password is required");
            edtCurrentPassword.requestFocus();
            return;
        }
        
        if (newPassword.isEmpty()) {
            edtNewPassword.setError("New password is required");
            edtNewPassword.requestFocus();
            return;
        }
        
        if (newPassword.length() < 6) {
            edtNewPassword.setError("Password must be at least 6 characters");
            edtNewPassword.requestFocus();
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            edtConfirmPassword.requestFocus();
            return;
        }
        
        // Verify current password first
        firebaseHelper.verifyAdminLogin(adminUsername, currentPassword, 
            new FirebaseHelper.OnAdminLoginListener() {
                @Override
                public void onSuccess(Admin admin) {
                    // Current password is correct, update to new password
                    firebaseHelper.updateAdminPassword(adminUsername, newPassword, 
                        new FirebaseHelper.OnUpdateListener() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(MyAccountActivity.this, 
                                    "Password changed successfully!", Toast.LENGTH_LONG).show();
                                edtCurrentPassword.setText("");
                                edtNewPassword.setText("");
                                edtConfirmPassword.setText("");
                            }
                            
                            @Override
                            public void onFailure(String error) {
                                Toast.makeText(MyAccountActivity.this, 
                                    "Failed to change password: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
                }
                
                @Override
                public void onFailure(String error) {
                    edtCurrentPassword.setError("Current password is incorrect");
                    edtCurrentPassword.requestFocus();
                }
            });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    
    private String convertUriToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Log.e("MyAccount", "Failed to open input stream for URI: " + uri);
                return null;
            }
            
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            
            byte[] bytes = byteArrayOutputStream.toByteArray();
            inputStream.close();
            
            // Check file size (limit to 2MB for profile pics)
            if (bytes.length > 2 * 1024 * 1024) {
                Toast.makeText(this, "Image too large. Maximum 2MB allowed.", Toast.LENGTH_LONG).show();
                return null;
            }
            
            String base64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
            Log.d("MyAccount", "Converted image to Base64, size: " + bytes.length + " bytes");
            return base64;
            
        } catch (Exception e) {
            Log.e("MyAccount", "Error converting URI to Base64: " + e.getMessage(), e);
            Toast.makeText(this, "Error reading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }
}
