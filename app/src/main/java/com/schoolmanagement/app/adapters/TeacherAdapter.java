package com.schoolmanagement.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.Teacher;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of Teacher objects.
 */
public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {

    public interface OnTeacherClickListener {
        void onTeacherClick(Teacher teacher);
    }

    private final List<Teacher> teachers = new ArrayList<>();
    private final OnTeacherClickListener listener;

    public TeacherAdapter(OnTeacherClickListener listener) {
        this.listener = listener;
    }

    public void setTeachers(List<Teacher> newTeachers) {
        teachers.clear();
        if (newTeachers != null) {
            teachers.addAll(newTeachers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person_card, parent, false);
        return new TeacherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        Teacher teacher = teachers.get(position);
        holder.tvTitle.setText(teacher.getFullName());
        holder.tvSubtitle.setText(teacher.getRoleDescription());
        holder.tvMeta.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTeacherClick(teacher);
            }
        });
    }

    @Override
    public int getItemCount() {
        return teachers.size();
    }

    static class TeacherViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvMeta;

        TeacherViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvPrimaryTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
        }
    }
}
