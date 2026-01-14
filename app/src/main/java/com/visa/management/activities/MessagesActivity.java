package com.visa.management.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.ListenerRegistration;
import com.visa.management.R;
import com.visa.management.adapters.MessageAdapter;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Message;
import com.visa.management.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class MessagesActivity extends AppCompatActivity {
    
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private String applicationId;
    private RecyclerView recyclerMessages;
    private TextInputEditText edtMessage;
    private MaterialButton btnSend;
    private MessageAdapter messageAdapter;
    private String userType;
    private ListenerRegistration messagesRegistration;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);
        
        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = SessionManager.getInstance(this);
        applicationId = getIntent().getStringExtra("applicationId");
        
        if (applicationId == null || applicationId.isEmpty()) {
            Toast.makeText(this, "Invalid application ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        userType = sessionManager.isAdminLoggedIn() ? "Admin" : "Applicant";
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Messages - " + applicationId);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        recyclerMessages = findViewById(R.id.recyclerMessages);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);
        
        setupRecyclerView();
        
        btnSend.setOnClickListener(v -> sendMessage());
    }
    
    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Start from bottom
        recyclerMessages.setLayoutManager(layoutManager);
        messageAdapter = new MessageAdapter(new ArrayList<>(), userType);
        recyclerMessages.setAdapter(messageAdapter);
    }

    private void startMessageListener() {
        stopMessageListener();
        messagesRegistration = firebaseHelper.listenToMessages(applicationId, new FirebaseHelper.OnMessagesListener() {
            @Override
            public void onSuccess(List<Message> messages) {
                messageAdapter.updateMessages(messages);
                if (!messages.isEmpty()) {
                    recyclerMessages.scrollToPosition(messages.size() - 1);
                }
                markThreadAsRead();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(MessagesActivity.this, "Failed to load messages: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void stopMessageListener() {
        if (messagesRegistration != null) {
            messagesRegistration.remove();
            messagesRegistration = null;
        }
    }

    private void markThreadAsRead() {
        String senderTypeToMark = sessionManager.isAdminLoggedIn() ? "Applicant" : "Admin";
        firebaseHelper.markMessagesAsRead(applicationId, senderTypeToMark, null);
    }
    
    @Override
    protected void onStart() {
        super.onStart();
        startMessageListener();
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopMessageListener();
    }
    
    private void sendMessage() {
        String message = edtMessage.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String senderType = sessionManager.isAdminLoggedIn() ? "Admin" : "Applicant";
        String senderName;
        if (sessionManager.isAdminLoggedIn()) {
            senderName = sessionManager.getUsername();
        } else {
            String applicantName = sessionManager.getApplicantName();
            senderName = applicantName != null ? applicantName : "Applicant";
        }
        
        firebaseHelper.sendMessage(applicationId, senderType, senderName, message, new FirebaseHelper.OnInsertListener() {
            @Override
            public void onSuccess(String documentId) {
                edtMessage.setText("");
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(MessagesActivity.this, "Failed to send message: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
}
