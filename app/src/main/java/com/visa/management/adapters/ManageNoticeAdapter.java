package com.visa.management.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.visa.management.R;
import com.visa.management.models.Notice;
import java.util.List;

public class ManageNoticeAdapter extends RecyclerView.Adapter<ManageNoticeAdapter.NoticeViewHolder> {
    
    private List<Notice> notices;
    private OnNoticeActionListener listener;
    private String adminUsername;
    
    public interface OnNoticeActionListener {
        void onEditNotice(Notice notice);
        void onDeleteNotice(Notice notice);
    }
    
    public ManageNoticeAdapter(List<Notice> notices, OnNoticeActionListener listener, String adminUsername) {
        this.notices = notices;
        this.listener = listener;
        this.adminUsername = adminUsername;
    }
    
    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_notice, parent, false);
        return new NoticeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice notice = notices.get(position);
        
        holder.txtNoticeTitle.setText(notice.getTitle());
        holder.txtNoticeContent.setText(notice.getContent());
        holder.txtNoticeDate.setText(notice.getCreatedAt());
        holder.txtPostedBy.setText("Posted by: " + notice.getPostedBy());
        
        // Show country or "All Countries"
        String countryText = notice.getCountry() != null ? notice.getCountry() : "All Countries";
        holder.txtCountry.setText("Scope: " + countryText);
        
        // Only show edit/delete buttons if this admin posted the notice
        boolean canModify = adminUsername != null && adminUsername.equals(notice.getPostedBy());
        holder.btnEdit.setVisibility(canModify ? View.VISIBLE : View.GONE);
        holder.btnDelete.setVisibility(canModify ? View.VISIBLE : View.GONE);
        
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditNotice(notice);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteNotice(notice);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return notices.size();
    }
    
    public void updateNotices(List<Notice> newNotices) {
        this.notices = newNotices;
        notifyDataSetChanged();
    }
    
    static class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView txtNoticeTitle;
        TextView txtNoticeContent;
        TextView txtNoticeDate;
        TextView txtPostedBy;
        TextView txtCountry;
        ImageButton btnEdit;
        ImageButton btnDelete;
        
        NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNoticeTitle = itemView.findViewById(R.id.txtNoticeTitle);
            txtNoticeContent = itemView.findViewById(R.id.txtNoticeContent);
            txtNoticeDate = itemView.findViewById(R.id.txtNoticeDate);
            txtPostedBy = itemView.findViewById(R.id.txtPostedBy);
            txtCountry = itemView.findViewById(R.id.txtCountry);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
