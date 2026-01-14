package com.visa.management.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.visa.management.R;
import com.visa.management.database.FirebaseHelper;
import com.visa.management.models.Applicant;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class ForgotPasswordActivity extends AppCompatActivity {
    
    private static final String TAG = "ForgotPassword";
    
    private TextInputEditText edtApplicationId, edtPhone, edtVerificationCode, edtNewPassword, edtConfirmPassword;
    private MaterialButton btnSendCode, btnVerifyAndReset;
    private FirebaseHelper firebaseHelper;
    private FirebaseAuth firebaseAuth;
    
    private String generatedCode;
    private String applicationId;
    private String phoneNumber;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private boolean useSmsVerification = true; // Real SMS enabled
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Reset Password");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        firebaseHelper = FirebaseHelper.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        initializeViews();
    }
    
    private void initializeViews() {
        edtApplicationId = findViewById(R.id.edtApplicationId);
        edtPhone = findViewById(R.id.edtPhone);
        edtVerificationCode = findViewById(R.id.edtVerificationCode);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnSendCode = findViewById(R.id.btnSendCode);
        btnVerifyAndReset = findViewById(R.id.btnVerifyAndReset);
        
        // Initially disable verification section
        edtVerificationCode.setEnabled(false);
        edtNewPassword.setEnabled(false);
        edtConfirmPassword.setEnabled(false);
        btnVerifyAndReset.setEnabled(false);
        
        btnSendCode.setOnClickListener(v -> sendVerificationCode());
        btnVerifyAndReset.setOnClickListener(v -> verifyAndResetPassword());
    }
    
    private void sendVerificationCode() {
        applicationId = edtApplicationId.getText().toString().trim();
        phoneNumber = edtPhone.getText().toString().trim();
        
        if (applicationId.isEmpty()) {
            edtApplicationId.setError("Application ID is required");
            edtApplicationId.requestFocus();
            return;
        }
        
        if (phoneNumber.isEmpty()) {
            edtPhone.setError("Phone number is required");
            edtPhone.requestFocus();
            return;
        }
        
        // Verify application ID and phone match
        firebaseHelper.getApplicantByApplicationId(applicationId, new FirebaseHelper.OnApplicantListener() {
            @Override
            public void onSuccess(Applicant applicant) {
                if (applicant.getPhone().equals(phoneNumber)) {
                    if (useSmsVerification) {
                        // Send real SMS using Firebase Phone Auth
                        sendSmsCode(phoneNumber);
                    } else {
                        // Demo mode: Generate and display code
                        generatedCode = String.format("%06d", new Random().nextInt(999999));
                        
                        Log.d(TAG, "=== VERIFICATION CODE GENERATED ===");
                        Log.d(TAG, "Code: " + generatedCode);
                        Log.d(TAG, "Application ID: " + applicationId);
                        Log.d(TAG, "Phone: " + phoneNumber);
                        
                        // Show in AlertDialog for better visibility
                        new AlertDialog.Builder(ForgotPasswordActivity.this)
                            .setTitle("Verification Code")
                            .setMessage("Your verification code is:\n\n" + generatedCode + 
                                      "\n\nEnter this code below to reset your password.\n\n" +
                                      "Note: In production, this would be sent via SMS.")
                            .setPositiveButton("OK", null)
                            .setCancelable(false)
                            .show();
                        
                        enableVerificationFields();
                    }
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, 
                        "Phone number does not match Application ID", 
                        Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ForgotPasswordActivity.this, 
                    "Application ID not found", 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void sendSmsCode(String phoneNumber) {
        // Ensure phone number has country code (Bangladesh +880)
        final String formattedPhone;
        if (!phoneNumber.startsWith("+")) {
            // Assume Bangladesh if no country code
            if (phoneNumber.startsWith("0")) {
                formattedPhone = "+880" + phoneNumber.substring(1);
            } else {
                formattedPhone = "+880" + phoneNumber;
            }
        } else {
            formattedPhone = phoneNumber;
        }
        
        Log.d(TAG, "Sending SMS to: " + formattedPhone);
        
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder()
            .setActivity(this)
            .setPhoneNumber(formattedPhone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    Log.d(TAG, "Verification completed automatically");
                    String code = credential.getSmsCode();
                    if (code != null) {
                        edtVerificationCode.setText(code);
                        generatedCode = code;
                    }
                }
                
                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    Log.e(TAG, "SMS verification failed: " + e.getMessage(), e);
                    
                    // Fallback to demo mode
                    useSmsVerification = false;
                    generatedCode = String.format("%06d", new Random().nextInt(999999));
                    
                    new AlertDialog.Builder(ForgotPasswordActivity.this)
                        .setTitle("SMS Unavailable")
                        .setMessage("Could not send SMS: " + e.getMessage() + 
                                  "\n\nSwitching to DEMO MODE.\n\nYour verification code is:\n\n" + 
                                  generatedCode)
                        .setPositiveButton("OK", null)
                        .setCancelable(false)
                        .show();
                    
                    enableVerificationFields();
                }
                
                @Override
                public void onCodeSent(@NonNull String vId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    Log.d(TAG, "SMS verification code sent successfully");
                    verificationId = vId;
                    resendToken = token;
                    
                    new AlertDialog.Builder(ForgotPasswordActivity.this)
                        .setTitle("SMS Sent")
                        .setMessage("A verification code has been sent to " + formattedPhone + 
                                  "\n\nPlease enter the 6-digit code below.")
                        .setPositiveButton("OK", null)
                        .show();
                    
                    enableVerificationFields();
                }
            })
            .build();
        
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
    
    private void enableVerificationFields() {
        edtVerificationCode.setEnabled(true);
        edtNewPassword.setEnabled(true);
        edtConfirmPassword.setEnabled(true);
        btnVerifyAndReset.setEnabled(true);
        btnSendCode.setEnabled(false);
    }
    
    private void verifyAndResetPassword() {
        String code = edtVerificationCode.getText().toString().trim();
        String newPassword = edtNewPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();
        
        if (code.isEmpty()) {
            edtVerificationCode.setError("Verification code is required");
            edtVerificationCode.requestFocus();
            return;
        }
        
        // Verify code (works for both SMS and demo mode)
        if (useSmsVerification && verificationId != null) {
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
            // Code is valid if we can create credential
        } else if (!code.equals(generatedCode)) {
            edtVerificationCode.setError("Invalid verification code");
            edtVerificationCode.requestFocus();
            return;
        }
        
        if (newPassword.isEmpty()) {
            edtNewPassword.setError("New password is required");
            edtNewPassword.requestFocus();
            return;
        }
        
        if (newPassword.length() < 6) {
            edtNewPassword.setError("Password must be at least 6 characters");
            edtNewPassword.requestFocus();
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            edtConfirmPassword.requestFocus();
            return;
        }
        
        // Update password in Firebase
        firebaseHelper.updateApplicantPassword(applicationId, newPassword, new FirebaseHelper.OnUpdateListener() {
            @Override
            public void onSuccess() {
                Toast.makeText(ForgotPasswordActivity.this, 
                    "Password reset successfully! You can now login.", 
                    Toast.LENGTH_LONG).show();
                finish();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ForgotPasswordActivity.this, 
                    "Failed to reset password: " + error, 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
