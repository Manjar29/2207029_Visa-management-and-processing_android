package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.visa.management.R;

public class SelectCountryActivity extends AppCompatActivity {
    
    private MaterialCardView cardIndia, cardBangladesh, cardJapan, 
                            cardMalaysia, cardNewZealand, cardSingapore;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_country);
        
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Select Country");
        
        initializeViews();
        setupClickListeners();
    }
    
    private void initializeViews() {
        cardIndia = findViewById(R.id.cardIndia);
        cardBangladesh = findViewById(R.id.cardBangladesh);
        cardJapan = findViewById(R.id.cardJapan);
        cardMalaysia = findViewById(R.id.cardMalaysia);
        cardNewZealand = findViewById(R.id.cardNewZealand);
        cardSingapore = findViewById(R.id.cardSingapore);
    }
    
    private void setupClickListeners() {
        cardIndia.setOnClickListener(v -> navigateToVisaType("India"));
        cardBangladesh.setOnClickListener(v -> navigateToVisaType("Bangladesh"));
        cardJapan.setOnClickListener(v -> navigateToVisaType("Japan"));
        cardMalaysia.setOnClickListener(v -> navigateToVisaType("Malaysia"));
        cardNewZealand.setOnClickListener(v -> navigateToVisaType("New Zealand"));
        cardSingapore.setOnClickListener(v -> navigateToVisaType("Singapore"));
    }
    
    private void navigateToVisaType(String country) {
        Intent intent = new Intent(this, SelectVisaTypeActivity.class);
        intent.putExtra("country", country);
        startActivity(intent);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
