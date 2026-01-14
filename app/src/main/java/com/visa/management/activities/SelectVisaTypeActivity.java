package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.visa.management.R;
import com.visa.management.adapters.NoticeAdapter;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Notice;
import com.visa.management.utils.CountryRules;
import java.util.List;

public class SelectVisaTypeActivity extends AppCompatActivity {
    
    private MaterialCardView cardTourist, cardMedical, cardStudent, cardWork;
    private TextView txtCountryRequirements, txtNoticeHeader;
    private RecyclerView recyclerNotices;
    private View noticesSection;
    private String selectedCountry;
    private FirebaseHelper firebaseHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_visa_type);
        
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Select Visa Type");
        
        selectedCountry = getIntent().getStringExtra("country");
        firebaseHelper = FirebaseHelper.getInstance();
        
        initializeViews();
        loadNotices();
        displayCountryRequirements();
        setupClickListeners();
    }
    
    private void initializeViews() {
        cardTourist = findViewById(R.id.cardTourist);
        cardMedical = findViewById(R.id.cardMedical);
        cardStudent = findViewById(R.id.cardStudent);
        cardWork = findViewById(R.id.cardWork);
        txtCountryRequirements = findViewById(R.id.txtCountryRequirements);
        recyclerNotices = findViewById(R.id.recyclerNotices);
        noticesSection = findViewById(R.id.noticesSection);
        txtNoticeHeader = findViewById(R.id.txtNoticeHeader);
        
        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        
        // Hide visa types based on country rules
        hideUnavailableVisaTypes();
    }
    
    private void loadNotices() {
        firebaseHelper.getNotices(selectedCountry, new FirebaseHelper.OnNoticesListener() {
            @Override
            public void onSuccess(List<Notice> notices) {
                if (notices != null && !notices.isEmpty()) {
                    NoticeAdapter adapter = new NoticeAdapter(notices, notice -> {});
                    recyclerNotices.setAdapter(adapter);
                    noticesSection.setVisibility(View.VISIBLE);
                } else {
                    noticesSection.setVisibility(View.GONE);
                }
            }
            
            @Override
            public void onFailure(String error) {
                noticesSection.setVisibility(View.GONE);
            }
        });
    }
    
    private void hideUnavailableVisaTypes() {
        // Bangladesh: No Work Visa
        if (selectedCountry.equals("Bangladesh")) {
            cardWork.setVisibility(View.GONE);
        }
        // Singapore: No Tourist or Work Visa
        else if (selectedCountry.equals("Singapore")) {
            cardTourist.setVisibility(View.GONE);
            cardWork.setVisibility(View.GONE);
        }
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
