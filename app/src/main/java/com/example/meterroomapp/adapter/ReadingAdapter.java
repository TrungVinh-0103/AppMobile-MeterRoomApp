package com.example.meterroomapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meterroomapp.R;
import com.example.meterroomapp.data.MeterReading;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReadingAdapter extends RecyclerView.Adapter<ReadingAdapter.ReadingViewHolder> {
    private List<MeterReading> readings = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(MeterReading reading);
        void onDeleteClick(MeterReading reading);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReadingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reading, parent, false);
        return new ReadingViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ReadingViewHolder holder, int position) {
        MeterReading currentReading = readings.get(position);
        holder.textRoomNumber.setText("Phòng: " + currentReading.getRoomNumber());
        holder.textElectricity.setText("Điện: " + currentReading.getElectricityReading());
        holder.textWater.setText("Nước: " + currentReading.getWaterReading());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(currentReading.getReadingDate()));
        holder.textDate.setText("Ngày: " + formattedDate);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentReading);
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(currentReading);
            }
        });
    }

    @Override
    public int getItemCount() {
        return readings.size();
    }

    public void setReadings(List<MeterReading> readings) {
        this.readings = readings;
        notifyDataSetChanged();
    }

    public List<MeterReading> getReadings() {
        return readings;
    }

    static class ReadingViewHolder extends RecyclerView.ViewHolder {
        TextView textRoomNumber;
        TextView textElectricity;
        TextView textWater;
        TextView textDate;
        ImageButton buttonDelete;

        ReadingViewHolder(@NonNull View itemView) {
            super(itemView);
            textRoomNumber = itemView.findViewById(R.id.text_room_number);
            textElectricity = itemView.findViewById(R.id.text_electricity);
            textWater = itemView.findViewById(R.id.text_water);
            textDate = itemView.findViewById(R.id.text_date);
            buttonDelete = itemView.findViewById(R.id.button_delete);
        }
    }
}