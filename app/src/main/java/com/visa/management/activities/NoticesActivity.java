package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.visa.management.R;
import com.visa.management.adapters.NoticeAdapter;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Notice;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoticesActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerNotices;
    private String country;
    private NoticeAdapter noticeAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notices);
        
        dbHelper = DatabaseHelper.getInstance(this);
        country = getIntent().getStringExtra("country");
        
        recyclerNotices = findViewById(R.id.recyclerNotices);
        recyclerNotices.setLayoutManager(new LinearLayoutManager(this));
        
        loadNotices();
    }
    
    private void loadNotices() {
        List<Map<String, String>> noticesData = dbHelper.getNotices(country);
        List<Notice> notices = new ArrayList<>();
        
        for (Map<String, String> data : noticesData) {
            Notice notice = new Notice(
                Integer.parseInt(data.get("id")),
                data.get("title"),
                data.get("content"),
                data.get("country"),
                data.get("posted_by"),
                data.get("created_at")
            );
            notices.add(notice);
        }
        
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
    protected void onResume() {
        super.onResume();
        loadNotices();
    }
}
