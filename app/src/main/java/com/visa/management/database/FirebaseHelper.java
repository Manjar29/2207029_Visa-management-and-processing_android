package com.visa.management.database;

import android.util.Log;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.visa.management.models.Admin;
import com.visa.management.models.Applicant;
import com.visa.management.models.Message;
import com.visa.management.models.Notice;
import com.visa.management.models.VisaApplication;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    private static FirebaseHelper instance;
    private final FirebaseFirestore db;
    private static final String DATE_TIME_PATTERN = "dd MMM yyyy, hh:mm a";
    
    // Collection names
    private static final String COLLECTION_ADMINS = "admins";
    private static final String COLLECTION_APPLICANTS = "applicants";
    private static final String COLLECTION_VISA_DETAILS = "visa_details";
    private static final String COLLECTION_MESSAGES = "messages";
    private static final String COLLECTION_NOTICES = "notices";
    
    public FirebaseHelper() {
        db = FirebaseFirestore.getInstance();
        initializeDefaultAdmins();
    }
    
    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }
    
    // ==================== ADMIN METHODS ====================
    
    private void initializeDefaultAdmins() {
        String[][] admins = {
            {"admin_india", "india123", "India"},
            {"admin_bangladesh", "bangladesh123", "Bangladesh"},
            {"admin_japan", "japan123", "Japan"},
            {"admin_usa", "usa123", "USA"}
        };
        
        for (String[] admin : admins) {
            Map<String, Object> adminData = new HashMap<>();
            adminData.put("username", admin[0]);
            adminData.put("password", admin[1]);
            adminData.put("country", admin[2]);
            adminData.put("createdAt", FieldValue.serverTimestamp());
            
            db.collection(COLLECTION_ADMINS).document(admin[0])
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        db.collection(COLLECTION_ADMINS).document(admin[0]).set(adminData);
                    }
                });
        }
    }
    
    public void verifyAdminLogin(String username, String password, OnAdminLoginListener listener) {
        db.collection(COLLECTION_ADMINS)
            .document(username)
            .get()
            .addOnSuccessListener(document -> {
                if (document.exists() && password.equals(document.getString("password"))) {
                    Admin admin = new Admin(
                        document.getString("username"),
                        document.getString("password"),
                        document.getString("country")
                    );
                    listener.onSuccess(admin);
                } else {
                    listener.onFailure("Invalid credentials");
                }
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public interface OnAdminLoginListener {
        void onSuccess(Admin admin);
        void onFailure(String error);
    }
    
    // ==================== APPLICANT METHODS ====================
    
    public void verifyApplicantLogin(String applicationId, String password, OnApplicantLoginListener listener) {
        db.collection(COLLECTION_APPLICANTS)
            .document(applicationId)
            .get()
            .addOnSuccessListener(document -> {
                if (!document.exists()) {
                    Log.d(TAG, "Application ID not found: " + applicationId);
                    listener.onFailure("Application ID not found");
                    return;
                }
                
                String storedPassword = document.getString("password");
                if (storedPassword == null) {
                    Log.e(TAG, "No password stored for application: " + applicationId);
                    listener.onFailure("Account error. Please contact support.");
                    return;
                }
                
                if (password.equals(storedPassword)) {
                    Applicant applicant = documentToApplicant(document);
                    if (applicant.getFirstName() == null || applicant.getLastName() == null) {
                        Log.e(TAG, "Missing name data for application: " + applicationId);
                    }
                    listener.onSuccess(applicant);
                } else {
                    Log.d(TAG, "Password mismatch for application: " + applicationId);
                    listener.onFailure("Incorrect password");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Login error for " + applicationId + ": " + e.getMessage());
                listener.onFailure("Connection error: " + e.getMessage());
            });
    }
    
    public void insertApplicant(Applicant applicant, OnInsertListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("applicationId", applicant.getApplicationId());
        data.put("password", applicant.getPassword());
        data.put("firstName", applicant.getFirstName());
        data.put("lastName", applicant.getLastName());
        data.put("nationalId", applicant.getNationalId());
        data.put("nationality", applicant.getNationality());
        data.put("passport", applicant.getPassport());
        data.put("email", applicant.getEmail());
        data.put("phone", applicant.getPhone());
        data.put("address", applicant.getAddress());
        data.put("country", applicant.getCountry());
        data.put("visaType", applicant.getVisaType());
        data.put("status", "Processing");
        data.put("travelHistory", applicant.getTravelHistory() != null ? applicant.getTravelHistory() : "");
        data.put("createdAt", FieldValue.serverTimestamp());
        
        // Add document URLs if available
        if (applicant.getPassportDocUrl() != null) {
            data.put("passportDocUrl", applicant.getPassportDocUrl());
        }
        if (applicant.getPhotoUrl() != null) {
            data.put("photoUrl", applicant.getPhotoUrl());
        }
        if (applicant.getOtherDocUrl() != null) {
            data.put("otherDocUrl", applicant.getOtherDocUrl());
        }
        
        db.collection(COLLECTION_APPLICANTS)
            .document(applicant.getApplicationId())
            .set(data)
            .addOnSuccessListener(aVoid -> listener.onSuccess(applicant.getApplicationId()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void getApplicantByApplicationId(String applicationId, OnApplicantListener listener) {
        db.collection(COLLECTION_APPLICANTS)
            .document(applicationId)
            .get()
            .addOnSuccessListener(document -> {
                if (document.exists()) {
                    listener.onSuccess(documentToApplicant(document));
                } else {
                    listener.onFailure("Applicant not found");
                }
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void getApplicationsByCountry(String country, OnApplicationsListener listener) {
        db.collection(COLLECTION_APPLICANTS)
            .whereEqualTo("country", country)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<VisaApplication> applications = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    applications.add(documentToVisaApplication(doc));
                }
                listener.onSuccess(applications);
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void approveApplication(String applicationId, String visaDuration, String approvedBy, OnUpdateListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Approved");
        updates.put("visaDuration", visaDuration);
        updates.put("approvedBy", approvedBy);
        updates.put("approvalDate", FieldValue.serverTimestamp());
        
        db.collection(COLLECTION_APPLICANTS)
            .document(applicationId)
            .update(updates)
            .addOnSuccessListener(aVoid -> listener.onSuccess())
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void checkIfBannedFromCountry(String nationalId, String passport, String country, OnBanCheckListener listener) {
        Log.d(TAG, "Checking ban status - NID: " + nationalId + ", Passport: " + passport + ", Country: " + country);
        
        db.collection(COLLECTION_APPLICANTS)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                boolean isBanned = false;
                String banMessage = "";
                
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    String docNationalId = doc.getString("nationalId");
                    String docPassport = doc.getString("passport");
                    String docCountry = doc.getString("country");
                    String docStatus = doc.getString("status");
                    String bannedUntil = doc.getString("bannedUntil");
                    
                    // Check if same person (NID or Passport match) and same country
                    boolean samePerson = (docNationalId != null && docNationalId.equalsIgnoreCase(nationalId)) ||
                                        (docPassport != null && docPassport.equalsIgnoreCase(passport));
                    boolean sameCountry = docCountry != null && docCountry.equals(country);
                    boolean isRejected = "Rejected".equals(docStatus);
                    
                    if (samePerson && sameCountry && isRejected && bannedUntil != null && !bannedUntil.isEmpty()) {
                        // Check if ban is still active
                        if (bannedUntil.equals("Permanent")) {
                            isBanned = true;
                            banMessage = "You are permanently banned from applying to " + country + 
                                       ". Previous application was rejected and banned.";
                            Log.d(TAG, "Permanent ban found for " + country);
                            break;
                        } else {
                            // Check if date ban is still active
                            try {
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
                                java.util.Date banDate = sdf.parse(bannedUntil);
                                java.util.Date today = new java.util.Date();
                                
                                if (banDate != null && banDate.after(today)) {
                                    isBanned = true;
                                    banMessage = "You are banned from applying to " + country + 
                                               " until " + bannedUntil + 
                                               ". Previous application was rejected and temporarily banned.";
                                    Log.d(TAG, "Active temporary ban found until: " + bannedUntil);
                                    break;
                                } else {
                                    Log.d(TAG, "Ban expired on: " + bannedUntil);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing ban date: " + e.getMessage());
                            }
                        }
                    }
                }
                
                listener.onCheckComplete(isBanned, banMessage);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to check ban status: " + e.getMessage(), e);
                listener.onCheckFailed(e.getMessage());
            });
    }
    
    public void rejectApplicationWithReason(String applicationId, String reason, String rejectedBy, String banDuration, OnUpdateListener listener) {
        Log.d(TAG, "Rejecting application: " + applicationId + ", Ban: " + banDuration);
        
        Map<String, Object> applicantUpdates = new HashMap<>();
        applicantUpdates.put("status", "Rejected");
        applicantUpdates.put("rejectionReason", reason);
        applicantUpdates.put("rejectedBy", rejectedBy);
        applicantUpdates.put("rejectionDate", FieldValue.serverTimestamp());
        
        // Add ban duration if specified
        if (banDuration != null && !banDuration.isEmpty()) {
            applicantUpdates.put("bannedUntil", banDuration);
            Log.d(TAG, "Setting ban until: " + banDuration);
        } else {
            applicantUpdates.put("bannedUntil", null);
            Log.d(TAG, "No ban applied");
        }
        
        Map<String, Object> visaUpdates = new HashMap<>();
        visaUpdates.put("status", "Rejected");
        visaUpdates.put("rejectionReason", reason);
        visaUpdates.put("rejectedBy", rejectedBy);
        
        // Update applicant document
        db.collection(COLLECTION_APPLICANTS)
            .document(applicationId)
            .update(applicantUpdates)
            .addOnSuccessListener(aVoid -> {
                // Also update visa_details document
                db.collection(COLLECTION_VISA_DETAILS)
                    .whereEqualTo("applicationId", applicationId)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty()) {
                            querySnapshot.getDocuments().get(0).getReference()
                                .update(visaUpdates)
                                .addOnSuccessListener(aVoid2 -> {
                                    Log.d(TAG, "Application rejected successfully");
                                    listener.onSuccess();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to update visa_details: " + e.getMessage());
                                    listener.onSuccess(); // Still count as success since applicant was updated
                                });
                        } else {
                            Log.d(TAG, "No visa_details found, rejection complete");
                            listener.onSuccess();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to query visa_details: " + e.getMessage());
                        listener.onSuccess(); // Still count as success since applicant was updated
                    });
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to reject application: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }
    
    // ==================== VISA DETAILS METHODS ====================
    
    public void insertVisaDetails(String applicationId, Map<String, String> details, OnInsertListener listener) {
        Map<String, Object> data = new HashMap<>(details);
        data.put("applicationId", applicationId);
        data.put("createdAt", FieldValue.serverTimestamp());
        
        db.collection(COLLECTION_VISA_DETAILS)
            .add(data)
            .addOnSuccessListener(docRef -> listener.onSuccess(docRef.getId()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    // ==================== TRAVEL HISTORY METHODS ====================
    
    public void getTravelHistory(String nationalId, String passport, String country, OnTravelHistoryListener listener) {
        db.collection(COLLECTION_APPLICANTS)
            .whereEqualTo("nationalId", nationalId)
            .whereEqualTo("passport", passport)
            .whereEqualTo("country", country)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<Applicant> history = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    history.add(documentToApplicant(doc));
                }
                listener.onSuccess(history);
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    // ==================== MESSAGE METHODS ====================
    
    public void sendMessage(String applicationId, String senderType, String senderName, String message, OnInsertListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("applicationId", applicationId);
        data.put("senderType", senderType);
        data.put("senderName", senderName);
        data.put("message", message);
        data.put("isRead", false);
        data.put("createdAt", FieldValue.serverTimestamp());
        
        db.collection(COLLECTION_MESSAGES)
            .add(data)
            .addOnSuccessListener(docRef -> listener.onSuccess(docRef.getId()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void getMessages(String applicationId, OnMessagesListener listener) {
        db.collection(COLLECTION_MESSAGES)
            .whereEqualTo("applicationId", applicationId)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<Message> messages = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    messages.add(documentToMessage(doc));
                }
                listener.onSuccess(messages);
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public ListenerRegistration listenToMessages(String applicationId, OnMessagesListener listener) {
        Log.d(TAG, "Setting up message listener for: " + applicationId);
        return db.collection(COLLECTION_MESSAGES)
            .whereEqualTo("applicationId", applicationId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null) {
                    Log.e(TAG, "Message listener error: " + error.getMessage(), error);
                    listener.onFailure(error.getMessage());
                    return;
                }

                if (snapshot == null) {
                    Log.d(TAG, "Snapshot is null, returning empty list");
                    listener.onSuccess(new ArrayList<>());
                    return;
                }

                List<Message> messages = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    messages.add(documentToMessage(doc));
                }
                // Sort manually by timestamp
                Collections.sort(messages, (m1, m2) -> {
                    long t1 = m1.getTimestampMillis();
                    long t2 = m2.getTimestampMillis();
                    return Long.compare(t1, t2);
                });
                Log.d(TAG, "Loaded " + messages.size() + " messages");
                listener.onSuccess(messages);
            });
    }
    
    public void markMessagesAsRead(String applicationId, String senderType, OnUpdateListener listener) {
        db.collection(COLLECTION_MESSAGES)
            .whereEqualTo("applicationId", applicationId)
            .whereEqualTo("senderType", senderType)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    doc.getReference().update("isRead", true);
                }
                if (listener != null) {
                    listener.onSuccess();
                }
            })
            .addOnFailureListener(e -> {
                if (listener != null) {
                    listener.onFailure(e.getMessage());
                }
            });
    }
    
    // ==================== NOTICE METHODS ====================
    
    public void postNotice(String title, String content, String country, String postedBy, OnInsertListener listener) {
        Log.d(TAG, "Posting notice - Title: " + title + ", Country: " + country + ", PostedBy: " + postedBy);
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("content", content);
        data.put("country", country);
        data.put("postedBy", postedBy);
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        
        db.collection(COLLECTION_NOTICES)
            .add(data)
            .addOnSuccessListener(docRef -> {
                Log.d(TAG, "Notice posted successfully with ID: " + docRef.getId());
                listener.onSuccess(docRef.getId());
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to post notice: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }

    public void updateNotice(String documentId, String title, String content, OnUpdateListener listener) {
        Log.d(TAG, "Updating notice: " + documentId);
        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("content", content);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        
        db.collection(COLLECTION_NOTICES)
            .document(documentId)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Notice updated successfully");
                listener.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to update notice: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }

    public void deleteNotice(String documentId, OnUpdateListener listener) {
        Log.d(TAG, "Deleting notice: " + documentId);
        db.collection(COLLECTION_NOTICES)
            .document(documentId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Notice deleted successfully");
                listener.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to delete notice: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }
    
    public void getNotices(String country, OnNoticesListener listener) {
        Log.d(TAG, "Loading notices for country: " + country);
        db.collection(COLLECTION_NOTICES)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<Notice> notices = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    String noticeCountry = doc.getString("country");
                    if (noticeCountry == null || noticeCountry.isEmpty() || noticeCountry.equals(country)) {
                        notices.add(documentToNotice(doc));
                    }
                }
                // Sort in-memory by createdAtMillis descending
                Collections.sort(notices, (a, b) -> Long.compare(b.getCreatedAtMillis(), a.getCreatedAtMillis()));
                Log.d(TAG, "Loaded " + notices.size() + " notices");
                listener.onSuccess(notices);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to load notices: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }
    
    // Get notices by specific country
    public void getNoticesByCountry(String country, OnNoticesLoadedListener listener) {
        Log.d(TAG, "Loading notices by country: " + country);
        db.collection(COLLECTION_NOTICES)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<Notice> notices = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    String noticeCountry = doc.getString("country");
                    if (noticeCountry == null || noticeCountry.isEmpty() || noticeCountry.equals(country)) {
                        notices.add(documentToNotice(doc));
                    }
                }
                // Sort in-memory by createdAtMillis descending
                Collections.sort(notices, (a, b) -> Long.compare(b.getCreatedAtMillis(), a.getCreatedAtMillis()));
                Log.d(TAG, "Loaded " + notices.size() + " notices for country");
                listener.onNoticesLoaded(notices);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to load notices by country: " + e.getMessage(), e);
                listener.onNoticesLoaded(new ArrayList<>());
            });
    }
    
    // ==================== ADMIN PROFILE METHODS ====================
    
    public void getAdminByUsername(String username, OnAdminLoadListener listener) {
        db.collection(COLLECTION_ADMINS)
            .document(username)
            .get()
            .addOnSuccessListener(document -> {
                if (document.exists()) {
                    Admin admin = new Admin(
                        document.getString("username"),
                        document.getString("password"),
                        document.getString("country")
                    );
                    admin.setNickname(document.getString("nickname"));
                    admin.setProfilePicUrl(document.getString("profilePicUrl"));
                    listener.onSuccess(admin);
                } else {
                    listener.onFailure("Admin not found");
                }
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    public void updateAdminProfile(String username, String nickname, String profilePicUrl, OnUpdateListener listener) {
        Log.d(TAG, "Updating admin profile - Username: " + username + ", Nickname: " + nickname);
        Map<String, Object> updates = new HashMap<>();
        updates.put("nickname", nickname);
        if (profilePicUrl != null && !profilePicUrl.isEmpty()) {
            updates.put("profilePicUrl", profilePicUrl);
            Log.d(TAG, "Updating profile picture (" + profilePicUrl.length() + " chars)");
        }
        
        db.collection(COLLECTION_ADMINS)
            .document(username)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Admin profile updated successfully");
                listener.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to update admin profile: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }
    
    public void updateAdminPassword(String username, String newPassword, OnUpdateListener listener) {
        Log.d(TAG, "Updating admin password for: " + username);
        db.collection(COLLECTION_ADMINS)
            .document(username)
            .update("password", newPassword)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Admin password updated successfully");
                listener.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to update admin password: " + e.getMessage(), e);
                listener.onFailure(e.getMessage());
            });
    }
    
    // ==================== APPLICANT PASSWORD RESET ====================
    
    public void updateApplicantPassword(String applicationId, String newPassword, OnUpdateListener listener) {
        db.collection(COLLECTION_APPLICANTS)
            .document(applicationId)
            .update("password", newPassword)
            .addOnSuccessListener(aVoid -> listener.onSuccess())
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
    
    // ==================== HELPER METHODS ====================

    private Notice documentToNotice(DocumentSnapshot doc) {
        long createdMillis = getTimestampMillis(doc, "createdAt");
        Notice notice = new Notice(
            doc.getId().hashCode(),
            doc.getString("title"),
            doc.getString("content"),
            doc.getString("country"),
            doc.getString("postedBy"),
            formatTimestamp(doc, "createdAt")
        );
        notice.setDocumentId(doc.getId());
        notice.setCreatedAtMillis(createdMillis);
        return notice;
    }

    private Applicant documentToApplicant(DocumentSnapshot doc) {
        Applicant applicant = new Applicant();
        applicant.setApplicationId(doc.getString("applicationId"));
        applicant.setPassword(doc.getString("password"));
        applicant.setFirstName(doc.getString("firstName"));
        applicant.setLastName(doc.getString("lastName"));
        applicant.setNationalId(doc.getString("nationalId"));
        applicant.setNationality(doc.getString("nationality"));
        applicant.setPassport(doc.getString("passport"));
        applicant.setEmail(doc.getString("email"));
        applicant.setPhone(doc.getString("phone"));
        applicant.setAddress(doc.getString("address"));
        applicant.setCountry(doc.getString("country"));
        applicant.setVisaType(doc.getString("visaType"));
        applicant.setStatus(doc.getString("status") != null ? doc.getString("status") : "Processing");
        applicant.setVisaDuration(doc.getString("visaDuration"));
        applicant.setApprovedBy(doc.getString("approvedBy"));
        applicant.setRejectionReason(doc.getString("rejectionReason"));
        applicant.setRejectedBy(doc.getString("rejectedBy"));
        applicant.setBannedUntil(doc.getString("bannedUntil"));
        applicant.setTravelHistory(doc.getString("travelHistory"));
        applicant.setPassportDocUrl(doc.getString("passportDocUrl"));
        applicant.setPhotoUrl(doc.getString("photoUrl"));
        applicant.setOtherDocUrl(doc.getString("otherDocUrl"));
        applicant.setCreatedAt(formatTimestamp(doc, "createdAt"));
        applicant.setApprovalDate(formatTimestamp(doc, "approvalDate"));
        return applicant;
    }
    
    private VisaApplication documentToVisaApplication(DocumentSnapshot doc) {
        VisaApplication visaApp = new VisaApplication(doc.getString("applicationId"));
        
        // Add all details to the application
        visaApp.addDetail("full_name", doc.getString("firstName") + " " + doc.getString("lastName"));
        visaApp.addDetail("nationality", doc.getString("nationality"));
        visaApp.addDetail("passport", doc.getString("passport"));
        visaApp.addDetail("email", doc.getString("email"));
        visaApp.addDetail("phone", doc.getString("phone"));
        visaApp.addDetail("visa_type", doc.getString("visaType"));
        visaApp.addDetail("status", doc.getString("status"));
        visaApp.addDetail("created_at", formatTimestamp(doc, "createdAt"));
        visaApp.addDetail("approval_date", formatTimestamp(doc, "approvalDate"));
        visaApp.addDetail("visa_duration", doc.getString("visaDuration"));
        visaApp.addDetail("approved_by", doc.getString("approvedBy"));
        visaApp.addDetail("rejection_reason", doc.getString("rejectionReason"));
        visaApp.addDetail("rejected_by", doc.getString("rejectedBy"));
        
        return visaApp;
    }

    private Message documentToMessage(DocumentSnapshot doc) {
        Message message = new Message(
            doc.getId().hashCode(),
            doc.getString("applicationId"),
            doc.getString("senderType"),
            doc.getString("senderName"),
            doc.getString("message"),
            doc.getBoolean("isRead") != null ? doc.getBoolean("isRead") : false,
            formatTimestamp(doc, "createdAt")
        );
        message.setTimestampMillis(getTimestampMillis(doc, "createdAt"));
        return message;
    }

    private String formatTimestamp(DocumentSnapshot doc, String field) {
        if (doc.getTimestamp(field) == null) {
            return "";
        }
        return formatDate(doc.getTimestamp(field).toDate());
    }

    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(DATE_TIME_PATTERN, Locale.getDefault()).format(date);
    }

    private long getTimestampMillis(DocumentSnapshot doc, String field) {
        return doc.getTimestamp(field) != null ? doc.getTimestamp(field).toDate().getTime() : 0L;
    }
    
    // ==================== CALLBACK INTERFACES ====================
    
    public interface OnApplicantLoginListener {
        void onSuccess(Applicant applicant);
        void onFailure(String error);
    }
    
    public interface OnInsertListener {
        void onSuccess(String id);
        void onFailure(String error);
    }
    
    public interface OnUpdateListener {
        void onSuccess();
        void onFailure(String error);
    }
    
    public interface OnApplicantListener {
        void onSuccess(Applicant applicant);
        void onFailure(String error);
    }
    
    public interface OnApplicationsListener {
        void onSuccess(List<VisaApplication> applications);
        void onFailure(String error);
    }
    
    public interface OnMessagesListener {
        void onSuccess(List<Message> messages);
        void onFailure(String error);
    }
    
    public interface OnNoticesListener {
        void onSuccess(List<Notice> notices);
        void onFailure(String error);
    }
    
    public interface OnNoticesLoadedListener {
        void onNoticesLoaded(List<Notice> notices);
        void onError(String error);
    }
    
    public interface OnBanCheckListener {
        void onCheckComplete(boolean isBanned, String banMessage);
        void onCheckFailed(String error);
    }
    
    public interface OnTravelHistoryListener {
        void onSuccess(List<Applicant> history);
        void onFailure(String error);
    }
    
    public interface OnAdminLoadListener {
        void onSuccess(Admin admin);
        void onFailure(String error);
    }
}
