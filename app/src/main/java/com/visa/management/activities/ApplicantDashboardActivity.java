package com.visa.management.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.utils.SessionManager;

public class ApplicantDashboardActivity extends AppCompatActivity {
    
    private TextView txtWelcome, txtApplicationId, txtStatus, txtVisaType, txtCountry;
    private TextView txtName, txtNationality, txtEmail, txtPhone, txtSubmissionDate;
    private TextView txtVisaDuration, txtApprovedBy, txtApprovalDate;
    private android.view.View layoutApprovalDetails;
    private MaterialButton btnRefresh, btnLogout;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String applicationId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicant_dashboard);
        
        dbHelper = DatabaseHelper.getInstance(this);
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
        layoutApprovalDetails = findViewById(R.id.layoutApprovalDetails);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnLogout = findViewById(R.id.btnLogout);
        
        txtWelcome.setText("Welcome, " + sessionManager.getApplicantName());
        
        btnRefresh.setOnClickListener(v -> {
            loadApplicationDetails();
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show();
        });
        
        btnLogout.setOnClickListener(v -> logout());
    }
    
    private void loadApplicationDetails() {
        Applicant applicant = dbHelper.getApplicantByApplicationId(applicationId);
        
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
            
            // Show approval details if approved
            if (applicant.getStatus().equals("Approved") && applicant.getVisaDuration() != null) {
                layoutApprovalDetails.setVisibility(android.view.View.VISIBLE);
                txtVisaDuration.setText(applicant.getVisaDuration());
                txtApprovedBy.setText(applicant.getApprovedBy() != null ? applicant.getApprovedBy() : "N/A");
                txtApprovalDate.setText(applicant.getApprovalDate() != null ? applicant.getApprovalDate() : "N/A");
            } else {
                layoutApprovalDetails.setVisibility(android.view.View.GONE);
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
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
