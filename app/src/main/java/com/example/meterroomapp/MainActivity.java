package com.example.meterroomapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import android.Manifest;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meterroomapp.adapter.ReadingAdapter;
import com.example.meterroomapp.data.MeterReading;
import com.example.meterroomapp.viewmodel.ReadingViewModel;

//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private ReadingViewModel viewModel;
    private ReadingAdapter adapter;

    private EditText editRoomNumber;
    private EditText editElectricity;
    private EditText editWater;
    private Button buttonSave;
    private Button buttonExport;
    private Button buttonReset;
    private RecyclerView recyclerView;

    private static final int PERMISSION_REQUEST_CODE = 100;

    private void exportData() {
        // Kiểm tra quyền ghi file (Bắt buộc cho Android 6.0.1)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
            return;
        }
        // Gọi phương thức xuất XLS-Compatible sau khi đã có quyền
        exportToXlsCompatible(viewModel.getAllReadings().getValue());
    }


    // PHƯƠNG THỨC XUẤT XLS (HTML TABLE)
    private void exportToXlsCompatible(List<MeterReading> readings) {
        if (readings == null || readings.isEmpty()) {
            Toast.makeText(this, "Không có dữ liệu để xuất.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy thư mục Documents của ứng dụng
        File exportDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (exportDir == null || !exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Đặt tên file với đuôi .xls
        String fileName = "ChiSoDienNuoc_" + System.currentTimeMillis() + ".xls";
        File file = new File(exportDir, fileName);

        try (FileWriter fileWriter = new FileWriter(file);
             BufferedWriter writer = new BufferedWriter(fileWriter)) {

            // Bắt đầu cấu trúc HTML/XML cho file XLS
            writer.write("<html><body><table>");

            // 1. Viết Header (Tiêu đề cột)
            writer.write("<tr><th>Phong</th><th>So Dien</th><th>So Nuoc</th><th>Date</th></tr>");

            // 2. Viết Dữ liệu
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (MeterReading reading : readings) {
                String dateString = sdf.format(new Date(reading.getReadingDate()));

                // Viết từng dòng dữ liệu (row)
                writer.write("<tr>");
                writer.write("<td>" + reading.getRoomNumber() + "</td>");
                writer.write("<td>" + String.format("%.0f", reading.getElectricityReading()) + "</td>");
                writer.write("<td>" + String.format("%.0f", reading.getWaterReading()) + "</td>");
                writer.write("<td>" + dateString + "</td>");
                writer.write("</tr>");
            }

            // Kết thúc cấu trúc
            writer.write("</table></body></html>");
            writer.flush();

            Toast.makeText(this, "Đã xuất file XLS thành công: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            Toast.makeText(this, "Lỗi xuất file XLS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    // Thêm phương thức này để xử lý kết quả yêu cầu quyền
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        // Cần đảm bảo gọi super cho AppCompatActivity
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            // Kiểm tra xem quyền có được cấp hay không
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền đã được cấp, tiến hành xuất file
                // Lưu ý: Cần thêm import androidx.annotation.NonNull
                exportToXlsCompatible(viewModel.getAllReadings().getValue());
            } else {
                // Quyền bị từ chối
                Toast.makeText(this, "Không có quyền ghi bộ nhớ. Không thể xuất file.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        editRoomNumber = findViewById(R.id.edit_room_number);
        editElectricity = findViewById(R.id.edit_electricity);
        editWater = findViewById(R.id.edit_water);
        buttonSave = findViewById(R.id.button_save);
        buttonExport = findViewById(R.id.button_export);
        buttonReset = findViewById(R.id.button_reset);
        recyclerView = findViewById(R.id.recycler_view);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new ReadingAdapter();
        recyclerView.setAdapter(adapter);

        // Setup ViewModel
        viewModel = new ViewModelProvider(this).get(ReadingViewModel.class);
        viewModel.getAllReadings().observe(this, readings -> {
            adapter.setReadings(readings);
        });

        // Save button
        buttonSave.setOnClickListener(v -> saveReading());

        // Export button
        //buttonExport.setOnClickListener(v -> exportToExcel());
        // Export button
        buttonExport.setOnClickListener(v -> exportData()); // <-- DÒNG ĐÚNG

        // Reset button
        buttonReset.setOnClickListener(v -> showResetConfirmation());

        // Adapter click listeners
        adapter.setOnItemClickListener(new ReadingAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(MeterReading reading) {
                showEditDialog(reading);
            }

            @Override
            public void onDeleteClick(MeterReading reading) {
                showDeleteConfirmation(reading);
            }
        });
    }

    private void saveReading() {
        String roomNumber = editRoomNumber.getText().toString().trim();
        String electricityStr = editElectricity.getText().toString().trim();
        String waterStr = editWater.getText().toString().trim();

        if (roomNumber.isEmpty() || electricityStr.isEmpty() || waterStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double electricity = Double.parseDouble(electricityStr);
            double water = Double.parseDouble(waterStr);

            MeterReading reading = new MeterReading(roomNumber, electricity, water, System.currentTimeMillis());
            viewModel.insert(reading);

            // Clear input fields
            editRoomNumber.setText("");
            editElectricity.setText("");
            editWater.setText("");

            Toast.makeText(this, "Đã lưu thành công", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditDialog(MeterReading reading) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_reading, null);

        EditText editRoomNumber = dialogView.findViewById(R.id.dialog_edit_room_number);
        EditText editElectricity = dialogView.findViewById(R.id.dialog_edit_electricity);
        EditText editWater = dialogView.findViewById(R.id.dialog_edit_water);

        editRoomNumber.setText(reading.getRoomNumber());
        editElectricity.setText(String.valueOf(reading.getElectricityReading()));
        editWater.setText(String.valueOf(reading.getWaterReading()));

        builder.setView(dialogView)
                .setTitle("Sửa Chỉ Số")
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String roomNumber = editRoomNumber.getText().toString().trim();
                    String electricityStr = editElectricity.getText().toString().trim();
                    String waterStr = editWater.getText().toString().trim();

                    if (!roomNumber.isEmpty() && !electricityStr.isEmpty() && !waterStr.isEmpty()) {
                        try {
                            reading.setRoomNumber(roomNumber);
                            reading.setElectricityReading(Double.parseDouble(electricityStr));
                            reading.setWaterReading(Double.parseDouble(waterStr));
                            reading.setReadingDate(System.currentTimeMillis());

                            viewModel.update(reading);
                            Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteConfirmation(MeterReading reading) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa dữ liệu phòng " + reading.getRoomNumber() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    viewModel.delete(reading);
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận reset")
                .setMessage("Bạn có chắc muốn xóa toàn bộ dữ liệu?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    viewModel.deleteAll();
                    Toast.makeText(this, "Đã xóa toàn bộ dữ liệu", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

}
