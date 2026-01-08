package com.visa.management.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.utils.ApplicationIdGenerator;
import com.visa.management.utils.CountryRules;
import com.visa.management.utils.ValidationUtils;

import java.util.HashMap;
import java.util.Map;

public class ApplyVisaActivity extends AppCompatActivity {
    
    private String selectedCountry, selectedVisaType;
    private DatabaseHelper dbHelper;
    
    // Personal Information fields
    private TextInputEditText edtFirstName, edtLastName, edtNationalId, 
            edtNationality, edtPassport, edtEmail, edtPhone, edtAddress;
    private Spinner spinnerTravelHistory;
    private TextInputEditText edtPreviousTravels;
    private LinearLayout layoutVisaSpecificDetails;
    private MaterialButton btnSubmit;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_visa);
        
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Visa Application");
        
        selectedCountry = getIntent().getStringExtra("country");
        selectedVisaType = getIntent().getStringExtra("visaType");
        
        dbHelper = DatabaseHelper.getInstance(this);
        
        initializeViews();
        setupTravelHistorySpinner();
        setupVisaSpecificFields();
        setupSubmitButton();
    }
    
    private void initializeViews() {
        edtFirstName = findViewById(R.id.edtFirstName);
        edtLastName = findViewById(R.id.edtLastName);
        edtNationalId = findViewById(R.id.edtNationalId);
        edtNationality = findViewById(R.id.edtNationality);
        edtPassport = findViewById(R.id.edtPassport);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        spinnerTravelHistory = findViewById(R.id.spinnerTravelHistory);
        edtPreviousTravels = findViewById(R.id.edtPreviousTravels);
        layoutVisaSpecificDetails = findViewById(R.id.layoutVisaSpecificDetails);
        btnSubmit = findViewById(R.id.btnSubmit);
    }
    
    private void setupTravelHistorySpinner() {
        String[] travelOptions = {"No travel", "Single country", "Multiple countries"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, travelOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTravelHistory.setAdapter(adapter);
    }
    
    private void setupVisaSpecificFields() {
        // This would dynamically add fields based on visa type
        // For brevity, simplified version
    }
    
    private void setupSubmitButton() {
        btnSubmit.setOnClickListener(v -> submitApplication());
    }
    
    private void submitApplication() {
        // Validate basic fields
        if (!validateBasicFields()) {
            return;
        }
        
        // Validate country-specific rules
        String travelHistory = spinnerTravelHistory.getSelectedItem().toString();
        String previousTravels = edtPreviousTravels.getText().toString().trim();
        
        CountryRules.ValidationResult validation = CountryRules.validateCountryRules(
                selectedCountry, previousTravels);
        
        if (!validation.isValid()) {
            Toast.makeText(this, validation.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        
        // Create applicant
        Applicant applicant = new Applicant();
        String applicationId = ApplicationIdGenerator.generateApplicationId();
        String password = ApplicationIdGenerator.generatePassword();
        
        applicant.setApplicationId(applicationId);
        applicant.setPassword(password);
        applicant.setFirstName(edtFirstName.getText().toString().trim());
        applicant.setLastName(edtLastName.getText().toString().trim());
        applicant.setNationalId(edtNationalId.getText().toString().trim());
        applicant.setNationality(edtNationality.getText().toString().trim());
        applicant.setPassport(edtPassport.getText().toString().trim());
        applicant.setEmail(edtEmail.getText().toString().trim());
        applicant.setPhone(edtPhone.getText().toString().trim());
        applicant.setAddress(edtAddress.getText().toString().trim());
        applicant.setCountry(selectedCountry);
        applicant.setVisaType(selectedVisaType);
        
        // Insert into database
        long result = dbHelper.insertApplicant(applicant);
        
        if (result > 0) {
            // Insert visa details
            Map<String, String> visaDetails = new HashMap<>();
            visaDetails.put("travel_history", travelHistory);
            visaDetails.put("previous_travels", previousTravels);
            
            dbHelper.insertVisaDetails(applicationId, visaDetails);
            
            // Show credentials
            showCredentialsDialog(applicationId, password);
        } else {
            Toast.makeText(this, "Error submitting application", Toast.LENGTH_SHORT).show();
        }
    }
    
    private boolean validateBasicFields() {
        if (ValidationUtils.isEmpty(edtFirstName.getText().toString())) {
            edtFirstName.setError("Required");
            return false;
        }
        if (ValidationUtils.isEmpty(edtLastName.getText().toString())) {
            edtLastName.setError("Required");
            return false;
        }
        if (!ValidationUtils.isValidEmail(edtEmail.getText().toString())) {
            edtEmail.setError("Invalid email");
            return false;
        }
        if (!ValidationUtils.isValidPhone(edtPhone.getText().toString())) {
            edtPhone.setError("Invalid phone");
            return false;
        }
        return true;
    }
    
    private void showCredentialsDialog(String applicationId, String password) {
        String message = String.format(getString(R.string.msg_credentials), 
                applicationId, password);
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_credentials)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    finish();
                })
                .setCancelable(false)
                .show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
