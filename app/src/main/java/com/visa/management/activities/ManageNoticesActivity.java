package com.visa.management.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.adapters.ManageNoticeAdapter;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Notice;
import com.visa.management.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class ManageNoticesActivity extends AppCompatActivity implements ManageNoticeAdapter.OnNoticeActionListener {
    
    private RecyclerView recyclerNotices;
    private FloatingActionButton fabAddNotice;
    private ManageNoticeAdapter adapter;
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private String adminCountry;
    private String adminUsername;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_notices);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Manage Notices");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = SessionManager.getInstance(this);
        adminCountry = sessionManager.getCountry();
        adminUsername = sessionManager.getUsername();
        
        initializeViews();
        loadNotices();
    }
    
    private void initializeViews() {
        recyclerNotices = findViewById(R.id.recyclerNotices);
        fabAddNotice = findViewById(R.id.fabAddNotice);
        
        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageNoticeAdapter(new ArrayList<>(), this, adminUsername);
        recyclerNotices.setAdapter(adapter);
        
        fabAddNotice.setOnClickListener(v -> showAddNoticeDialog());
    }
    
    private void loadNotices() {
        firebaseHelper.getNotices(adminCountry, new FirebaseHelper.OnNoticesListener() {
            @Override
            public void onSuccess(List<Notice> notices) {
                adapter.updateNotices(notices);
                if (notices.isEmpty()) {
                    Toast.makeText(ManageNoticesActivity.this, "No notices yet", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ManageNoticesActivity.this, "Failed to load notices: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void showAddNoticeDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_post_notice, null);
        
        TextInputEditText edtNoticeTitle = dialogView.findViewById(R.id.edtNoticeTitle);
        TextInputEditText edtNoticeContent = dialogView.findViewById(R.id.edtNoticeContent);
        RadioButton radioMyCountry = dialogView.findViewById(R.id.radioMyCountry);
        RadioButton radioAllCountries = dialogView.findViewById(R.id.radioAllCountries);
        
        // Set default to "My Country"
        radioMyCountry.setChecked(true);
        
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
            
            firebaseHelper.postNotice(title, content, country, adminUsername, new FirebaseHelper.OnInsertListener() {
                @Override
                public void onSuccess(String documentId) {
                    Toast.makeText(ManageNoticesActivity.this, "Notice posted successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadNotices();
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(ManageNoticesActivity.this, "Failed to post notice: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
    
    @Override
    public void onEditNotice(Notice notice) {
        // Only allow editing if this admin posted it
        if (!adminUsername.equals(notice.getPostedBy())) {
            Toast.makeText(this, "You can only edit your own notices", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showEditNoticeDialog(notice);
    }
    
    private void showEditNoticeDialog(Notice notice) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_notice, null);
        
        TextInputEditText edtNoticeTitle = dialogView.findViewById(R.id.edtNoticeTitle);
        TextInputEditText edtNoticeContent = dialogView.findViewById(R.id.edtNoticeContent);
        
        edtNoticeTitle.setText(notice.getTitle());
        edtNoticeContent.setText(notice.getContent());
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(dialogView)
            .create();
        
        dialogView.findViewById(R.id.btnCancelEdit).setOnClickListener(v -> dialog.dismiss());
        
        dialogView.findViewById(R.id.btnSaveEdit).setOnClickListener(v -> {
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
            
            firebaseHelper.updateNotice(notice.getDocumentId(), title, content, new FirebaseHelper.OnUpdateListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(ManageNoticesActivity.this, "Notice updated successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadNotices();
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(ManageNoticesActivity.this, "Failed to update notice: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
    
    @Override
    public void onDeleteNotice(Notice notice) {
        // Only allow deleting if this admin posted it
        if (!adminUsername.equals(notice.getPostedBy())) {
            Toast.makeText(this, "You can only delete your own notices", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
            .setTitle("Delete Notice")
            .setMessage("Are you sure you want to delete this notice?")
            .setPositiveButton("Delete", (dialog, which) -> {
                firebaseHelper.deleteNotice(notice.getDocumentId(), new FirebaseHelper.OnUpdateListener() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(ManageNoticesActivity.this, "Notice deleted successfully", Toast.LENGTH_SHORT).show();
                        loadNotices();
                    }
                    
                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(ManageNoticesActivity.this, "Failed to delete notice: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadNotices();
    }
}
