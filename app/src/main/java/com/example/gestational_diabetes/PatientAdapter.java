package com.example.gestational_diabetes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<Patient> patientList;

    public PatientAdapter(List<Patient> patientList) {
        this.patientList = patientList;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.patient_item, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patientList.get(position);
        holder.patientId.setText("Patient Id : " + patient.getId());
        holder.patientName.setText("Name: " + patient.getName());
        holder.patientAge.setText("Age: " + patient.getAge());
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    public static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView patientId, patientName, patientAge;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            patientId = itemView.findViewById(R.id.patientId);
            patientName = itemView.findViewById(R.id.patientName);
            patientAge = itemView.findViewById(R.id.patientAge);
        }
    }
}
