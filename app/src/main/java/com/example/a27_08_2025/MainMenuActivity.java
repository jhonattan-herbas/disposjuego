package com.example.a27_08_2025;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        setupButtons();
    }

    private void setupButtons() {
        // Botones de niveles
        Button btnLevel2x2 = findViewById(R.id.btnLevel2x2);
        Button btnLevel3x3 = findViewById(R.id.btnLevel3x3);
        Button btnLevel4x4 = findViewById(R.id.btnLevel4x4);
        Button btnLevel5x5 = findViewById(R.id.btnLevel5x5);

        // Botón de records
        Button btnRecords = findViewById(R.id.btnRecords);

        // Listeners para niveles
        btnLevel2x2.setOnClickListener(v -> startPuzzleActivity(2));
        btnLevel3x3.setOnClickListener(v -> startPuzzleActivity(3));
        btnLevel4x4.setOnClickListener(v -> startPuzzleActivity(4));
        btnLevel5x5.setOnClickListener(v -> startPuzzleActivity(5));

        // Listener para records
        btnRecords.setOnClickListener(v -> {
            Intent intent = new Intent(this, RecordsActivity.class);
            startActivity(intent);
        });
    }

    private void startPuzzleActivity(int gridSize) {
        Intent intent;

        switch (gridSize) {
            case 2:
                intent = new Intent(this, MainPuzzle2x2.class);
                break;
            case 3:
                intent = new Intent(this, MainActivity.class); // Tu MainActivity actual
                break;
            case 4:
                intent = new Intent(this, MainPuzzle4x4.class);
                break;
            case 5:
                intent = new Intent(this, MainPuzzle5x5.class);
                break;
            default:
                intent = new Intent(this, MainActivity.class); // Por defecto 3x3
        }

        startActivity(intent);
    }
}