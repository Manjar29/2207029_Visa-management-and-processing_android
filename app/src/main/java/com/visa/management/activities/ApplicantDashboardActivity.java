package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.utils.SessionManager;

public class ApplicantDashboardActivity extends AppCompatActivity {
    
    private TextView txtWelcome, txtApplicationId, txtStatus, txtVisaType, txtCountry;
    private TextView txtName, txtNationality, txtEmail, txtPhone, txtSubmissionDate;
    private TextView txtVisaDuration, txtApprovedBy, txtApprovalDate;
    private TextView txtRejectionReason, txtRejectedBy, txtBanInfo;
    private android.view.View layoutApprovalDetails, layoutRejectionDetails;
    private MaterialButton btnRefresh, btnLogout, btnMessages, btnNotices;
    
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private String applicationId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicant_dashboard);
        
        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = SessionManager.getInstance(this);
        
        if (!sessionManager.isApplicantLoggedIn()) {
            finish();
            return;
        }
        
        applicationId = sessionManager.getApplicationId();
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Application");
        }
        
        initializeViews();
        loadApplicationDetails();
    }
    
    private void initializeViews() {
        txtWelcome = findViewById(R.id.txtWelcome);
        txtApplicationId = findViewById(R.id.txtApplicationId);
        txtStatus = findViewById(R.id.txtStatus);
        txtVisaType = findViewById(R.id.txtVisaType);
        txtCountry = findViewById(R.id.txtCountry);
        txtName = findViewById(R.id.txtName);
        txtNationality = findViewById(R.id.txtNationality);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtSubmissionDate = findViewById(R.id.txtSubmissionDate);
        txtVisaDuration = findViewById(R.id.txtVisaDuration);
        txtApprovedBy = findViewById(R.id.txtApprovedBy);
        txtApprovalDate = findViewById(R.id.txtApprovalDate);
        txtRejectionReason = findViewById(R.id.txtRejectionReason);
        txtRejectedBy = findViewById(R.id.txtRejectedBy);
        txtBanInfo = findViewById(R.id.txtBanInfo);
        layoutApprovalDetails = findViewById(R.id.layoutApprovalDetails);
        layoutRejectionDetails = findViewById(R.id.layoutRejectionDetails);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnLogout = findViewById(R.id.btnLogout);
        btnMessages = findViewById(R.id.btnMessages);
        btnNotices = findViewById(R.id.btnNotices);
        
        txtWelcome.setText("Welcome, " + sessionManager.getApplicantName());
        
        btnRefresh.setOnClickListener(v -> {
            loadApplicationDetails();
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show();
        });
        
        btnLogout.setOnClickListener(v -> logout());
        
        btnMessages.setOnClickListener(v -> openMessages());
        
        btnNotices.setOnClickListener(v -> openNotices());
    }
    
    private void loadApplicationDetails() {
        firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                updateUI(applicant);
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ApplicantDashboardActivity.this, "Failed to load application: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    
    private void updateUI(Applicant applicant) {
        if (applicant != null) {
            txtApplicationId.setText(applicant.getApplicationId());
            txtStatus.setText(applicant.getStatus());
            txtVisaType.setText(applicant.getVisaType());
            txtCountry.setText(applicant.getCountry());
            txtName.setText(applicant.getFullName());
            txtNationality.setText(applicant.getNationality());
            txtEmail.setText(applicant.getEmail());
            txtPhone.setText(applicant.getPhone());
            txtSubmissionDate.setText(applicant.getCreatedAt());
            
            // Set status color
            int statusColor;
            switch (applicant.getStatus()) {
                case "Processing":
                    statusColor = getColor(R.color.status_processing);
                    break;
                case "Approved":
                    statusColor = getColor(R.color.status_approved);
                    break;
                case "Rejected":
                    statusColor = getColor(R.color.status_rejected);
                    break;
                default:
                    statusColor = getColor(R.color.text_secondary);
            }
            txtStatus.setTextColor(statusColor);
            
            // Show/hide approval or rejection details based on status
            if (applicant.getStatus().equals("Approved")) {
                layoutApprovalDetails.setVisibility(android.view.View.VISIBLE);
                layoutRejectionDetails.setVisibility(android.view.View.GONE);
                txtBanInfo.setVisibility(android.view.View.GONE);
                txtVisaDuration.setText(applicant.getVisaDuration());
                txtApprovedBy.setText(applicant.getApprovedBy() != null ? applicant.getApprovedBy() : "N/A");
                txtApprovalDate.setText(applicant.getApprovalDate() != null ? applicant.getApprovalDate() : "N/A");
            } else if (applicant.getStatus().equals("Rejected")) {
                layoutApprovalDetails.setVisibility(android.view.View.GONE);
                layoutRejectionDetails.setVisibility(android.view.View.VISIBLE);
                txtRejectionReason.setText(applicant.getRejectionReason() != null ? applicant.getRejectionReason() : "No reason provided");
                txtRejectedBy.setText(applicant.getRejectedBy() != null ? applicant.getRejectedBy() : "N/A");
                if (applicant.getBannedUntil() != null && !applicant.getBannedUntil().isEmpty()) {
                    txtBanInfo.setVisibility(android.view.View.VISIBLE);
                    if ("Permanent".equalsIgnoreCase(applicant.getBannedUntil())) {
                        txtBanInfo.setText("Warning: You are permanently banned from applying.");
                    } else {
                        txtBanInfo.setText("Warning: You are banned until: " + applicant.getBannedUntil());
                    }
                } else {
                    txtBanInfo.setVisibility(android.view.View.GONE);
                }
            } else {
                layoutApprovalDetails.setVisibility(android.view.View.GONE);
                layoutRejectionDetails.setVisibility(android.view.View.GONE);
                txtBanInfo.setVisibility(android.view.View.GONE);
            }
        } else {
            Toast.makeText(this, "Application not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_refresh) {
            loadApplicationDetails();
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void logout() {
        new AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                sessionManager.clearSession();
                Intent intent = new Intent(ApplicantDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void openMessages() {
        Intent intent = new Intent(this, MessagesActivity.class);
        intent.putExtra("applicationId", applicationId);
        startActivity(intent);
    }
    
    private void openNotices() {
        firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                if (applicant != null) {
                    Intent intent = new Intent(ApplicantDashboardActivity.this, NoticesActivity.class);
                    intent.putExtra("country", applicant.getCountry());
                    startActivity(intent);
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ApplicantDashboardActivity.this, "Failed to load application details", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
