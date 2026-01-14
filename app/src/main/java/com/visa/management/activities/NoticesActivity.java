package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.visa.management.R;
import com.visa.management.adapters.NoticeAdapter;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Notice;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoticesActivity extends AppCompatActivity {
    
    private FirebaseHelper firebaseHelper;
    private RecyclerView recyclerNotices;
    private String country;
    private NoticeAdapter noticeAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notices);
        
        firebaseHelper = FirebaseHelper.getInstance();
        country = getIntent().getStringExtra("country");
        
        recyclerNotices = findViewById(R.id.recyclerNotices);
        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        
        loadNotices();
    }
    
    private void loadNotices() {
        firebaseHelper.getNotices(country, new FirebaseHelper.OnNoticesListener() {
            @Override
            public void onSuccess(List<Notice> notices) {
                if (noticeAdapter == null) {
                    noticeAdapter = new NoticeAdapter(notices, notice -> {
                        // Click listener for notices if needed in the future
                        // Can show full notice details in a dialog
                    });
                    recyclerNotices.setAdapter(noticeAdapter);
                } else {
                    noticeAdapter.updateNotices(notices);
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(NoticesActivity.this, "Failed to load notices: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadNotices();
    }
}
