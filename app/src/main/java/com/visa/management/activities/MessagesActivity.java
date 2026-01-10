package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.visa.management.R;
import com.visa.management.adapters.MessageAdapter;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Message;
import com.visa.management.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessagesActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String applicationId;
    private RecyclerView recyclerMessages;
    private TextInputEditText edtMessage;
    private MaterialButton btnSend;
    private MessageAdapter messageAdapter;
    private String userType;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);
        
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = SessionManager.getInstance(this);
        applicationId = getIntent().getStringExtra("applicationId");
        userType = sessionManager.isAdmin() ? "Admin" : "Applicant";
        
        recyclerMessages = findViewById(R.id.recyclerMessages);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);
        
        setupRecyclerView();
        loadMessages();
        
        btnSend.setOnClickListener(v -> sendMessage());
        
        // Mark messages as read when opening the activity
        if (!sessionManager.isAdmin()) {
            dbHelper.markMessagesAsRead(applicationId, "Admin");
        }
    }
    
    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Start from bottom
        recyclerMessages.setLayoutManager(layoutManager);
    }
    
    private void loadMessages() {
        List<Map<String, String>> messagesData = dbHelper.getMessages(applicationId);
        List<Message> messages = new ArrayList<>();
        
        for (Map<String, String> data : messagesData) {
            Message msg = new Message(
                Integer.parseInt(data.get("id")),
                applicationId,
                data.get("sender_type"),
                data.get("sender_name"),
                data.get("message"),
                "1".equals(data.get("is_read")),
                data.get("created_at")
            );
            messages.add(msg);
        }
        
        if (messageAdapter == null) {
            messageAdapter = new MessageAdapter(messages, userType);
            recyclerMessages.setAdapter(messageAdapter);
        } else {
            messageAdapter.updateMessages(messages);
        }
        
        // Scroll to bottom
        if (messages.size() > 0) {
            recyclerMessages.scrollToPosition(messages.size() - 1);
        }
    }
    
    private void sendMessage() {
        String message = edtMessage.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String senderType = sessionManager.isAdmin() ? "Admin" : "Applicant";
        String senderName = sessionManager.isAdmin() ? sessionManager.getUsername() : sessionManager.getApplicantName();
        
        long result = dbHelper.sendMessage(applicationId, senderType, senderName, message);
        
        if (result > 0) {
            edtMessage.setText("");
            loadMessages();
        } else {
            Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
    }
}
