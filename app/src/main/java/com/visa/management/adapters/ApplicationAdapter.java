package com.visa.management.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.database.DatabaseHelper;
import com.visa.management.models.Applicant;

import java.util.ArrayList;
import java.util.List;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {
    
    private Context context;
    private List<Applicant> applications;
    private List<Applicant> applicationsFiltered;
    private DatabaseHelper dbHelper;
    private String adminUsername;
    private OnDataChangedListener listener;
    
    public interface OnDataChangedListener {
        void onDataChanged();
    }
    
    public ApplicationAdapter(Context context, String adminUsername, OnDataChangedListener listener) {
        this.context = context;
        this.adminUsername = adminUsername;
        this.listener = listener;
        this.applications = new ArrayList<>();
        this.applicationsFiltered = new ArrayList<>();
        this.dbHelper = DatabaseHelper.getInstance(context);
    }
    
    public void setApplications(List<Applicant> applications) {
        this.applications = applications;
        this.applicationsFiltered = new ArrayList<>(applications);
        notifyDataSetChanged();
    }
    
    public void filter(String status) {
        applicationsFiltered.clear();
        if (status.equals("All")) {
            applicationsFiltered.addAll(applications);
        } else {
            for (Applicant app : applications) {
                if (app.getStatus().equals(status)) {
                    applicationsFiltered.add(app);
                }
            }
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Applicant applicant = applicationsFiltered.get(position);
        
        holder.txtApplicationId.setText(applicant.getApplicationId());
        holder.txtApplicantName.setText(applicant.getFullName());
        holder.txtVisaType.setText(applicant.getVisaType() + " Visa");
        holder.txtNationality.setText(applicant.getNationality());
        holder.txtStatus.setText(applicant.getStatus());
        holder.txtSubmissionDate.setText("Submitted: " + 
                (applicant.getCreatedAt() != null ? applicant.getCreatedAt().substring(0, 10) : "N/A"));
        
        // Set status color
        int statusColor;
        switch (applicant.getStatus()) {
            case "Approved":
                statusColor = context.getResources().getColor(R.color.status_approved);
                break;
            case "Rejected":
                statusColor = context.getResources().getColor(R.color.status_rejected);
                break;
            default:
                statusColor = context.getResources().getColor(R.color.status_processing);
        }
        holder.txtStatus.setBackgroundColor(statusColor);
        
        // Enable/disable action buttons based on status
        boolean isProcessing = applicant.getStatus().equals("Processing");
        holder.btnApprove.setEnabled(isProcessing);
        holder.btnReject.setEnabled(isProcessing);
        
        // Set button click listeners
        holder.btnView.setOnClickListener(v -> {
            // View application details
            Toast.makeText(context, "View details for " + applicant.getApplicationId(), 
                    Toast.LENGTH_SHORT).show();
        });
        
        holder.btnApprove.setOnClickListener(v -> {
            showApprovalDialog(applicant);
        });
        
        holder.btnReject.setOnClickListener(v -> {
            showRejectionDialog(applicant);
        });
    }
    
    @Override
    public int getItemCount() {
        return applicationsFiltered.size();
    }
    
    private void showApprovalDialog(Applicant applicant) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Approve Application");
        builder.setMessage(context.getString(R.string.msg_enter_visa_duration));
        
        final EditText input = new EditText(context);
        input.setHint("e.g., 30 days, 6 months, 1 year");
        builder.setView(input);
        
        builder.setPositiveButton("Approve", (dialog, which) -> {
            String visaDuration = input.getText().toString().trim();
            if (visaDuration.isEmpty()) {
                Toast.makeText(context, "Please enter visa duration", Toast.LENGTH_SHORT).show();
                return;
            }
            
            boolean success = dbHelper.approveApplication(
                    applicant.getApplicationId(), visaDuration, adminUsername);
            
            if (success) {
                Toast.makeText(context, context.getString(R.string.msg_approval_success), 
                        Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onDataChanged();
            } else {
                Toast.makeText(context, "Error approving application", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showRejectionDialog(Applicant applicant) {
        new AlertDialog.Builder(context)
                .setTitle("Reject Application")
                .setMessage(context.getString(R.string.msg_confirm_rejection))
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    boolean success = dbHelper.rejectApplication(applicant.getApplicationId());
                    
                    if (success) {
                        Toast.makeText(context, context.getString(R.string.msg_rejection_success), 
                                Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onDataChanged();
                    } else {
                        Toast.makeText(context, "Error rejecting application", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtApplicationId, txtApplicantName, txtVisaType, 
                txtNationality, txtStatus, txtSubmissionDate;
        MaterialButton btnView, btnApprove, btnReject;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtApplicationId = itemView.findViewById(R.id.txtApplicationId);
            txtApplicantName = itemView.findViewById(R.id.txtApplicantName);
            txtVisaType = itemView.findViewById(R.id.txtVisaType);
            txtNationality = itemView.findViewById(R.id.txtNationality);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtSubmissionDate = itemView.findViewById(R.id.txtSubmissionDate);
            btnView = itemView.findViewById(R.id.btnView);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
