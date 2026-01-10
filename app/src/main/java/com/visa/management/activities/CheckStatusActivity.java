package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;
import android.view.View;
import android.widget.TextView;

public class CheckStatusActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    
    // Input Fields
    private TextInputEditText edtApplicationId, edtPassword;
    private MaterialButton btnCheckStatus, btnBack;
    
    // Status Card
    private MaterialCardView cardStatus;
    private TextView txtApplicationId, txtApplicantName, txtVisaType, txtCountry;
    private TextView txtStatus, txtSubmittedDate, txtVisaDuration, txtApprovedBy;
    private View layoutApprovalInfo;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_status);
        
        dbHelper = DatabaseHelper.getInstance(this);
        initializeViews();
        setupListeners();
    }
    
    private void initializeViews() {
        // Input Fields
        edtApplicationId = findViewById(R.id.edtApplicationId);
        edtPassword = findViewById(R.id.edtPassword);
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
        layoutApprovalInfo = findViewById(R.id.layoutApprovalInfo);
        
        // Initially hide status card
        cardStatus.setVisibility(View.GONE);
    }
    
    private void setupListeners() {
        btnCheckStatus.setOnClickListener(v -> checkStatus());
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void checkStatus() {
        String applicationId = edtApplicationId.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        
        // Validate inputs
        if (applicationId.isEmpty()) {
            edtApplicationId.setError("Application ID is required");
            edtApplicationId.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            edtPassword.setError("Password is required");
            edtPassword.requestFocus();
            return;
        }
        
        // Verify credentials
        Applicant applicant = dbHelper.verifyApplicantLogin(applicationId, password);
        
        if (applicant != null) {
            displayStatus(applicant);
        } else {
            Toast.makeText(this, "Invalid Application ID or Password", Toast.LENGTH_SHORT).show();
            cardStatus.setVisibility(View.GONE);
        }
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
                break;
            case "Approved":
                txtStatus.setTextColor(getColor(R.color.status_approved));
                layoutApprovalInfo.setVisibility(View.VISIBLE);
                txtVisaDuration.setText("Visa Duration: " + applicant.getVisaDuration());
                txtApprovedBy.setText("Approved By: " + applicant.getApprovedBy());
                break;
            case "Rejected":
                txtStatus.setTextColor(getColor(R.color.status_rejected));
                layoutApprovalInfo.setVisibility(View.GONE);
                break;
        }
    }
}
