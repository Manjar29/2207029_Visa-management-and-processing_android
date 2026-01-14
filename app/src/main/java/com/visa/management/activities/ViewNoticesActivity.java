package com.visa.management.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.adapters.NoticeAdapter;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Notice;
import java.util.ArrayList;
import java.util.List;

public class ViewNoticesActivity extends AppCompatActivity {
    
    private RecyclerView recyclerNotices;
    private NoticeAdapter noticeAdapter;
    private List<Notice> noticeList;
    private View txtNoNotices;
    private TextView txtCountry;
    private MaterialButton btnContinue;
    private FirebaseHelper firebaseHelper;
    private String selectedCountry;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_notices);
        
        selectedCountry = getIntent().getStringExtra("country");
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Country Notices");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        firebaseHelper = new FirebaseHelper();
        initializeViews();
        loadNotices();
    }
    
    @SuppressLint("WrongViewCast")
    private void initializeViews() {
        recyclerNotices = findViewById(R.id.recyclerNotices);
        txtNoNotices = findViewById(R.id.txtNoNotices);
        txtCountry = findViewById(R.id.txtCountry);
        btnContinue = findViewById(R.id.btnContinue);
        
        txtCountry.setText("Notices for " + selectedCountry);
        
        noticeList = new ArrayList<>();
        noticeAdapter = new NoticeAdapter(noticeList);
        
        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        recyclerNotices.setAdapter(noticeAdapter);
        
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(ViewNoticesActivity.this, SelectVisaTypeActivity.class);
            intent.putExtra("country", selectedCountry);
            startActivity(intent);
        });
    }
    
    private void loadNotices() {
        firebaseHelper.getNoticesByCountry(selectedCountry, new FirebaseHelper.OnNoticesLoadedListener() {
            @Override
            public void onNoticesLoaded(List<Notice> notices) {
                noticeList.clear();
                noticeList.addAll(notices);
                noticeAdapter.notifyDataSetChanged();
                
                if (noticeList.isEmpty()) {
                    txtNoNotices.setVisibility(View.VISIBLE);
                    recyclerNotices.setVisibility(View.GONE);
                } else {
                    txtNoNotices.setVisibility(View.GONE);
                    recyclerNotices.setVisibility(View.VISIBLE);
                }
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(ViewNoticesActivity.this, "Error loading notices: " + error, Toast.LENGTH_SHORT).show();
                txtNoNotices.setVisibility(View.VISIBLE);
                recyclerNotices.setVisibility(View.GONE);
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
