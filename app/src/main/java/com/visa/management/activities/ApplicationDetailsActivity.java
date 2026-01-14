package com.visa.management.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import java.util.List;
import java.util.Map;

public class ApplicationDetailsActivity extends AppCompatActivity {
    
    private TextView txtApplicationId, txtStatus, txtFullName, txtNationalId, txtPassport;
    private TextView txtNationality, txtEmail, txtPhone, txtAddress;
    private TextView txtVisaType, txtCountry, txtSubmittedDate, txtTravelHistory;
    private LinearLayout layoutVisaDetails, layoutActions;
    
    // Document views
    private MaterialCardView cardPassportDoc, cardPhoto, cardOtherDoc;
    private ImageView imgPassportDoc, imgPhoto, imgOtherDoc;
    private TextView txtNoDocuments;
    
    private MaterialButton btnApprove, btnReject;
    
    private FirebaseHelper firebaseHelper;
    private FirebaseFirestore db;
    private String applicationId;
    private Applicant currentApplicant;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_details);
        
        applicationId = getIntent().getStringExtra("applicationId");
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Application Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        firebaseHelper = FirebaseHelper.getInstance();
        db = FirebaseFirestore.getInstance();
        initializeViews();
        loadApplicationDetails();
    }
    
    private void initializeViews() {
        // Header
        txtApplicationId = findViewById(R.id.txtApplicationId);
        txtStatus = findViewById(R.id.txtStatus);
        
        // Personal info
        txtFullName = findViewById(R.id.txtFullName);
        txtNationalId = findViewById(R.id.txtNationalId);
        txtPassport = findViewById(R.id.txtPassport);
        txtNationality = findViewById(R.id.txtNationality);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtAddress = findViewById(R.id.txtAddress);
        
        // Visa info
        txtVisaType = findViewById(R.id.txtVisaType);
        txtCountry = findViewById(R.id.txtCountry);
        txtSubmittedDate = findViewById(R.id.txtSubmittedDate);
        layoutVisaDetails = findViewById(R.id.layoutVisaDetails);
        
        // Travel history
        txtTravelHistory = findViewById(R.id.txtTravelHistory);
        
        // Documents
        cardPassportDoc = findViewById(R.id.cardPassportDoc);
        cardPhoto = findViewById(R.id.cardPhoto);
        cardOtherDoc = findViewById(R.id.cardOtherDoc);
        imgPassportDoc = findViewById(R.id.imgPassportDoc);
        imgPhoto = findViewById(R.id.imgPhoto);
        imgOtherDoc = findViewById(R.id.imgOtherDoc);
        txtNoDocuments = findViewById(R.id.txtNoDocuments);
        
        // Actions
        layoutActions = findViewById(R.id.layoutActions);
        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);
    }
    
    private void loadApplicationDetails() {
        firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                currentApplicant = applicant;
                displayApplicantDetails(applicant);
                loadVisaSpecificDetails();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ApplicationDetailsActivity.this, "Error loading details: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    
    private void displayApplicantDetails(Applicant applicant) {
        // Header
        txtApplicationId.setText(applicant.getApplicationId());
        txtStatus.setText(applicant.getStatus());
        
        // Set status color
        switch (applicant.getStatus()) {
            case "Approved":
                txtStatus.setBackgroundResource(R.drawable.badge_approved);
                break;
            case "Rejected":
                txtStatus.setBackgroundResource(R.drawable.badge_rejected);
                break;
            default:
                txtStatus.setBackgroundResource(R.drawable.badge_processing);
                break;
        }
        
        // Personal info
        txtFullName.setText(applicant.getFullName());
        txtNationalId.setText(applicant.getNationalId());
        txtPassport.setText(applicant.getPassport());
        txtNationality.setText(applicant.getNationality());
        txtEmail.setText(applicant.getEmail());
        txtPhone.setText(applicant.getPhone());
        txtAddress.setText(applicant.getAddress());
        
        // Visa info
        txtVisaType.setText(applicant.getVisaType());
        txtCountry.setText(applicant.getCountry());
        txtSubmittedDate.setText(applicant.getCreatedAt());
        
        // Travel history
        String travelHistory = applicant.getTravelHistory();
        if (travelHistory != null && !travelHistory.isEmpty()) {
            txtTravelHistory.setText(travelHistory);
        } else {
            txtTravelHistory.setText("No travel history provided");
        }
        
        // Load documents
        loadDocuments(applicant);
        
        // Load historical submissions for same applicant
        loadPreviousApplications(applicant);

        // Show actions if status is Processing
        if ("Processing".equals(applicant.getStatus())) {
            layoutActions.setVisibility(View.VISIBLE);
            setupActionButtons();
        }
    }

    private void loadPreviousApplications(Applicant applicant) {
        firebaseHelper.getTravelHistory(applicant.getNationalId(), applicant.getPassport(), applicant.getCountry(),
            new FirebaseHelper.OnTravelHistoryListener() {
                @Override
                public void onSuccess(List<Applicant> history) {
                    StringBuilder builder = new StringBuilder();
                    int previousCount = 0;
                    for (Applicant record : history) {
                        if (record.getApplicationId() == null || record.getApplicationId().equals(applicant.getApplicationId())) {
                            continue;
                        }
                        previousCount++;
                        builder.append("\n• ")
                            .append(record.getApplicationId());

                        if (record.getStatus() != null) {
                            builder.append(" (Status: ").append(record.getStatus()).append(")");
                        }

                        if (record.getCreatedAt() != null && !record.getCreatedAt().isEmpty()) {
                            builder.append(" - Submitted on ").append(record.getCreatedAt());
                        }
                    }

                    if (previousCount > 0) {
                        txtTravelHistory.append("\n\nPrevious applications: " + previousCount + builder);
                    }
                }

                @Override
                public void onFailure(String error) {
                    // Silently ignore travel history issues
                }
            });
    }
    
    private void loadVisaSpecificDetails() {
        // Query visa_details collection for this application
        db.collection("visa_details")
            .whereEqualTo("applicationId", applicationId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                    displayVisaSpecificDetails(doc.getData());
                }
            })
            .addOnFailureListener(e -> {
                // Silently fail - visa details may not exist
            });
    }
    
    private void displayVisaSpecificDetails(Map<String, Object> data) {
        if (data == null) return;
        
        layoutVisaDetails.removeAllViews();
        String visaType = currentApplicant.getVisaType();
        
        if ("Tourist Visa".equals(visaType) || "Tourist".equals(visaType)) {
            addDetailRow("Places to Visit", getStringValue(data, "places_to_visit"));
            addDetailRow("Hotel PNR", getStringValue(data, "hotel_pnr"));
            addDetailRow("Flight Number", getStringValue(data, "flight_number"));
            addDetailRow("Journey Date", getStringValue(data, "journey_date"));
            addDetailRow("Bank Account", getStringValue(data, "bank_account_name"));
            addDetailRow("Family Reference", getStringValue(data, "family_reference"));
            addDetailRow("Local Reference", getStringValue(data, "local_reference"));
        } else if ("Medical Visa".equals(visaType) || "Medical".equals(visaType)) {
            addDetailRow("Diagnosis", getStringValue(data, "medical_diagnosis"));
            addDetailRow("Hospital", getStringValue(data, "hospital_name"));
            addDetailRow("Doctor", getStringValue(data, "doctor_name"));
            addDetailRow("Appointment Date", getStringValue(data, "appointment_date"));
        } else if ("Student Visa".equals(visaType) || "Student".equals(visaType)) {
            addDetailRow("University", getStringValue(data, "university_name"));
            addDetailRow("Program", getStringValue(data, "program_name"));
            addDetailRow("Duration", getStringValue(data, "program_duration"));
            addDetailRow("Start Date", getStringValue(data, "program_start_date"));
            addDetailRow("Education Background", getStringValue(data, "educational_background"));
        } else if ("Work Visa".equals(visaType) || "Work".equals(visaType)) {
            addDetailRow("Company", getStringValue(data, "company_name"));
            addDetailRow("Company Address", getStringValue(data, "company_address"));
            addDetailRow("Position", getStringValue(data, "job_position"));
            addDetailRow("Contract Duration", getStringValue(data, "contract_duration"));
            addDetailRow("Start Date", getStringValue(data, "employment_start_date"));
            addDetailRow("Salary", getStringValue(data, "salary"));
        }
    }
    
    private String getStringValue(Map<String, Object> data, String key) {
        Object value = data.get(key);
        return value != null ? value.toString() : null;
    }
    
    private void addDetailRow(String label, String value) {
        if (value == null || value.isEmpty()) return;
        
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, 24);
        
        TextView labelView = new TextView(this);
        labelView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        labelView.setText(label + ":");
        labelView.setTextColor(getResources().getColor(R.color.text_secondary, null));
        
        TextView valueView = new TextView(this);
        valueView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f));
        valueView.setText(value);
        valueView.setTextColor(getResources().getColor(R.color.text_primary, null));
        
        row.addView(labelView);
        row.addView(valueView);
        layoutVisaDetails.addView(row);
    }
    
    private void loadDocuments(Applicant applicant) {
        boolean hasDocuments = false;
        
        // Load passport document
        String passportData = applicant.getPassportDocUrl();
        if (passportData != null && !passportData.isEmpty()) {
            cardPassportDoc.setVisibility(View.VISIBLE);
            loadBase64Image(passportData, imgPassportDoc);
            hasDocuments = true;
        }
        
        // Load photo
        String photoData = applicant.getPhotoUrl();
        if (photoData != null && !photoData.isEmpty()) {
            cardPhoto.setVisibility(View.VISIBLE);
            loadBase64Image(photoData, imgPhoto);
            hasDocuments = true;
        }
        
        // Load other documents
        String otherData = applicant.getOtherDocUrl();
        if (otherData != null && !otherData.isEmpty()) {
            cardOtherDoc.setVisibility(View.VISIBLE);
            loadBase64Image(otherData, imgOtherDoc);
            hasDocuments = true;
        }
        
        if (!hasDocuments) {
            txtNoDocuments.setVisibility(View.VISIBLE);
        }
    }
    
    private void loadBase64Image(String base64Data, ImageView imageView) {
        try {
            // Check if it's a URL (old data) or Base64 (new data)
            if (base64Data.startsWith("http://") || base64Data.startsWith("https://")) {
                // Old format - load from URL using Glide
                Glide.with(this).load(base64Data).into(imageView);
            } else {
                // New format - decode Base64
                byte[] decodedBytes = Base64.decode(base64Data, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                } else {
                    // Failed to decode, try loading as URL anyway
                    Glide.with(this).load(base64Data).into(imageView);
                }
            }
        } catch (Exception e) {
            // If Base64 decoding fails, try as URL
            try {
                Glide.with(this).load(base64Data).into(imageView);
            } catch (Exception ex) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void setupActionButtons() {
        btnApprove.setOnClickListener(v -> {
            Toast.makeText(this, "Use the dashboard to approve this application", Toast.LENGTH_SHORT).show();
            finish();
        });
        
        btnReject.setOnClickListener(v -> {
            Toast.makeText(this, "Use the dashboard to reject this application", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
