package com.visa.management.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.adapters.ApplicationAdapter;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.VisaApplication;
import com.visa.management.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity implements ApplicationAdapter.OnApplicationActionListener {
    
    private TextView txtWelcome, txtCountry, txtTotalCount, txtProcessingCount, txtApprovedCount, txtRejectedCount;
    private RecyclerView recyclerApplications;
    private MaterialButton btnFilterAll, btnFilterProcessing, btnFilterApproved, btnFilterRejected, btnLogout, btnPostNotice;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ApplicationAdapter adapter;
    private List<VisaApplication> allApplications;
    private String adminCountry;
    private String currentFilter = "all";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = SessionManager.getInstance(this);
        
        if (!sessionManager.isAdminLoggedIn()) {
            finish();
            return;
        }
        
        adminCountry = sessionManager.getCountry();
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
        }
        
        initializeViews();
        loadApplications();
    }
    
    private void initializeViews() {
        txtWelcome = findViewById(R.id.txtWelcome);
        txtCountry = findViewById(R.id.txtCountry);
        txtTotalCount = findViewById(R.id.txtTotalCount);
        txtProcessingCount = findViewById(R.id.txtProcessingCount);
        txtApprovedCount = findViewById(R.id.txtApprovedCount);
        txtRejectedCount = findViewById(R.id.txtRejectedCount);
        
        recyclerApplications = findViewById(R.id.recyclerApplications);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterProcessing = findViewById(R.id.btnFilterProcessing);
        btnFilterApproved = findViewById(R.id.btnFilterApproved);
        btnFilterRejected = findViewById(R.id.btnFilterRejected);
        btnLogout = findViewById(R.id.btnLogout);
        btnPostNotice = findViewById(R.id.btnPostNotice);
        
        txtWelcome.setText("Welcome, " + sessionManager.getUsername());
        txtCountry.setText("Country: " + adminCountry);
        
        recyclerApplications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplicationAdapter(new ArrayList<>(), this);
        recyclerApplications.setAdapter(adapter);
        
        setupFilterButtons();
    }
    
    private void setupFilterButtons() {
        btnFilterAll.setOnClickListener(v -> filterApplications("all"));
        btnFilterProcessing.setOnClickListener(v -> filterApplications("Processing"));
        btnFilterApproved.setOnClickListener(v -> filterApplications("Approved"));
        btnFilterRejected.setOnClickListener(v -> filterApplications("Rejected"));
        btnPostNotice.setOnClickListener(v -> showPostNoticeDialog());
        btnLogout.setOnClickListener(v -> logout());
    }
    
    private void loadApplications() {
        allApplications = dbHelper.getApplicationsByCountry(adminCountry);
        filterApplications(currentFilter);
        updateStatistics();
    }
    
    private void filterApplications(String filter) {
        currentFilter = filter;
        List<VisaApplication> filtered = new ArrayList<>();
        
        if (filter.equals("all")) {
            filtered = allApplications;
        } else {
            for (VisaApplication app : allApplications) {
                if (app.getStatus().equals(filter)) {
                    filtered.add(app);
                }
            }
        }
        
        adapter.updateList(filtered);
        updateFilterButtonStates(filter);
    }
    
    private void updateFilterButtonStates(String activeFilter) {
        btnFilterAll.setBackgroundColor(getColor(activeFilter.equals("all") ? 
            R.color.primary : R.color.button_secondary));
        btnFilterProcessing.setBackgroundColor(getColor(activeFilter.equals("Processing") ? 
            R.color.status_processing : R.color.button_secondary));
        btnFilterApproved.setBackgroundColor(getColor(activeFilter.equals("Approved") ? 
            R.color.status_approved : R.color.button_secondary));
        btnFilterRejected.setBackgroundColor(getColor(activeFilter.equals("Rejected") ? 
            R.color.status_rejected : R.color.button_secondary));
    }
    
    private void updateStatistics() {
        int total = 0, processing = 0, approved = 0, rejected = 0;
        
        for (VisaApplication app : allApplications) {
            total++;
            switch (app.getStatus()) {
                case "Processing":
                    processing++;
                    break;
                case "Approved":
                    approved++;
                    break;
                case "Rejected":
                    rejected++;
                    break;
            }
        }
        
        txtTotalCount.setText(String.valueOf(total));
        txtProcessingCount.setText(String.valueOf(processing));
        txtApprovedCount.setText(String.valueOf(approved));
        txtRejectedCount.setText(String.valueOf(rejected));
    }
    
    @Override
    public void onApprove(VisaApplication application) {
        if (!application.getStatus().equals("Processing")) {
            Toast.makeText(this, "Can only approve processing applications", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showApprovalDialog(application);
    }
    
    @Override
    public void onReject(VisaApplication application) {
        if (!application.getStatus().equals("Processing")) {
            Toast.makeText(this, "Can only reject processing applications", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showRejectionDialog(application);
    }
    
    @Override
    public void onView(VisaApplication application) {
        showApplicationDetails(application);
    }
    
    private void showRejectionDialog(VisaApplication application) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_reject, null);
        TextInputEditText edtReason = dialogView.findViewById(R.id.edtRejectionReason);
        
        new AlertDialog.Builder(this)
            .setTitle("Reject Application")
            .setView(dialogView)
            .setPositiveButton("Reject", (dialog, which) -> {
                String reason = edtReason.getText().toString().trim();
                if (reason.isEmpty()) {
                    Toast.makeText(this, "Please enter rejection reason", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                boolean success = dbHelper.rejectApplicationWithReason(
                    application.getApplicationId(), 
                    reason,
                    sessionManager.getUsername()
                );
                
                if (success) {
                    Toast.makeText(this, "Application rejected", Toast.LENGTH_SHORT).show();
                    loadApplications();
                } else {
                    Toast.makeText(this, "Failed to reject application", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void showApprovalDialog(VisaApplication application) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_approve, null);
        TextInputEditText edtDuration = dialogView.findViewById(R.id.edtVisaDuration);
        
        new AlertDialog.Builder(this)
            .setTitle("Approve Application")
            .setView(dialogView)
            .setPositiveButton("Approve", (dialog, which) -> {
                String duration = edtDuration.getText().toString().trim();
                if (duration.isEmpty()) {
                    Toast.makeText(this, "Please enter visa duration", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                boolean success = dbHelper.updateApplicationStatus(
                    application.getApplicationId(), 
                    "Approved", 
                    duration, 
                    sessionManager.getUsername()
                );
                
                if (success) {
                    Toast.makeText(this, "Application approved for " + duration, Toast.LENGTH_SHORT).show();
                    loadApplications();
                } else {
                    Toast.makeText(this, "Failed to approve application", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void showApplicationDetails(VisaApplication application) {
        StringBuilder details = new StringBuilder();
        details.append("Application ID: ").append(application.getApplicationId()).append("\n\n");
        details.append("Name: ").append(application.getFullName()).append("\n");
        details.append("Nationality: ").append(application.getNationality()).append("\n");
        details.append("Passport: ").append(application.getPassport()).append("\n");
        details.append("Email: ").append(application.getEmail()).append("\n");
        details.append("Phone: ").append(application.getPhone()).append("\n");
        details.append("Visa Type: ").append(application.getVisaType()).append("\n");
        details.append("Status: ").append(application.getStatus()).append("\n");
        details.append("Submitted: ").append(application.getCreatedAt()).append("\n");
        
        if (application.getStatus().equals("Approved")) {
            details.append("\nVisa Duration: ").append(application.getVisaDuration());
            details.append("\nApproved By: ").append(application.getApprovedBy());
        }
        
        new AlertDialog.Builder(this)
            .setTitle("Application Details")
            .setMessage(details.toString())
            .setPositiveButton("Close", null)
            .show();
    }
    
    private void logout() {
        new AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                sessionManager.clearSession();
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void showPostNoticeDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_post_notice, null);
        
        TextInputEditText edtNoticeTitle = dialogView.findViewById(R.id.edtNoticeTitle);
        TextInputEditText edtNoticeContent = dialogView.findViewById(R.id.edtNoticeContent);
        RadioButton radioMyCountry = dialogView.findViewById(R.id.radioMyCountry);
        RadioButton radioAllCountries = dialogView.findViewById(R.id.radioAllCountries);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(dialogView)
            .create();
        
        dialogView.findViewById(R.id.btnCancelNotice).setOnClickListener(v -> dialog.dismiss());
        
        dialogView.findViewById(R.id.btnSubmitNotice).setOnClickListener(v -> {
            String title = edtNoticeTitle.getText().toString().trim();
            String content = edtNoticeContent.getText().toString().trim();
            
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter notice title", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (content.isEmpty()) {
                Toast.makeText(this, "Please enter notice content", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String country = radioMyCountry.isChecked() ? adminCountry : null;
            String postedBy = sessionManager.getUsername();
            
            long result = dbHelper.postNotice(title, content, country, postedBy);
            
            if (result > 0) {
                Toast.makeText(this, "Notice posted successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Failed to post notice", Toast.LENGTH_SHORT).show();
            }
        });
        
        dialog.show();
    }
}
