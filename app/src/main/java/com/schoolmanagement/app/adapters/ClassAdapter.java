package com.schoolmanagement.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.SchoolClass;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of SchoolClass objects.
 */
public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {

    public interface OnClassClickListener {
        void onClassClick(SchoolClass schoolClass);
    }

    private final List<SchoolClass> classes = new ArrayList<>();
    private final OnClassClickListener listener;

    public ClassAdapter(OnClassClickListener listener) {
        this.listener = listener;
    }

    public void setClasses(List<SchoolClass> newClasses) {
        classes.clear();
        if (newClasses != null) {
            classes.addAll(newClasses);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class_card, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        SchoolClass schoolClass = classes.get(position);
        holder.tvClassName.setText(schoolClass.getClassName());

        String teacherLabel = schoolClass.getTeacherName() != null
                ? "Teacher: " + schoolClass.getTeacherName()
                : "Teacher: Unassigned";
        holder.tvClassTeacher.setText(teacherLabel);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClassClick(schoolClass);
            }
        });
    }

    @Override
    public int getItemCount() {
        return classes.size();
    }

    static class ClassViewHolder extends RecyclerView.ViewHolder {
        final TextView tvClassName;
        final TextView tvClassTeacher;

        ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClassName = itemView.findViewById(R.id.tvClassName);
            tvClassTeacher = itemView.findViewById(R.id.tvClassTeacher);
        }
    }
}
