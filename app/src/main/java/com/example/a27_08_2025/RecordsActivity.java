package com.example.a27_08_2025;



import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class RecordsActivity extends AppCompatActivity {

    private Spinner levelSpinner;
    private ListView recordsListView;
    private Button btnBack;
    private RecordsController recordsController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        recordsController = new RecordsController(this);
        setupViews();
    }

    private void setupViews() {
        // Encontrar las vistas
        btnBack = findViewById(R.id.btnBack);
        levelSpinner = findViewById(R.id.levelSpinner);
        recordsListView = findViewById(R.id.recordsListView);

        // Configurar el botón Volver
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Cierra esta activity y vuelve a MainActivity
            }
        });

        // Configurar el spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.level_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        levelSpinner.setAdapter(adapter);

        levelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedSize = position + 2; // 2x2, 3x3, 4x4, 5x5
                loadRecords(selectedSize);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Cargar records de 3x3 por defecto
        loadRecords(3);
    }

    private void loadRecords(int gridSize) {
        ArrayList<RecordsController.Record> records = recordsController.getRecordsBySize(gridSize);

        if (records.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                    this, android.R.layout.simple_list_item_1);
            adapter.add("No hay records para " + gridSize + "x" + gridSize);
            recordsListView.setAdapter(adapter);
        } else {
            ArrayAdapter<RecordsController.Record> adapter = new ArrayAdapter<RecordsController.Record>(
                    this, android.R.layout.simple_list_item_1, records) {
                @Override
                public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    RecordsController.Record record = getItem(position);
                    if (record != null) {
                        TextView textView = (TextView) view.findViewById(android.R.id.text1);
                        textView.setText((position + 1) + ". " + record.getName() + " - " + record.getFormattedTime());
                    }
                    return view;
                }
            };
            recordsListView.setAdapter(adapter);
        }
    }

    // Opcional: Permitir volver con el botón físico de retroceso
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish(); // Asegura que vuelva al juego
    }
}