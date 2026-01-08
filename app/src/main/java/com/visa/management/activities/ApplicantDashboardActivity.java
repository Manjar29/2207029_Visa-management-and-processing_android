package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.visa.management.R;

/**
 * Applicant Dashboard Activity
 */
public class ApplicantDashboardActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Would show applicant's application details and status
        Toast.makeText(this, "Applicant Dashboard - To be fully implemented", 
                Toast.LENGTH_SHORT).show();
        
        // For now, redirect back to home
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
