package com.visa.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.VisaApplication;
import com.visa.management.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity implements ApplicationAdapter.OnApplicationActionListener {
    
    private TextView txtWelcome, txtCountry, txtTotalCount, txtProcessingCount, txtApprovedCount, txtRejectedCount;
    private RecyclerView recyclerApplications;
    private MaterialButton btnFilterAll, btnFilterProcessing, btnFilterApproved, btnFilterRejected, btnLogout, btnPostNotice;
    
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private ApplicationAdapter adapter;
    private List<VisaApplication> allApplications;
    private String adminCountry;
    private String currentFilter = "all";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        firebaseHelper = FirebaseHelper.getInstance();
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
        firebaseHelper.getApplicationsByCountry(adminCountry, new FirebaseHelper.OnApplicationsListener() {
            @Override
            public void onSuccess(List<VisaApplication> applications) {
                allApplications = applications;
                filterApplications(currentFilter);
                updateStatistics();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(AdminDashboardActivity.this, "Failed to load applications: " + error, Toast.LENGTH_SHORT).show();
                allApplications = new ArrayList<>();
                filterApplications(currentFilter);
                updateStatistics();
            }
        });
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
    
    @Override
    public void onMessage(VisaApplication application) {
        Intent intent = new Intent(this, MessagesActivity.class);
        intent.putExtra("applicationId", application.getApplicationId());
        startActivity(intent);
    }
    
    private void showRejectionDialog(VisaApplication application) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_reject, null);
        TextInputEditText edtReason = dialogView.findViewById(R.id.edtRejectionReason);
        android.widget.AutoCompleteTextView spinnerBanDuration = dialogView.findViewById(R.id.spinnerBanDuration);
        
        // Setup ban duration options
        String[] banOptions = {"No Ban", "7 Days", "30 Days", "90 Days", "180 Days", "365 Days (1 Year)", "Permanent"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, banOptions);
        spinnerBanDuration.setAdapter(adapter);
        spinnerBanDuration.setText("No Ban", false);
        
        new AlertDialog.Builder(this)
            .setTitle("Reject Application")
            .setView(dialogView)
            .setPositiveButton("Reject", (dialog, which) -> {
                String reason = edtReason.getText().toString().trim();
                if (reason.isEmpty()) {
                    Toast.makeText(this, "Please enter rejection reason", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Calculate ban until date
                final String banDuration;
                String selectedBan = spinnerBanDuration.getText().toString();
                if (!selectedBan.equals("No Ban")) {
                    banDuration = calculateBanDate(selectedBan);
                } else {
                    banDuration = null;
                }
                
                firebaseHelper.rejectApplicationWithReason(
                    application.getApplicationId(), 
                    reason,
                    sessionManager.getUsername(),
                    banDuration,
                    new FirebaseHelper.OnUpdateListener() {
                        @Override
                        public void onSuccess() {
                            String banMsg = banDuration != null ? " and banned until " + banDuration : "";
                            Toast.makeText(AdminDashboardActivity.this, "Application rejected" + banMsg, Toast.LENGTH_SHORT).show();
                            loadApplications();
                        }
                        
                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(AdminDashboardActivity.this, "Failed to reject application: " + error, Toast.LENGTH_SHORT).show();
                        }
                    }
                );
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
                
                firebaseHelper.approveApplication(
                    application.getApplicationId(), 
                    duration, 
                    sessionManager.getUsername(),
                    new FirebaseHelper.OnUpdateListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(AdminDashboardActivity.this, "Application approved for " + duration, Toast.LENGTH_SHORT).show();
                            loadApplications();
                        }
                        
                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(AdminDashboardActivity.this, "Failed to approve application: " + error, Toast.LENGTH_SHORT).show();
                        }
                    }
                );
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
    
    private String calculateBanDate(String banOption) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        switch (banOption) {
            case "7 Days":
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 7);
                break;
            case "30 Days":
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 30);
                break;
            case "90 Days":
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 90);
                break;
            case "180 Days":
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 180);
                break;
            case "365 Days (1 Year)":
                calendar.add(java.util.Calendar.YEAR, 1);
                break;
            case "Permanent":
                return "Permanent";
            default:
                return null;
        }
        
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        return sdf.format(calendar.getTime());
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
            
            firebaseHelper.postNotice(title, content, country, postedBy, new FirebaseHelper.OnInsertListener() {
                @Override
                public void onSuccess(String documentId) {
                    Toast.makeText(AdminDashboardActivity.this, "Notice posted successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to post notice: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
}
