package com.schoolmanagement.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.Parent;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of Parent objects.
 */
public class ParentAdapter extends RecyclerView.Adapter<ParentAdapter.ParentViewHolder> {

    public interface OnParentClickListener {
        void onParentClick(Parent parent);
    }

    private final List<Parent> parents = new ArrayList<>();
    private final OnParentClickListener listener;

    public ParentAdapter(OnParentClickListener listener) {
        this.listener = listener;
    }

    public void setParents(List<Parent> newParents) {
        parents.clear();
        if (newParents != null) {
            parents.addAll(newParents);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ParentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person_card, parent, false);
        return new ParentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ParentViewHolder holder, int position) {
        Parent parent = parents.get(position);
        holder.tvTitle.setText(parent.getFullName());
        holder.tvSubtitle.setText(parent.getRoleDescription());

        if (parent.getEmail() != null && !parent.getEmail().trim().isEmpty()) {
            holder.tvMeta.setText(parent.getEmail());
            holder.tvMeta.setVisibility(View.VISIBLE);
        } else {
            holder.tvMeta.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onParentClick(parent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return parents.size();
    }

    static class ParentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvMeta;

        ParentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvPrimaryTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
        }
    }
}
