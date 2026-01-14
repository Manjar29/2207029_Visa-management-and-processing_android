package com.visa.management.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.visa.management.R;
import com.visa.management.models.VisaApplication;

import java.util.ArrayList;
import java.util.List;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {
    
    private List<VisaApplication> applications;
    private OnApplicationActionListener listener;
    
    public interface OnApplicationActionListener {
        void onApprove(VisaApplication application);
        void onReject(VisaApplication application);
        void onView(VisaApplication application);
        void onMessage(VisaApplication application);
    }
    
    public ApplicationAdapter(List<VisaApplication> applications, OnApplicationActionListener listener) {
        this.applications = applications;
        this.listener = listener;
    }
    
    public void updateList(List<VisaApplication> newApplications) {
        this.applications = newApplications;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VisaApplication app = applications.get(position);
        
        holder.txtApplicationId.setText(app.getApplicationId());
        holder.txtApplicantName.setText(app.getFullName());
        holder.txtVisaType.setText(app.getVisaType());
        holder.txtNationality.setText(app.getNationality());
        holder.txtStatus.setText(app.getStatus());
        holder.txtSubmissionDate.setText(app.getCreatedAt());
        
        // Set status color
        int statusColor;
        switch (app.getStatus()) {
            case "Approved":
                statusColor = holder.itemView.getContext().getColor(R.color.status_approved);
                break;
            case "Rejected":
                statusColor = holder.itemView.getContext().getColor(R.color.status_rejected);
                break;
            default:
                statusColor = holder.itemView.getContext().getColor(R.color.status_processing);
        }
        holder.txtStatus.setTextColor(statusColor);
        
        // Enable/disable buttons based on status
        boolean isProcessing = app.getStatus().equals("Processing");
        holder.btnApprove.setEnabled(isProcessing);
        holder.btnReject.setEnabled(isProcessing);
        holder.btnApprove.setAlpha(isProcessing ? 1.0f : 0.5f);
        holder.btnReject.setAlpha(isProcessing ? 1.0f : 0.5f);
        
        // Set click listeners
        holder.btnMessage.setOnClickListener(v -> {
            if (listener != null) listener.onMessage(app);
        });
        
        holder.btnView.setOnClickListener(v -> {
            if (listener != null) listener.onView(app);
        });
        
        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null && isProcessing) listener.onApprove(app);
        });
        
        holder.btnReject.setOnClickListener(v -> {
            if (listener != null && isProcessing) listener.onReject(app);
        });
    }
    
    @Override
    public int getItemCount() {
        return applications.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtApplicationId, txtApplicantName, txtVisaType, 
                txtNationality, txtStatus, txtSubmissionDate;
        MaterialButton btnMessage, btnView, btnApprove, btnReject;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtApplicationId = itemView.findViewById(R.id.txtApplicationId);
            txtApplicantName = itemView.findViewById(R.id.txtApplicantName);
            txtVisaType = itemView.findViewById(R.id.txtVisaType);
            txtNationality = itemView.findViewById(R.id.txtNationality);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtSubmissionDate = itemView.findViewById(R.id.txtSubmissionDate);
            btnMessage = itemView.findViewById(R.id.btnMessage);
            btnView = itemView.findViewById(R.id.btnView);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
