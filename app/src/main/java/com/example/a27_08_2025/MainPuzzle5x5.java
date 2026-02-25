package com.example.a27_08_2025;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainPuzzle5x5 extends AppCompatActivity {

    private Chronometer chronometer;
    private Button btnUploadImage, btDes, btnSolve, btnSaveRecord, btnDeleteRecords, btnViewRecords, btnBackToMenu;
    private EditText etPlayerName;
    private TextView tvRecordsList;
    private ImageView imageViewPuzzle;
    private RecordsController recordsController;

    private List<ImageView> vPiezasPuzzle = new ArrayList<>();
    private List<Integer> estadoActual = new ArrayList<>();
    private int currentGridSize = 5;
    private int posicionPivote = 24; // Última posición para 5x5
    private int filaPivot = 4, columnaPivot = 4;

    private Bitmap[] piezasBitmap;
    private boolean puzzleConImagen = false;
    private ActivityResultLauncher<String> pickImageLauncher;
    private boolean isCounting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.puzzle5x5_main);

        initializeViews();
        recordsController = new RecordsController(this);
        setupImagePicker();
        setupPuzzle();
        showRecords();
    }

    private void initializeViews() {
        // Chronometer y botones
        chronometer = findViewById(R.id.chronometer);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btDes = findViewById(R.id.btDes);
        btnSolve = findViewById(R.id.btnSolve);
        btnSaveRecord = findViewById(R.id.btnSaveRecord);
        btnDeleteRecords = findViewById(R.id.btnDeleteRecords);
        btnViewRecords = findViewById(R.id.btnViewRecords);
        btnBackToMenu = findViewById(R.id.btnBackToMenu);
        etPlayerName = findViewById(R.id.etPlayerName);
        tvRecordsList = findViewById(R.id.tvRecordsList);
        imageViewPuzzle = findViewById(R.id.imageViewPuzzle);

        // Piezas del puzzle 5x5
        int[] piezasIds = {
                R.id.tva_5x5, R.id.tvb_5x5, R.id.tvc_5x5, R.id.tvd_5x5, R.id.tve_5x5,
                R.id.tvf_5x5, R.id.tvg_5x5, R.id.tvh_5x5, R.id.tvi_5x5, R.id.tvj_5x5,
                R.id.tvk_5x5, R.id.tvl_5x5, R.id.tvm_5x5, R.id.tvn_5x5, R.id.tvo_5x5,
                R.id.tvp_5x5, R.id.tvq_5x5, R.id.tvr_5x5, R.id.tvs_5x5, R.id.tvt_5x5,
                R.id.tvu_5x5, R.id.tvv_5x5, R.id.tvw_5x5, R.id.tvx_5x5, R.id.tvy_5x5
        };

        for (int id : piezasIds) {
            vPiezasPuzzle.add(findViewById(id));
        }

        setupButtonListeners();
    }

    private void setupButtonListeners() {
        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainMenuActivity.class);
            startActivity(intent);
            finish();
        });

        btnUploadImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btDes.setOnClickListener(v -> {
            if (puzzleConImagen && piezasBitmap != null) {
                desordenarPuzzleImagen();
            } else {
                desordenarPuzzleLetras();
            }
        });

        btnSolve.setOnClickListener(v -> {
            Toast.makeText(this, "Resolviendo puzzle 5x5...", Toast.LENGTH_SHORT).show();
            resolverPuzzleSimple();
        });

        btnSaveRecord.setOnClickListener(v -> saveRecord());
        btnViewRecords.setOnClickListener(v -> openRecordsActivity());

        btnDeleteRecords.setOnClickListener(v -> {
            recordsController.deleteAllRecords();
            Toast.makeText(this, "Records borrados", Toast.LENGTH_SHORT).show();
            showRecords();
        });

        // Listeners para las piezas
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            final int currentIndex = i;
            vPiezasPuzzle.get(i).setOnClickListener(v -> {
                if (isCounting) {
                    int colNodo = currentIndex % currentGridSize;
                    int filNodo = currentIndex / currentGridSize;

                    if ((filNodo == filaPivot && Math.abs(colNodo - columnaPivot) == 1) ||
                            (colNodo == columnaPivot && Math.abs(filNodo - filaPivot) == 1)) {
                        swapPiezas(currentIndex, filNodo, colNodo);
                    }
                }
            });
        }
    }
    // Añade estos métodos en MainPuzzle5x5.java después del setupButtonListeners()

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageViewPuzzle.setImageURI(uri);
                        preparePuzzleFromImage(uri);
                        puzzleConImagen = true;
                        btDes.setText("Mezclar Imagen");
                        Toast.makeText(this, "Imagen cargada, lista para mezclar", Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void preparePuzzleFromImage(Uri imageUri) {
        try {
            Bitmap originalBitmap = android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

            if (originalBitmap == null) {
                Toast.makeText(this, "Error: No se pudo cargar la imagen", Toast.LENGTH_SHORT).show();
                return;
            }

            int originalWidth = originalBitmap.getWidth();
            int originalHeight = originalBitmap.getHeight();
            int pieceWidth = originalWidth / currentGridSize;
            int pieceHeight = originalHeight / currentGridSize;

            piezasBitmap = new Bitmap[25]; // 5x5 = 25 piezas

            int index = 0;
            for (int row = 0; row < currentGridSize; row++) {
                for (int col = 0; col < currentGridSize; col++) {
                    Bitmap piece = Bitmap.createBitmap(originalBitmap, col * pieceWidth, row * pieceHeight, pieceWidth, pieceHeight);
                    piezasBitmap[index] = Bitmap.createScaledBitmap(piece, 40, 40, true);

                    if (piece != piezasBitmap[index]) {
                        piece.recycle();
                    }
                    index++;
                }
            }

            originalBitmap.recycle();
            asignarPiezasALayout();
            Toast.makeText(this, "Imagen dividida correctamente", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al procesar imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void asignarPiezasALayout() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            if (i == posicionPivote) {
                vPiezasPuzzle.get(i).setImageDrawable(null);
                vPiezasPuzzle.get(i).setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else if (piezasBitmap != null && i < piezasBitmap.length && piezasBitmap[i] != null) {
                vPiezasPuzzle.get(i).setImageBitmap(piezasBitmap[i]);
                vPiezasPuzzle.get(i).setBackground(null);
            }
        }
    }

    private void swapPiezas(int clickedIndex, int newFilaPivot, int newColumnaPivot) {
        ImageView clickedView = vPiezasPuzzle.get(clickedIndex);
        ImageView pivotView = vPiezasPuzzle.get(posicionPivote);

        Drawable clickedImage = clickedView.getDrawable();
        Drawable pivotImage = pivotView.getDrawable();

        clickedView.setImageDrawable(pivotImage);
        pivotView.setImageDrawable(clickedImage);

        // Intercambiar fondos
        if (clickedView.getDrawable() == null) {
            clickedView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            clickedView.setBackground(null);
        }
        if (pivotView.getDrawable() == null) {
            pivotView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            pivotView.setBackground(null);
        }

        // Actualizar estado
        int tmp = estadoActual.get(clickedIndex);
        estadoActual.set(clickedIndex, estadoActual.get(posicionPivote));
        estadoActual.set(posicionPivote, tmp);

        // Actualizar pivote
        posicionPivote = clickedIndex;
        filaPivot = newFilaPivot;
        columnaPivot = newColumnaPivot;

        // Verificar si está resuelto
        if (estaResuelto()) {
            detenerCronometro();
            Toast.makeText(this, "¡Bien! Puzzle resuelto", Toast.LENGTH_SHORT).show();
        }
    }

    private void desordenarPuzzleImagen() {
        if (piezasBitmap == null) return;

        List<Integer> nuevoOrden = new ArrayList<>();
        for (int i = 0; i < 25; i++) nuevoOrden.add(i);
        Collections.shuffle(nuevoOrden);

        for (int i = 0; i < 25; i++) {
            int idx = nuevoOrden.get(i);
            ImageView view = vPiezasPuzzle.get(i);
            if (idx == 24) { // Posición del hueco
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                posicionPivote = i;
            } else if (idx < 24) {
                view.setImageBitmap(piezasBitmap[idx]);
                view.setBackground(null);
            }
        }

        estadoActual = nuevoOrden;
        actualizarPosicionPivote();
        iniciarCronometro();
    }

    private void desordenarPuzzleLetras() {
        List<Integer> nuevoOrden = new ArrayList<>();
        for (int i = 0; i < 25; i++) nuevoOrden.add(i);
        Collections.shuffle(nuevoOrden);

        for (int i = 0; i < 25; i++) {
            int idx = nuevoOrden.get(i);
            ImageView view = vPiezasPuzzle.get(i);
            if (idx == 24) {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                posicionPivote = i;
            } else {
                view.setImageDrawable(null);
                view.setBackgroundColor(getColorForPiece(idx));
            }
        }

        estadoActual = nuevoOrden;
        actualizarPosicionPivote();
        iniciarCronometro();
    }

    private void actualizarPosicionPivote() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            if (vPiezasPuzzle.get(i).getDrawable() == null) {
                posicionPivote = i;
                filaPivot = i / currentGridSize;
                columnaPivot = i % currentGridSize;
                break;
            }
        }
    }

    private boolean estaResuelto() {
        for (int i = 0; i < 24; i++) {
            if (estadoActual.get(i) != i) return false;
        }
        return estadoActual.get(24) == -1;
    }

    // ... (Los métodos restantes son similares a los de 4x4 pero adaptados para 25 piezas)

    private void setupPuzzle() {
        // Estado inicial para 5x5
        estadoActual.clear();
        for (int i = 0; i < 25; i++) {
            if (i == posicionPivote) {
                estadoActual.add(-1);
                vPiezasPuzzle.get(i).setImageDrawable(null);
                vPiezasPuzzle.get(i).setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                estadoActual.add(i);
                vPiezasPuzzle.get(i).setBackgroundColor(getColorForPiece(i));
            }
        }
    }

    private void resolverPuzzleSimple() {
        for (int i = 0; i < 25; i++) {
            ImageView view = vPiezasPuzzle.get(i);
            if (i < 24) {
                if (puzzleConImagen && piezasBitmap != null && i < piezasBitmap.length) {
                    view.setImageBitmap(piezasBitmap[i]);
                } else {
                    view.setImageDrawable(null);
                    view.setBackgroundColor(getColorForPiece(i));
                }
            } else {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            }
        }

        estadoActual.clear();
        for (int i = 0; i < 24; i++) estadoActual.add(i);
        estadoActual.add(-1);

        posicionPivote = 24;
        filaPivot = 4;
        columnaPivot = 4;

        detenerCronometro();
        Toast.makeText(this, "Puzzle resuelto", Toast.LENGTH_SHORT).show();
    }

    private int getColorForPiece(int pieceNumber) {
        int[] colors = {
                0xFF37F802, 0xFF4CAF50, 0xFFBCDC3E, 0xFF673AB7, 0xFF9C27B0,
                0xFFFF5722, 0xFFFF9800, 0xFF00BCD4, 0xFFFFC107, 0xFF009688,
                0xFF795548, 0xFF607D8B, 0xFFE91E63, 0xFF3F51B5, 0xFF8BC34A,
                0xFFCDDC39, 0xFFFFEB3B, 0xFFFF9800, 0xFFFF5722, 0xFFF44336,
                0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5, 0xFF2196F3
        };
        return colors[pieceNumber % colors.length];
    }

    // ... (Los métodos saveRecord, showRecords, etc. son iguales a los anteriores)

    private void saveRecord() {
        String playerName = etPlayerName.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, "Ingresa un nickname", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isCounting) {
            Toast.makeText(this, "Primero inicia un juego", Toast.LENGTH_SHORT).show();
            return;
        }

        long elapsedSeconds = (SystemClock.elapsedRealtime() - chronometer.getBase()) / 1000;
        long result = recordsController.insertRecord(playerName, elapsedSeconds, currentGridSize);

        if (result != -1) {
            Toast.makeText(this, "¡Record guardado!", Toast.LENGTH_SHORT).show();
            etPlayerName.setText("");
            showRecords();
        } else {
            Toast.makeText(this, "Error al guardar record", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRecords() {
        ArrayList<RecordsController.Record> records = recordsController.getRecordsBySize(currentGridSize);
        StringBuilder recordsText = new StringBuilder();

        if (records.isEmpty()) {
            recordsText.append("No hay records para ").append(currentGridSize).append("x").append(currentGridSize);
        } else {
            recordsText.append("Records ").append(currentGridSize).append("x").append(currentGridSize).append(":\n");
            for (int i = 0; i < Math.min(records.size(), 5); i++) {
                RecordsController.Record record = records.get(i);
                recordsText.append(i + 1).append(". ")
                        .append(record.getName()).append(" - ")
                        .append(record.getFormattedTime()).append("\n");
            }
        }
        tvRecordsList.setText(recordsText.toString());
    }

    private void openRecordsActivity() {
        Intent intent = new Intent(this, RecordsActivity.class);
        startActivity(intent);
    }

    private void iniciarCronometro() {
        chronometer.setBase(SystemClock.elapsedRealtime());
        chronometer.start();
        isCounting = true;
    }

    private void detenerCronometro() {
        if (isCounting) {
            chronometer.stop();
            isCounting = false;
        }
    }
}