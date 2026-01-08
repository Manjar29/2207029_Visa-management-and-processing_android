package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.visa.management.R;
import com.visa.management.utils.CountryRules;

public class SelectVisaTypeActivity extends AppCompatActivity {
    
    private MaterialCardView cardTourist, cardMedical, cardStudent, cardWork;
    private TextView txtCountryRequirements;
    private String selectedCountry;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_visa_type);
        
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Select Visa Type");
        
        selectedCountry = getIntent().getStringExtra("country");
        
        initializeViews();
        displayCountryRequirements();
        setupClickListeners();
    }
    
    private void initializeViews() {
        cardTourist = findViewById(R.id.cardTourist);
        cardMedical = findViewById(R.id.cardMedical);
        cardStudent = findViewById(R.id.cardStudent);
        cardWork = findViewById(R.id.cardWork);
        txtCountryRequirements = findViewById(R.id.txtCountryRequirements);
    }
    
    private void displayCountryRequirements() {
        String requirements = CountryRules.getCountryRequirements(selectedCountry);
        if (!requirements.isEmpty()) {
            txtCountryRequirements.setText(requirements);
        }
    }
    
    private void setupClickListeners() {
        cardTourist.setOnClickListener(v -> selectVisaType("Tourist"));
        cardMedical.setOnClickListener(v -> selectVisaType("Medical"));
        cardStudent.setOnClickListener(v -> selectVisaType("Student"));
        cardWork.setOnClickListener(v -> selectVisaType("Work"));
    }
    
    private void selectVisaType(String visaType) {
        // Check if visa type is allowed for selected country
        if (!CountryRules.isVisaTypeAllowed(selectedCountry, visaType)) {
            Toast.makeText(this, 
                getString(R.string.msg_visa_not_allowed), 
                Toast.LENGTH_LONG).show();
            return;
        }
        
        Intent intent = new Intent(this, ApplyVisaActivity.class);
        intent.putExtra("country", selectedCountry);
        intent.putExtra("visaType", visaType);
        startActivity(intent);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
