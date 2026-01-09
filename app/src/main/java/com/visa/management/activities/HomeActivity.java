package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.visa.management.R;

public class HomeActivity extends AppCompatActivity {
    
    private MaterialCardView cardApplyVisa, cardCheckStatus, cardLogin;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        
        // Initialize views
        cardApplyVisa = findViewById(R.id.cardApplyVisa);
        cardCheckStatus = findViewById(R.id.cardCheckStatus);
        cardLogin = findViewById(R.id.cardLogin);
        
        // Set up click listener for Login button ONLY
        cardLogin.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            startActivity(intent);
        });
        
        // Other buttons have no functionality yet
    }
}
