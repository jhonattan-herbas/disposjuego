package com.example.a27_08_2025;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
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

public class MainPuzzle2x2 extends AppCompatActivity {

    private Chronometer chronometer;
    private Button btnUploadImage, btDes, btnSolve, btnSaveRecord, btnDeleteRecords, btnViewRecords, btnBackToMenu;
    private EditText etPlayerName;
    private TextView tvRecordsList;
    private ImageView imageViewPuzzle;
    private RecordsController recordsController;

    private List<ImageView> vPiezasPuzzle = new ArrayList<>();
    private List<Integer> estadoActual = new ArrayList<>();
    private int currentGridSize = 2;
    private int posicionPivote = 3; // Última posición para 2x2
    private int filaPivot = 1, columnaPivot = 1;

    private Bitmap[] piezasBitmap;
    private boolean puzzleConImagen = false;
    private ActivityResultLauncher<String> pickImageLauncher;
    private boolean isCounting = false;

    private boolean isSolving = false;
    private List<int[][]> solutionSteps;
    private int currentStep = 0;
    private boolean usedSolver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.puzzle2x2_main);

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

        // Piezas del puzzle 2x2
        vPiezasPuzzle.add(findViewById(R.id.tva_2x2));
        vPiezasPuzzle.add(findViewById(R.id.tvb_2x2));
        vPiezasPuzzle.add(findViewById(R.id.tvc_2x2));
        vPiezasPuzzle.add(findViewById(R.id.tvd_2x2));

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
            if (!isSolving) {
                resolverPuzzle();
                detenerCronometro();
            }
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

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageViewPuzzle.setImageURI(uri);
                        preparePuzzleFromImage(uri);
                        puzzleConImagen = true;
                        btDes.setText("Mezclar Imagen");
                        usedSolver = false; // ← RESETEAR AL CARGAR NUEVA IMAGEN
                        Toast.makeText(this, "Imagen cargada, lista para mezclar", Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void setupPuzzle() {
        // Estado inicial CORRECTO para 2x2: [1, 2, 3, -1]
        estadoActual.clear();
        estadoActual.add(1);  // Pieza 1
        estadoActual.add(2);  // Pieza 2
        estadoActual.add(3);  // Pieza 3
        estadoActual.add(-1); // Hueco

        // Asignar visualmente
        for (int i = 0; i < 4; i++) {
            ImageView view = vPiezasPuzzle.get(i);
            if (estadoActual.get(i) == -1) {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                view.setImageDrawable(null);
                view.setBackgroundColor(getColorForPiece(estadoActual.get(i) - 1));
            }
        }

        posicionPivote = 3;
        filaPivot = 1;
        columnaPivot = 1;

        debugEstado(); // Verificar que empiece correctamente
    }

    private void preparePuzzleFromImage(Uri imageUri) {
        try {
            Bitmap originalBitmap = android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

            if (originalBitmap == null) {
                Toast.makeText(this, "Error: No se pudo cargar la imagen", Toast.LENGTH_SHORT).show();
                return;
            }

            int pieceWidth = originalBitmap.getWidth() / currentGridSize;
            int pieceHeight = originalBitmap.getHeight() / currentGridSize;

            piezasBitmap = new Bitmap[4]; // 2x2 = 4 piezas

            int index = 0;
            for (int row = 0; row < currentGridSize; row++) {
                for (int col = 0; col < currentGridSize; col++) {
                    Bitmap piece = Bitmap.createBitmap(originalBitmap, col * pieceWidth, row * pieceHeight, pieceWidth, pieceHeight);
                    piezasBitmap[index] = Bitmap.createScaledBitmap(piece, 100, 100, true);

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
            ImageView view = vPiezasPuzzle.get(i);

            if (i == posicionPivote) {
                // Es el hueco
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                // Es una pieza normal
                if (piezasBitmap != null && piezasBitmap[i] != null) {
                    view.setImageBitmap(piezasBitmap[i]);
                    view.setBackground(null);
                } else {
                    view.setImageDrawable(null);
                    view.setBackgroundColor(getColorForPiece(i));
                }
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

        if (isSolving) {
            Toast.makeText(this, "Espera a que termine la solución automática", Toast.LENGTH_SHORT).show();
            return;
        }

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


        // Actualizar estado - ¡ESTA ES LA PARTE IMPORTANTE!
        int tmp = estadoActual.get(clickedIndex);
        estadoActual.set(clickedIndex, estadoActual.get(posicionPivote));
        estadoActual.set(posicionPivote, tmp);

        // Actualizar pivote
        posicionPivote = clickedIndex;
        filaPivot = newFilaPivot;
        columnaPivot = newColumnaPivot;

        // DEBUG COMPLETO después de cada movimiento
        debugEstado();

        // Verificar si está resuelto
        verificarSiResuelto();
    }

    // MeTODO NUEVO - Verificación directa
    private void verificarSiResuelto() {
        // Estado objetivo para 2x2: [1, 2, 3, -1]
        boolean resuelto = true;

        // Verificar las primeras 3 posiciones
        if (estadoActual.get(0) != 1) resuelto = false;
        if (estadoActual.get(1) != 2) resuelto = false;
        if (estadoActual.get(2) != 3) resuelto = false;
        // Verificar que la última posición sea el hueco
        if (estadoActual.get(3) != -1) resuelto = false;

        if (resuelto) {
            detenerCronometro();
            isCounting = false;

            // Mostrar mensaje de felicitaciones
            new android.app.AlertDialog.Builder(this)
                    .setTitle("¡FELICIDADES! 🎉")
                    .setMessage("¡Has resuelto el puzzle 2x2!\nTiempo: " + chronometer.getText())
                    .setPositiveButton("OK", null)
                    .show();

            Toast.makeText(this, "¡PUZZLE 2x2 RESUELTO! 🎉", Toast.LENGTH_LONG).show();
            Log.d("Puzzle2x2", "¡PUZZLE RESUELTO! Cronómetro detenido.");
        }
    }

    // Metodo debug mejorado
    private void debugEstado() {
        StringBuilder debug = new StringBuilder("\n=== DEBUG COMPLETO 2x2 ===\n");

        // 1. Estado del array
        debug.append("Estado array: [");
        for (int i = 0; i < estadoActual.size(); i++) {
            debug.append(estadoActual.get(i));
            if (i < estadoActual.size() - 1) debug.append(", ");
        }
        debug.append("]\n");

        // 2. Estado objetivo esperado
        debug.append("Objetivo:     [1, 2, 3, -1]\n");

        // 3. Verificación detallada
        debug.append("Verificación:\n");
        debug.append("- Posición 0: ").append(estadoActual.get(0)).append(" vs 1 → ").append(estadoActual.get(0) == 1 ? "✅" : "❌").append("\n");
        debug.append("- Posición 1: ").append(estadoActual.get(1)).append(" vs 2 → ").append(estadoActual.get(1) == 2 ? "✅" : "❌").append("\n");
        debug.append("- Posición 2: ").append(estadoActual.get(2)).append(" vs 3 → ").append(estadoActual.get(2) == 3 ? "✅" : "❌").append("\n");
        debug.append("- Posición 3: ").append(estadoActual.get(3)).append(" vs -1 → ").append(estadoActual.get(3) == -1 ? "✅" : "❌").append("\n");

        // 4. ¿Está resuelto?
        boolean resuelto = (estadoActual.get(0) == 1 && estadoActual.get(1) == 2 &&
                estadoActual.get(2) == 3 && estadoActual.get(3) == -1);
        debug.append("¿RESUELTO?: ").append(resuelto ? "✅ SÍ" : "❌ NO").append("\n");

        Log.d("Puzzle2x2", debug.toString());

        // SOLO mostrar Toast cuando esté resuelto, no constantemente
        if (resuelto) {
            Toast.makeText(this, "✅ PUZZLE RESUELTO!", Toast.LENGTH_SHORT).show();
        }
        // Quitar el else para que no muestre "❌ No resuelto aún" constantemente
    }

    private void desordenarPuzzleImagen() {
        usedSolver = false;
        if (piezasBitmap == null) {
            Toast.makeText(this, "Primero carga una imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Integer> nuevoOrden = new ArrayList<>();
        // Estado correcto: [1, 2, 3, -1]
        nuevoOrden.add(1);
        nuevoOrden.add(2);
        nuevoOrden.add(3);
        nuevoOrden.add(-1);

        Collections.shuffle(nuevoOrden);

        for (int i = 0; i < 4; i++) {
            int valorPieza = nuevoOrden.get(i);
            ImageView view = vPiezasPuzzle.get(i);

            if (valorPieza == -1) {
                // Esta posición será el hueco
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                // Asignar la imagen correspondiente (valorPieza - 1 porque las imágenes están en índice 0,1,2)
                int indiceImagen = valorPieza - 1;
                if (indiceImagen >= 0 && indiceImagen < piezasBitmap.length && piezasBitmap[indiceImagen] != null) {
                    view.setImageBitmap(piezasBitmap[indiceImagen]);
                    view.setBackground(null);
                }
            }
        }

        estadoActual = nuevoOrden;
        actualizarPosicionPivote();
        iniciarCronometro();
        debugEstado();
    }

    private void desordenarPuzzleLetras() {
        usedSolver = false;
        List<Integer> nuevoOrden = new ArrayList<>();
        // Estado correcto: [1, 2, 3, -1]
        nuevoOrden.add(1);
        nuevoOrden.add(2);
        nuevoOrden.add(3);
        nuevoOrden.add(-1);

        Collections.shuffle(nuevoOrden);

        for (int i = 0; i < 4; i++) {
            int valorPieza = nuevoOrden.get(i);
            ImageView view = vPiezasPuzzle.get(i);

            if (valorPieza == -1) {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                view.setImageDrawable(null);
                // Usar el valor real de la pieza para el color (1, 2, o 3)
                view.setBackgroundColor(getColorForPiece(valorPieza - 1));
            }
        }

        estadoActual = nuevoOrden;
        actualizarPosicionPivote();
        iniciarCronometro();
        debugEstado();
    }

    private void resolverPuzzle() {
        if (isSolving) {
            Toast.makeText(this, "Ya se está resolviendo el puzzle", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir el estado actual a formato para PuzzleSolver
        int[][] currentBoard = convertEstadoToBoard();

        // Usar el solucionador
        List<int[][]> solution = PuzzleSolver.solvePuzzle(currentBoard);

        if (solution == null || solution.isEmpty()) {
            Toast.makeText(this, "No se pudo encontrar solución", Toast.LENGTH_SHORT).show();
            return;
        }

        solutionSteps = solution;
        currentStep = 0;
        isSolving = true;
        usedSolver = true; // ← MARCAR QUE SE USÓ EL SOLVER

        Toast.makeText(this, "⚠️ Modo resolver activado - No podrás guardar record", Toast.LENGTH_LONG).show();

        // Ejecutar la solución paso a paso
        ejecutarSolucionPasoAPaso();
    }

    private void ejecutarSolucionPasoAPaso() {
        if (currentStep >= solutionSteps.size()) {
            isSolving = false;
            Toast.makeText(this, "Solución completada", Toast.LENGTH_SHORT).show();
            return;
        }

        int[][] nextBoard = solutionSteps.get(currentStep);
        aplicarEstadoDesdeSolucion(nextBoard);
        currentStep++;

        // Ejecutar siguiente paso después de un delay (animación)
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                ejecutarSolucionPasoAPaso();
            }
        }, 500); // 500ms entre movimientos
    }

    private void aplicarEstadoDesdeSolucion(int[][] board) {
        // Convertir el board del solucionador a nuestro estado
        estadoActual.clear();
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                int valor = board[i][j];
                // Convertir 0 (hueco) a -1 para nuestro sistema
                estadoActual.add(valor == 0 ? -1 : valor);
            }
        }

        // Actualizar la interfaz visual
        actualizarVistaDesdeEstado();
        actualizarPosicionPivote();

        debugEstado(); // Para verificar
    }

    private void actualizarVistaDesdeEstado() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            ImageView view = vPiezasPuzzle.get(i);
            int valorPieza = estadoActual.get(i);

            if (valorPieza == -1) {
                // Es el hueco
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                // Es una pieza normal
                if (puzzleConImagen && piezasBitmap != null) {
                    // Usar imagen - el índice de la imagen es (valorPieza - 1)
                    int indiceImagen = valorPieza - 1;
                    if (indiceImagen >= 0 && indiceImagen < piezasBitmap.length && piezasBitmap[indiceImagen] != null) {
                        view.setImageBitmap(piezasBitmap[indiceImagen]);
                        view.setBackground(null);
                    }
                } else {
                    // Usar colores
                    view.setImageDrawable(null);
                    view.setBackgroundColor(getColorForPiece(valorPieza - 1));
                }
            }
        }
    }

    private int[][] convertEstadoToBoard() {
        int[][] board = new int[2][2];
        int index = 0;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                int valor = estadoActual.get(index++);
                // Convertir -1 (hueco) a 0 para el solucionador
                board[i][j] = (valor == -1) ? 0 : valor;
            }
        }
        return board;
    }
    private void actualizarPosicionPivote() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            if (vPiezasPuzzle.get(i).getDrawable() == null) {
                posicionPivote = i;
                filaPivot = i / currentGridSize;
                columnaPivot = i % currentGridSize;
                Log.d("Puzzle2x2", "Nuevo pivote en posición: " + i);
                break;
            }
        }
    }




    private int getColorForPiece(int pieceNumber) {
        // pieceNumber ahora es 0, 1, 2 (para las piezas 1, 2, 3)
        int[] colors = {0xFF37F802, 0xFF4CAF50, 0xFFBCDC3E};
        if (pieceNumber >= 0 && pieceNumber < colors.length) {
            return colors[pieceNumber];
        }
        return 0xFF666666; // Color por defecto si hay error
    }

    private void iniciarCronometro() {
        chronometer.setBase(SystemClock.elapsedRealtime());
        chronometer.start();
        isCounting = true;
        Log.d("Puzzle2x2", "Cronómetro iniciado");
    }

    private void detenerCronometro() {
        if (isCounting) {
            chronometer.stop();
            isCounting = false;
            Log.d("Puzzle2x2", "Cronómetro detenido");
        }
    }

    private void mostrarInfoSolucion() {
        if (solutionSteps != null) {
            int totalMovimientos = solutionSteps.size() - 1; // -1 porque el primer paso es el estado inicial
            String info = "Solución encontrada en " + totalMovimientos + " movimientos";
            Toast.makeText(this, info, Toast.LENGTH_LONG).show();
            Log.d("PuzzleSolver", info);
        }
    }

    private void saveRecord() {
        // VERIFICAR SI SE USÓ EL SOLVER ← NUEVA VALIDACIÓN
        if (usedSolver) {
            Toast.makeText(this, "❌ No puedes guardar record cuando usas el resolver automático", Toast.LENGTH_LONG).show();
            return;
        }

        String playerName = etPlayerName.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, "Ingresa un nickname", Toast.LENGTH_SHORT).show();
            return;
        }

        // Permitir guardar si el cronómetro está detenido (puzzle resuelto)
        // O si está corriendo pero el puzzle está resuelto
        if (isCounting && !estaResuelto()) {
            Toast.makeText(this, "Primero resuelve el puzzle", Toast.LENGTH_SHORT).show();
            return;
        }

        long elapsedSeconds = (SystemClock.elapsedRealtime() - chronometer.getBase()) / 1000;

        // Verificar que el tiempo sea válido (mayor a 0 segundos)
        if (elapsedSeconds <= 0) {
            Toast.makeText(this, "Tiempo no válido para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        long result = recordsController.insertRecord(playerName, elapsedSeconds, currentGridSize);

        if (result != -1) {
            Toast.makeText(this, "¡Record guardado! 🏆", Toast.LENGTH_SHORT).show();
            etPlayerName.setText("");
            showRecords();

            // Opcional: Reiniciar el juego después de guardar
            setupPuzzle();
        } else {
            Toast.makeText(this, "Error al guardar record", Toast.LENGTH_SHORT).show();
        }
    }
    private void showRecords() {
        ArrayList<RecordsController.Record> records = recordsController.getRecordsBySize(currentGridSize);
        StringBuilder recordsText = new StringBuilder();

        if (records.isEmpty()) {
            recordsText.append("No hay records para 2x2");
        } else {
            recordsText.append("Records 2x2:\n");
            for (int i = 0; i < Math.min(records.size(), 5); i++) {
                RecordsController.Record record = records.get(i);
                recordsText.append(i + 1).append(". ")
                        .append(record.getName()).append(" - ")
                        .append(record.getFormattedTime()).append("\n");
            }
        }
        tvRecordsList.setText(recordsText.toString());
    }
    private boolean estaResuelto() {
        return (estadoActual.get(0) == 1 && estadoActual.get(1) == 2 &&
                estadoActual.get(2) == 3 && estadoActual.get(3) == -1);
    }

    private void openRecordsActivity() {
        Intent intent = new Intent(this, RecordsActivity.class);
        startActivity(intent);
    }
}