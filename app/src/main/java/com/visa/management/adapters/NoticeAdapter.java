package com.visa.management.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.visa.management.R;
import com.visa.management.models.Notice;
import java.util.List;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {
    private List<Notice> notices;
    private OnNoticeClickListener listener;

    public interface OnNoticeClickListener {
        void onNoticeClick(Notice notice);
    }

    public NoticeAdapter(List<Notice> notices, OnNoticeClickListener listener) {
        this.notices = notices;
        this.listener = listener;
    }

    public NoticeAdapter(List<Notice> notices) {
        this.notices = notices;
        this.listener = null;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice notice = notices.get(position);
        
        holder.txtNoticeTitle.setText(notice.getTitle());
        holder.txtNoticeContent.setText(notice.getContent());
        holder.txtNoticeDate.setText(notice.getCreatedAt());
        holder.txtPostedBy.setText("Posted by: " + notice.getPostedBy());
        
        // Show country if it's country-specific
        if (notice.getCountry() != null && !notice.getCountry().isEmpty()) {
            holder.txtNoticeCountry.setVisibility(View.VISIBLE);
            holder.txtNoticeCountry.setText("Country: " + notice.getCountry());
        } else {
            holder.txtNoticeCountry.setVisibility(View.GONE);
        }
        
        // Set click listener if provided
        if (listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onNoticeClick(notice));
        }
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
        TextView txtNoticeCountry;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNoticeTitle = itemView.findViewById(R.id.txtNoticeTitle);
            txtNoticeContent = itemView.findViewById(R.id.txtNoticeContent);
            txtNoticeDate = itemView.findViewById(R.id.txtNoticeDate);
            txtPostedBy = itemView.findViewById(R.id.txtPostedBy);
            txtNoticeCountry = itemView.findViewById(R.id.txtNoticeCountry);
        }
    }
}
