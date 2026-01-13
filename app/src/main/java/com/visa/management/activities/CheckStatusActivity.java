package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import android.view.View;
import android.widget.TextView;

public class CheckStatusActivity extends AppCompatActivity {
    
    private FirebaseHelper firebaseHelper;
    
    // Input Fields
    private TextInputEditText edtApplicationId;
    private MaterialButton btnCheckStatus, btnBack;
    
    // Status Card
    private MaterialCardView cardStatus;
    private TextView txtApplicationId, txtApplicantName, txtVisaType, txtCountry;
    private TextView txtStatus, txtSubmittedDate, txtVisaDuration, txtApprovedBy;
    private TextView txtRejectionReason, txtRejectedBy, txtBanUntil;
    private View layoutApprovalInfo, layoutRejectionInfo;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_status);
        
        firebaseHelper = FirebaseHelper.getInstance();
        initializeViews();
        setupListeners();
    }
    
    private void initializeViews() {
        // Input Fields
        edtApplicationId = findViewById(R.id.edtApplicationId);
        btnCheckStatus = findViewById(R.id.btnCheckStatus);
        btnBack = findViewById(R.id.btnBack);
        
        // Status Card
        cardStatus = findViewById(R.id.cardStatus);
        txtApplicationId = findViewById(R.id.txtApplicationId);
        txtApplicantName = findViewById(R.id.txtApplicantName);
        txtVisaType = findViewById(R.id.txtVisaType);
        txtCountry = findViewById(R.id.txtCountry);
        txtStatus = findViewById(R.id.txtStatus);
        txtSubmittedDate = findViewById(R.id.txtSubmittedDate);
        txtVisaDuration = findViewById(R.id.txtVisaDuration);
        txtApprovedBy = findViewById(R.id.txtApprovedBy);
        txtRejectionReason = findViewById(R.id.txtRejectionReason);
        txtRejectedBy = findViewById(R.id.txtRejectedBy);
        txtBanUntil = findViewById(R.id.txtBanUntil);
        layoutApprovalInfo = findViewById(R.id.layoutApprovalInfo);
        layoutRejectionInfo = findViewById(R.id.layoutRejectionInfo);
        
        // Initially hide status card
        cardStatus.setVisibility(View.GONE);
    }
    
    private void setupListeners() {
        btnCheckStatus.setOnClickListener(v -> checkStatus());
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void checkStatus() {
        String applicationId = edtApplicationId.getText().toString().trim();
        
        // Validate inputs
        if (applicationId.isEmpty()) {
            edtApplicationId.setError("Application ID is required");
            edtApplicationId.requestFocus();
            return;
        }
        
        // Check status without password
        firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                displayStatus(applicant);
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(CheckStatusActivity.this, "Application ID not found", Toast.LENGTH_SHORT).show();
                cardStatus.setVisibility(View.GONE);
            }
        });
    }
    
    private void displayStatus(Applicant applicant) {
        // Show status card
        cardStatus.setVisibility(View.VISIBLE);
        
        // Set basic information
        txtApplicationId.setText("Application ID: " + applicant.getApplicationId());
        txtApplicantName.setText(applicant.getFullName());
        txtVisaType.setText(applicant.getVisaType());
        txtCountry.setText(applicant.getCountry());
        txtSubmittedDate.setText("Submitted: " + applicant.getCreatedAt());
        
        // Set status with color
        String status = applicant.getStatus();
        txtStatus.setText(status);
        
        switch (status) {
            case "Processing":
                txtStatus.setTextColor(getColor(R.color.status_processing));
                layoutApprovalInfo.setVisibility(View.GONE);
                layoutRejectionInfo.setVisibility(View.GONE);
                break;
            case "Approved":
                txtStatus.setTextColor(getColor(R.color.status_approved));
                layoutApprovalInfo.setVisibility(View.VISIBLE);
                layoutRejectionInfo.setVisibility(View.GONE);
                txtVisaDuration.setText("Visa Duration: " + applicant.getVisaDuration());
                txtApprovedBy.setText("Approved By: " + applicant.getApprovedBy());
                break;
            case "Rejected":
                txtStatus.setTextColor(getColor(R.color.status_rejected));
                layoutApprovalInfo.setVisibility(View.GONE);
                layoutRejectionInfo.setVisibility(View.VISIBLE);
                
                // Show rejection details
                if (applicant.getRejectionReason() != null && !applicant.getRejectionReason().isEmpty()) {
                    txtRejectionReason.setText("Reason: " + applicant.getRejectionReason());
                }
                
                if (applicant.getRejectedBy() != null && !applicant.getRejectedBy().isEmpty()) {
                    txtRejectedBy.setText("Rejected By: " + applicant.getRejectedBy());
                }
                
                // Show ban information if exists
                if (applicant.getBannedUntil() != null && !applicant.getBannedUntil().isEmpty()) {
                    txtBanUntil.setVisibility(View.VISIBLE);
                    if (applicant.getBannedUntil().equals("Permanent")) {
                        txtBanUntil.setText("⚠ PERMANENTLY BANNED from applying");
                    } else {
                        txtBanUntil.setText("⚠ Banned Until: " + applicant.getBannedUntil());
                    }
                } else {
                    txtBanUntil.setVisibility(View.GONE);
                }
                break;
        }
    }
}
