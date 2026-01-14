package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Admin;
import com.visa.management.models.Applicant;
import com.visa.management.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    
    private RadioGroup radioGroupUserType;
    private RadioButton radioAdmin, radioApplicant;
    private LinearLayout layoutAdminOption, layoutApplicantOption;
    private TextInputLayout layoutUsername;
    private TextInputEditText edtUsername, edtPassword;
    private MaterialButton btnLogin;
    private TextView txtForgotPassword;
    private FirebaseHelper firebaseHelper;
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
        
        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = SessionManager.getInstance(this);
        
        initializeViews();
        setupListeners();
        updateUIForUserType(true);
    }
    
    private void initializeViews() {
        radioGroupUserType = findViewById(R.id.radioGroupUserType);
        radioAdmin = findViewById(R.id.radioAdmin);
        radioApplicant = findViewById(R.id.radioApplicant);
        layoutAdminOption = findViewById(R.id.layoutAdminOption);
        layoutApplicantOption = findViewById(R.id.layoutApplicantOption);
        layoutUsername = findViewById(R.id.layoutUsername);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);
    }
    
    private void setupListeners() {
        // Ensure only one radio button is selected at a time
        radioAdmin.setOnClickListener(v -> {
            radioAdmin.setChecked(true);
            radioApplicant.setChecked(false);
            updateUIForUserType(true);
        });
        
        radioApplicant.setOnClickListener(v -> {
            radioApplicant.setChecked(true);
            radioAdmin.setChecked(false);
            updateUIForUserType(false);
        });
        
        // Click on entire admin card area
        layoutAdminOption.setOnClickListener(v -> {
            radioAdmin.setChecked(true);
            radioApplicant.setChecked(false);
            updateUIForUserType(true);
        });
        
        // Click on entire applicant card area
        layoutApplicantOption.setOnClickListener(v -> {
            radioApplicant.setChecked(true);
            radioAdmin.setChecked(false);
            updateUIForUserType(false);
        });
        
        btnLogin.setOnClickListener(v -> handleLogin());
        
        txtForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
    
    private void updateUIForUserType(boolean isAdmin) {
        isAdminLogin = isAdmin;
        if (isAdmin) {
            layoutUsername.setHint(getString(R.string.hint_username));
            txtForgotPassword.setVisibility(View.GONE);
        } else {
            layoutUsername.setHint(getString(R.string.hint_application_id));
            txtForgotPassword.setVisibility(View.VISIBLE);
        }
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
        firebaseHelper.verifyAdminLogin(username, password, new FirebaseHelper.OnAdminLoginListener() {
            @Override
            public void onSuccess(Admin admin) {
                sessionManager.createAdminSession(admin.getUsername(), admin.getCountry());
                Toast.makeText(LoginActivity.this, "Welcome, " + admin.getUsername(), Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(LoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loginAsApplicant(String applicationId, String password) {
        firebaseHelper.verifyApplicantLogin(applicationId, password, new FirebaseHelper.OnApplicantLoginListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                sessionManager.createApplicantSession(applicant.getApplicationId(), 
                                                     applicant.getFullName());
                Toast.makeText(LoginActivity.this, "Welcome, " + applicant.getFullName(), Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(LoginActivity.this, ApplicantDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
