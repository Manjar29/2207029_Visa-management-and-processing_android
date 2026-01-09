package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Admin;
import com.visa.management.models.Applicant;
import com.visa.management.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    
    private RadioGroup radioGroupUserType;
    private TextInputLayout layoutUsername;
    private TextInputEditText edtUsername, edtPassword;
    private MaterialButton btnLogin;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private boolean isAdminLogin = true;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.login_title));
        }
        
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = SessionManager.getInstance(this);
        
        initializeViews();
        setupListeners();
    }
    
    private void initializeViews() {
        radioGroupUserType = findViewById(R.id.radioGroupUserType);
        layoutUsername = findViewById(R.id.layoutUsername);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
    }
    
    private void setupListeners() {
        radioGroupUserType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioAdmin) {
                layoutUsername.setHint(getString(R.string.hint_username));
                isAdminLogin = true;
            } else {
                layoutUsername.setHint(getString(R.string.hint_application_id));
                isAdminLogin = false;
            }
        });
        
        btnLogin.setOnClickListener(v -> handleLogin());
    }
    
    private void handleLogin() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (isAdminLogin) {
            loginAsAdmin(username, password);
        } else {
            loginAsApplicant(username, password);
        }
    }
    
    private void loginAsAdmin(String username, String password) {
        Admin admin = dbHelper.verifyAdminLogin(username, password);
        
        if (admin != null) {
            sessionManager.createAdminSession(admin.getUsername(), admin.getCountry());
            Toast.makeText(this, "Welcome, " + admin.getUsername(), Toast.LENGTH_SHORT).show();
            
            Intent intent = new Intent(this, AdminDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loginAsApplicant(String applicationId, String password) {
        Applicant applicant = dbHelper.verifyApplicantLogin(applicationId, password);
        
        if (applicant != null) {
            sessionManager.createApplicantSession(applicant.getApplicationId(), 
                                                 applicant.getFullName());
            Toast.makeText(this, "Welcome, " + applicant.getFullName(), Toast.LENGTH_SHORT).show();
            
            Intent intent = new Intent(this, ApplicantDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid Application ID or password", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
