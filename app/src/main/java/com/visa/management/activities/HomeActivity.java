package com.visa.management.activities;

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
        
        // Initialize views (buttons displayed, no functionality yet)
        cardApplyVisa = findViewById(R.id.cardApplyVisa);
        cardCheckStatus = findViewById(R.id.cardCheckStatus);
        cardLogin = findViewById(R.id.cardLogin);
        
        // No click listeners - buttons are just for display
    }
}
