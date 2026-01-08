package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.adapters.ApplicationAdapter;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;
import com.visa.management.utils.SessionManager;

import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity implements ApplicationAdapter.OnDataChangedListener {
    
    private TextView txtWelcome, txtCountry;
    private TextView txtTotalCount, txtProcessingCount, txtApprovedCount, txtRejectedCount;
    private Spinner spinnerFilter;
    private RecyclerView recyclerApplications;
    private MaterialButton btnLogout;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ApplicationAdapter adapter;
    private String adminUsername, adminCountry;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        getSupportActionBar().setTitle("Admin Dashboard");
        
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = SessionManager.getInstance(this);
        
        adminUsername = sessionManager.getUsername();
        adminCountry = sessionManager.getCountry();
        
        initializeViews();
        setupRecyclerView();
        setupFilterSpinner();
        loadStatistics();
        loadApplications();
        setupLogoutButton();
    }
    
    private void initializeViews() {
        txtWelcome = findViewById(R.id.txtWelcome);
        txtCountry = findViewById(R.id.txtCountry);
        txtTotalCount = findViewById(R.id.txtTotalCount);
        txtProcessingCount = findViewById(R.id.txtProcessingCount);
        txtApprovedCount = findViewById(R.id.txtApprovedCount);
        txtRejectedCount = findViewById(R.id.txtRejectedCount);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        recyclerApplications = findViewById(R.id.recyclerApplications);
        btnLogout = findViewById(R.id.btnLogout);
        
        txtWelcome.setText(String.format(getString(R.string.welcome_admin), adminUsername));
        txtCountry.setText("Managing: " + adminCountry);
    }
    
    private void setupRecyclerView() {
        adapter = new ApplicationAdapter(this, adminUsername, this);
        recyclerApplications.setLayoutManager(new LinearLayoutManager(this));
        recyclerApplications.setAdapter(adapter);
    }
    
    private void setupFilterSpinner() {
        String[] filters = {
                getString(R.string.filter_all),
                getString(R.string.filter_processing),
                getString(R.string.filter_approved),
                getString(R.string.filter_rejected)
        };
        
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, filters);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);
        
        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, 
                                     int position, long id) {
                String[] statuses = {"All", "Processing", "Approved", "Rejected"};
                adapter.filter(statuses[position]);
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }
    
    private void loadStatistics() {
        Map<String, Integer> stats = dbHelper.getStatistics(adminCountry);
        
        txtTotalCount.setText(String.valueOf(stats.getOrDefault("total", 0)));
        txtProcessingCount.setText(String.valueOf(stats.getOrDefault("processing", 0)));
        txtApprovedCount.setText(String.valueOf(stats.getOrDefault("approved", 0)));
        txtRejectedCount.setText(String.valueOf(stats.getOrDefault("rejected", 0)));
    }
    
    private void loadApplications() {
        List<Applicant> applications = dbHelper.getApplicationsByCountry(adminCountry);
        adapter.setApplications(applications);
    }
    
    private void setupLogoutButton() {
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_confirm)
                    .setMessage(R.string.msg_confirm_logout)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        sessionManager.logout();
                        Intent intent = new Intent(this, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
        });
    }
    
    @Override
    public void onDataChanged() {
        loadStatistics();
        loadApplications();
    }
    
    @Override
    public void onBackPressed() {
        // Prevent back navigation
        Toast.makeText(this, "Please use logout button", Toast.LENGTH_SHORT).show();
    }
}
