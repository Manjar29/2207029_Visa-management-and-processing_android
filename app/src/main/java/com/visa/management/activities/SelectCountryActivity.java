package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;

public class SelectCountryActivity extends AppCompatActivity {
    
    private AutoCompleteTextView spinnerCountry;
    private MaterialButton btnNext, btnBack;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_country_new);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Select Destination Country");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        spinnerCountry = findViewById(R.id.spinnerCountry);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        
        setupCountrySpinner();
        
        btnNext.setOnClickListener(v -> {
            String selectedCountry = spinnerCountry.getText().toString().trim();
            if (selectedCountry.isEmpty()) {
                Toast.makeText(this, "Please select a country", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Navigate to ViewNoticesActivity to show country notices
            Intent intent = new Intent(SelectCountryActivity.this, ViewNoticesActivity.class);
            intent.putExtra("country", selectedCountry);
            startActivity(intent);
        });
        
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void setupCountrySpinner() {
        // Only 6 countries with visa system
        String[] countries = {
            "Bangladesh", "India", "Japan", "Malaysia", "New Zealand", "Singapore"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, countries);
        spinnerCountry.setAdapter(adapter);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
