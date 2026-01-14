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
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin_dashboard, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_my_account) {
            Intent intent = new Intent(this, MyAccountActivity.class);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_manage_notices) {
            Intent intent = new Intent(this, ManageNoticesActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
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
        String[] banOptions = {"No Ban", "1 Month", "3 Months", "6 Months", "1 Year", "Permanent"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, banOptions);
        spinnerBanDuration.setAdapter(adapter);
        spinnerBanDuration.setText("No Ban", false);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Reject Application")
            .setView(dialogView)
            .setPositiveButton("Reject", null) // Set to null initially
            .setNegativeButton("Cancel", null)
            .create();
        
        dialog.setOnShowListener(dialogInterface -> {
            android.widget.Button button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            button.setOnClickListener(view -> {
                String reason = edtReason.getText().toString().trim();
                if (reason.isEmpty()) {
                    Toast.makeText(this, "Please enter rejection reason", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Calculate ban until date
                String selectedBan = spinnerBanDuration.getText().toString();
                String banDuration = null;
                
                android.util.Log.d("AdminDashboard", "Selected ban option: " + selectedBan);
                
                if (!selectedBan.equals("No Ban")) {
                    banDuration = calculateBanDate(selectedBan);
                    android.util.Log.d("AdminDashboard", "Calculated ban date: " + banDuration);
                } else {
                    android.util.Log.d("AdminDashboard", "No ban applied");
                }
                
                final String finalBanDuration = banDuration;
                
                firebaseHelper.rejectApplicationWithReason(
                    application.getApplicationId(), 
                    reason,
                    sessionManager.getUsername(),
                    finalBanDuration,
                    new FirebaseHelper.OnUpdateListener() {
                        @Override
                        public void onSuccess() {
                            String banMsg = finalBanDuration != null ? " and banned until " + finalBanDuration : " (No ban applied)";
                            android.util.Log.d("AdminDashboard", "Rejection successful: " + banMsg);
                            
                            new AlertDialog.Builder(AdminDashboardActivity.this)
                                .setTitle("Success")
                                .setMessage("Application rejected successfully" + banMsg)
                                .setPositiveButton("OK", null)
                                .show();
                            
                            dialog.dismiss();
                            loadApplications();
                        }
                        
                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(AdminDashboardActivity.this, "Failed to reject application: " + error, Toast.LENGTH_SHORT).show();
                        }
                    }
                );
            });
        });
        
        dialog.show();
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
        // Navigate to full ApplicationDetailsActivity
        Intent intent = new Intent(this, ApplicationDetailsActivity.class);
        intent.putExtra("applicationId", application.getApplicationId());
        startActivity(intent);
    }
    
    private void logout() {
        new AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                sessionManager.clearSession();
                Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private String calculateBanDate(String banOption) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        switch (banOption) {
            case "1 Month":
                calendar.add(java.util.Calendar.MONTH, 1);
                break;
            case "3 Months":
                calendar.add(java.util.Calendar.MONTH, 3);
                break;
            case "6 Months":
                calendar.add(java.util.Calendar.MONTH, 6);
                break;
            case "1 Year":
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
