package com.example.a27_08_2025;

import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.os.SystemClock;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;



import android.util.Log; // Para depuración

import android.os.SystemClock;
import android.widget.Chronometer;


import android.app.AlertDialog;


public class MainActivity extends AppCompatActivity {
    private EditText etPlayerName;
    private Button btnSaveRecord;
    private TextView tvRecordsList;
    private RecordsController recordsController;
    private Button btnViewRecords;

    Chronometer chronometer;
    boolean isCounting = false;

    private Button btnDeleteRecords;

    private boolean isSolving = false;
    private List<int[][]> solutionSteps;
    private int currentStep = 0;
    private boolean usedSolver = false;
    private volatile boolean isComputingSolution = false;
    private final ExecutorService solverExecutor = Executors.newSingleThreadExecutor();



    // Representa qué pieza original (0..8) está en cada casilla 0..8; -1 es el hueco
    List<Integer> estadoActual = new ArrayList<>();

    Button btnSolve;
    ImageView tva, tvb, tvc, tvd, tve, tvf, tvg, tvh, tvx;



    Button btDes;

    // Nuevo boton e ImageView
    Button btnUploadImage;
    ImageView imageViewPuzzlePreview; // Para mostrar la imagen seleccionada

    List<ImageView> vPiezasPuzzle = new ArrayList<>();



    int filaPivot = 2;
    int columnaPivot = 2;

    int posicionPivote=8;



    // Para almacenar las piezas del bitmap
    List<Bitmap> piezasBitmap = new ArrayList<>();
    boolean puzzleConImagen = false; // Para saber si estamos en modo imagen o letras


    // ActivityResultLauncher para seleccionar imagen
    private ActivityResultLauncher<String> pickImageLauncher;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar ImageViews del puzzle
        // Asegúrate de que los IDs en el XML coincidan si los cambiaste
        tva = findViewById(R.id.tva);
        tvb = findViewById(R.id.tvb);
        tvc = findViewById(R.id.tvc);
        tvd = findViewById(R.id.tvd);
        tve = findViewById(R.id.tve);
        tvf = findViewById(R.id.tvf);
        tvg = findViewById(R.id.tvg);
        tvh = findViewById(R.id.tvh);
        tvx = findViewById(R.id.tvx);

        etPlayerName = findViewById(R.id.etPlayerName);
        btnSaveRecord = findViewById(R.id.btnSaveRecord);
        tvRecordsList = findViewById(R.id.tvRecordsList);
        btnDeleteRecords = findViewById(R.id.btnDeleteRecords);
        btnViewRecords = findViewById(R.id.btnViewRecords);




        recordsController = new RecordsController(this);

        vPiezasPuzzle.add(tva);
        vPiezasPuzzle.add(tvb);
        vPiezasPuzzle.add(tvc);
        vPiezasPuzzle.add(tvd);
        vPiezasPuzzle.add(tve);
        vPiezasPuzzle.add(tvf);
        vPiezasPuzzle.add(tvg);
        vPiezasPuzzle.add(tvh);
        vPiezasPuzzle.add(tvx);

        estadoActual.clear();
        for (int i = 0; i < 9; i++) {
            if (i == 8) estadoActual.add(-1); // Hueco
            else estadoActual.add(i);
        }
        posicionPivote = 8;
        filaPivot = posicionPivote / 3;
        columnaPivot = posicionPivote % 3;


        btDes = findViewById(R.id.btDes);
        Button btnBackToMenu = new Button(this);
        btnBackToMenu.setText("🏠 Menú Principal");
        btnBackToMenu.setTextColor(0xFF111111);
        btnBackToMenu.setBackgroundColor(0xFF7EEF06);
        LinearLayout mainLayout = findViewById(R.id.main);
        mainLayout.addView(btnBackToMenu);

        btnUploadImage = findViewById(R.id.btnUploadImage); // Asegúrate de que el ID es correcto en tu XML
        imageViewPuzzlePreview = findViewById(R.id.imageViewPuzzle); // Asegúrate de que el ID es correcto



        chronometer = findViewById(R.id.chronometer);
        btnSolve = findViewById(R.id.btnSolve);




        // Configurar el launcher para seleccionar imagen
        // Esto debe hacerse ANTES de que el fragmento/actividad esté CREATED,
        // así que onCreate es un buen lugar.
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        // La imagen fue seleccionada exitosamente
                        imageViewPuzzlePreview.setImageURI(uri);
                        preparePuzzleFromImage(uri);
                        puzzleConImagen = true;
                        btDes.setText("Desordenar Imagen"); // Opcional: actualiza texto del botón
                        // Aquí llamarías a la lógica para procesar la imagen para el puzzle
                        // Por ejemplo: preparePuzzleFromImage(uri);
                        Toast.makeText(this, "Imagen cargada, lista para desordenar", Toast.LENGTH_LONG).show();
                        // Opcional: Ahora podrías querer deshabilitar el desordenar con letras
                        // y habilitar una nueva lógica para desordenar las piezas de la imagen.
                    } else {
                        Toast.makeText(this, "No se seleccionó ninguna imagen", Toast.LENGTH_SHORT).show();
                    }
                }
        );



        btDes.setOnClickListener(v -> {
            if (puzzleConImagen && !piezasBitmap.isEmpty()) {
                desordenarPuzzleImagen();
            } else {
                desordenarPuzzleLetras(); // Cambiar por el nuevo método
            }
        });

        // Listener para el nuevo botón de subir imagen
        btnUploadImage.setOnClickListener(v -> {
            // Lanza el selector de imágenes de la galería
            pickImageLauncher.launch("image/*");
        });


        btnSolve.setOnClickListener(v -> {
            resolverPuzzle();
            detenerCronometro();
            Toast.makeText(this, "Puzzle resuelto", Toast.LENGTH_SHORT).show();
        });

        btnSaveRecord.setOnClickListener(v -> {
            String name = etPlayerName.getText().toString().trim();
            // Asegúrate de tener el tiempo correcto del cronómetro.
            long elapsedMillis = SystemClock.elapsedRealtime() - chronometer.getBase();
            // Convertir a segundos o al formato que prefieras
            long timeInSeconds = elapsedMillis / 1000;

            if (!name.isEmpty() && timeInSeconds > 0) {
                long result = recordsController.insertRecord(name, timeInSeconds,3);
                if (result > 0) {
                    Toast.makeText(this, "Record guardado!", Toast.LENGTH_SHORT).show();
                    showRecords();
                } else {
                    Toast.makeText(this, "Error al guardar record", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Ingresa un nombre y resuelve el puzzle primero", Toast.LENGTH_SHORT).show();
            }
            saveRecord();
        });

        btnDeleteRecords.setOnClickListener(v -> showDeleteConfirmationDialog());



        btnViewRecords.setOnClickListener(v -> {
            try {
                // Intent explícito con package
                Intent intent = new Intent();
                intent.setClassName("com.example.a27_08_2025", "com.example.a27_08_2025.RecordsActivity");
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });

        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainMenuActivity.class);
            startActivity(intent);
            finish();
        });


        // Muestra los records al inicio
        showRecords();




        // Configurar listeners para las piezas del puzzle (ImageViews)
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            final int currentIndex = i;
            vPiezasPuzzle.get(currentIndex).setOnClickListener(v -> {
                int colNodo = currentIndex % 3;
                int filNodo = currentIndex / 3;

                if ((filNodo == filaPivot && Math.abs(colNodo - columnaPivot) == 1) ||
                        (colNodo == columnaPivot && Math.abs(filNodo - filaPivot) == 1)) {
                    swapPiezas(currentIndex, filNodo, colNodo);
                }
            });
        }
        // Inicializar la pieza vacía (tvx) correctamente
        if (tvx != null) {
            tvx.setImageDrawable(null); // Asegura que la pieza 'X' esté visualmente vacía
            tvx.setBackgroundColor(getResources().getColor(android.R.color.darker_gray)); // Un color para el hueco
        }
        actualizarPosicionPivoteInicial();
    }

    private void preparePuzzleFromImage(Uri imageUri) {
        try {
            usedSolver = false;
            isSolving = false;
            Bitmap originalBitmap;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), imageUri);
                // Decodificar con listener para posible escalado
                originalBitmap = ImageDecoder.decodeBitmap(source, (decoder, info, s) -> {
                    // Aquí podrías escalar la imagen si es muy grande para evitar OutOfMemoryErrors
                    // Por ejemplo, si quieres que el puzzle no sea más grande que la pantalla:
                    // decoder.setTargetSampleSize(calculateSampleSize(info, targetWidth, targetHeight));
                    // O simplemente cargarla como está si confías en el tamaño de las imágenes.
                    // decoder.setMutableRequired(true); // Si necesitas modificar el bitmap original después
                });
            } else {
                originalBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            }

            if (originalBitmap == null) {
                Toast.makeText(this, "No se pudo cargar el bitmap", Toast.LENGTH_SHORT).show();
                iniciarCronometro();

                return;
            }







            // Escalar el bitmap para que se ajuste mejor al área del puzzle (opcional pero recomendado)
            // Define el tamaño total que quieres que ocupe tu puzzle en la pantalla (ej. 210dp x 210dp)
            // Aquí deberías obtener el tamaño de tus ImageViews o del contenedor del puzzle.
            // Para este ejemplo, asumimos un tamaño fijo para simplificar.
            // Cada pieza es de 70dp, 3 piezas son 210dp. Considera los márgenes.
            // int puzzleTotalWidth = dpToPx(225); // 3 * 70dp + 4 * 5dp margen (aprox)
            // int puzzleTotalHeight = dpToPx(225);
            // Bitmap scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, puzzleTotalWidth, puzzleTotalHeight, true);

            // Por ahora, usaremos el originalBitmap, pero escalar es buena práctica.
            piezasBitmap.clear();
            piezasBitmap = splitBitmapIntoPieces(originalBitmap, 3, 3); // Dividir en 3x3

            if (piezasBitmap.size() == 9) { // Asegurarse de que tenemos 9 piezas
                asignarPiezasALayout();
            } else {
                Toast.makeText(this, "Error al dividir la imagen en piezas", Toast.LENGTH_SHORT).show();
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al cargar o procesar la imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setEstadoAt(int index, int value) {
        if (index < 0 || index >= 9) return;
        while (estadoActual.size() < 9) {
            estadoActual.add(-2); // relleno temporal
        }
        estadoActual.set(index, value);
    }


    // metodo eliminar records


    // Metodo para dividir el bitmap en piezas
    private void desordenarPuzzleLetras() {
        usedSolver = false;
        isSolving = false;

        // CORREGIDO: Mezclar posiciones en lugar de valores
        List<Integer> posiciones = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            posiciones.add(i);
        }

        Collections.shuffle(posiciones);

        // Encontrar nueva posición del hueco
        int nuevaPosicionPivote = posiciones.indexOf(posicionPivote);

        for (int i = 0; i < 9; i++) {
            int posicionOriginal = posiciones.get(i);
            ImageView view = vPiezasPuzzle.get(i);

            if (i == nuevaPosicionPivote) {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                setEstadoAt(i, -1);
            } else {
                view.setImageDrawable(null);
                view.setBackgroundColor(getColorForPiece(posicionOriginal));
                setEstadoAt(i, posicionOriginal);
            }
        }

        // Actualizar posición del pivote
        posicionPivote = nuevaPosicionPivote;
        filaPivot = posicionPivote / 3;
        columnaPivot = posicionPivote % 3;

        debugEstado();
        iniciarCronometro();
    }
    private void asignarPiezasALayout() {
        if (piezasBitmap.size() < vPiezasPuzzle.size()) {
            Toast.makeText(this, "No hay suficientes piezas de imagen para el puzzle", Toast.LENGTH_SHORT).show();
            return;
        }

        // CORREGIDO: Estado inicial correcto
        estadoActual.clear();
        for (int i = 0; i < 9; i++) {
            ImageView piezaView = vPiezasPuzzle.get(i);

            if (i == posicionPivote) {
                // Hueco
                piezaView.setImageDrawable(null);
                piezaView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                estadoActual.add(-1);
            } else {
                // Pieza normal - la pieza i va en posición i
                piezaView.setImageBitmap(piezasBitmap.get(i));
                piezaView.setBackgroundResource(0);
                estadoActual.add(i);
            }
        }

        actualizarPosicionPivoteInicial();
        debugEstado(); // Verificar estado inicial
    }


    // SWAP para piezas de IMAGEN
    void swapPiezas(int clickedIndex, int newFilaPivot, int newColumnaPivot) {
        if (isSolving) {
            Toast.makeText(this, "Espera a que termine la solución automática", Toast.LENGTH_SHORT).show();
            return;
        }
        ImageView clickedView = vPiezasPuzzle.get(clickedIndex);
        ImageView pivotView = vPiezasPuzzle.get(posicionPivote);

        Drawable clickedImage = clickedView.getDrawable();
        Drawable pivotImage = pivotView.getDrawable();

        clickedView.setImageDrawable(pivotImage);
        pivotView.setImageDrawable(clickedImage);

        // Mantener visual del hueco

        if (clickedView.getDrawable() == null) {
            clickedView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            clickedView.setBackgroundResource(0);
        }
        if (pivotView.getDrawable() == null) {
            pivotView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            pivotView.setBackgroundResource(0);
        }

        // Intercambia en estadoActual
        int tmp = estadoActual.get(clickedIndex);
        estadoActual.set(clickedIndex, estadoActual.get(posicionPivote));
        estadoActual.set(posicionPivote, tmp);

        // Actualiza pivote
        posicionPivote = clickedIndex;
        filaPivot = newFilaPivot;
        columnaPivot = newColumnaPivot;


        // ¿Resuelto?
        if (estaResuelto()) {
            detenerCronometro();
            Toast.makeText(this, "¡Bien! Puzzle resuelto", Toast.LENGTH_SHORT).show();
        }
    }



    private void desordenarPuzzleImagen() {
        usedSolver = false;
        isSolving = false;

        if (piezasBitmap.isEmpty() || piezasBitmap.size() < vPiezasPuzzle.size()) {
            Toast.makeText(this, "Carga una imagen y asegúrate de que se dividió correctamente", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Integer> posiciones = new ArrayList<>();
        for (int i = 0; i < 9; i++) posiciones.add(i);

        int maxIntentos = 100;
        boolean esResoluble = false;
        int intentos = 0;

        while (!esResoluble && intentos < maxIntentos) {
            Collections.shuffle(posiciones);
            List<Integer> estadoTemp = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                if (i == posiciones.indexOf(posicionPivote)) {
                    estadoTemp.add(-1);
                } else {
                    estadoTemp.add(posiciones.get(i));
                }
            }
            esResoluble = esEstadoResoluble(estadoTemp);
            intentos++;
        }

        if (!esResoluble) {
            Toast.makeText(this, "No se pudo generar un estado resoluble", Toast.LENGTH_LONG).show();
            return;
        }

        int nuevaPosicionPivote = posiciones.indexOf(posicionPivote);

        for (int i = 0; i < 9; i++) {
            int posicionOriginal = posiciones.get(i);
            ImageView view = vPiezasPuzzle.get(i);

            if (i == nuevaPosicionPivote) {
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                setEstadoAt(i, -1);
            } else {
                view.setImageBitmap(piezasBitmap.get(posicionOriginal));
                view.setBackgroundResource(0);
                setEstadoAt(i, posicionOriginal);
            }
        }

        posicionPivote = nuevaPosicionPivote;
        filaPivot = posicionPivote / 3;
        columnaPivot = posicionPivote % 3;

        debugEstado();
        iniciarCronometro();
    }



    private List<Bitmap> splitBitmapIntoPieces(Bitmap originalBitmap, int rows, int cols) {
        List<Bitmap> pieces = new ArrayList<>();
        if (originalBitmap == null) return pieces;

        // Asegúrate de que las dimensiones de las piezas no sean cero
        int pieceWidth = originalBitmap.getWidth() / cols;
        int pieceHeight = originalBitmap.getHeight() / rows;

        if (pieceWidth <= 0 || pieceHeight <= 0) {
            Log.e("SplitBitmap", "Dimensiones de pieza inválidas. Ancho original: " + originalBitmap.getWidth() + ", Alto original: " + originalBitmap.getHeight());
            return pieces; // Retorna lista vacía si no se puede dividir
        }


        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                // Crear la pieza
                Bitmap piece = Bitmap.createBitmap(originalBitmap, c * pieceWidth, r * pieceHeight, pieceWidth, pieceHeight);
                pieces.add(piece);
            }
        }
        return pieces;
    }

    // Metodo para encontrar y establecer la posición del pivote (el hueco)
    private void actualizarPosicionPivoteInicial() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            // El pivote es el ImageView que no tiene un Drawable (o un tag especial si prefieres)
            if (vPiezasPuzzle.get(i).getDrawable() == null) {
                posicionPivote = i;
                filaPivot = i / 3;
                columnaPivot = i % 3;
                Log.d("PivotUpdate", "Nuevo pivote (hueco) en el índice: " + i);
                // Asegurar que el hueco visualmente es un hueco
                vPiezasPuzzle.get(i).setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                break;
            }
        }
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
    private boolean estaResuelto() {
        // Estado objetivo: [0, 1, 2, 3, 4, 5, 6, 7, -1]
        for (int i = 0; i < 8; i++) {
            if (estadoActual.get(i) != i) return false;
        }
        return estadoActual.get(8) == -1;
    }


    private void resolverPuzzle() {
        // Evitar reentradas
        if (isComputingSolution || isSolving) {
            Toast.makeText(this, "Ya se está resolviendo el puzzle", Toast.LENGTH_SHORT).show();
            return;
        }

        if (estadoActual == null || estadoActual.size() != 9) {
            Toast.makeText(this, "Estado inválido: inicializa el puzzle primero", Toast.LENGTH_LONG).show();
            Log.e("PuzzleSolver", "estadoActual inválido: " + estadoActual);
            return;
        }

        final int[][] currentBoard = convertEstadoToBoard();

        // Marcar que estamos calculando
        isComputingSolution = true;
        usedSolver = true;
        Toast.makeText(this, "Buscando solución en segundo plano...", Toast.LENGTH_SHORT).show();
        Log.d("PuzzleSolver", "Iniciando cálculo de solución...");

        // Lanzar el solver en el executor (Callable para poder hacer timeout)
        Future<List<int[][]>> future = solverExecutor.submit(() -> {
            try {
                return PuzzleSolver2.solvePuzzle(currentBoard);
            } catch (Exception e) {
                Log.e("PuzzleSolver", "Exception en PuzzleSolver.solvePuzzle()", e);
                return null;
            }
        });

        // Esperar el resultado (en otra tarea del mismo executor) con timeout
        solverExecutor.submit(() -> {
            List<int[][]> solution = null;
            try {
                // Ajusta timeout según tu solver (ej. 20s)
                solution = future.get(20, TimeUnit.SECONDS);
            } catch (TimeoutException te) {
                Log.e("PuzzleSolver", "Timeout calculando solución", te);
                future.cancel(true);
            } catch (Exception e) {
                Log.e("PuzzleSolver", "Error obteniendo resultado del solver", e);
            }

            final List<int[][]> finalSolution = solution;

            // Volver al hilo UI
            new Handler(Looper.getMainLooper()).post(() -> {
                isComputingSolution = false;

                if (finalSolution == null || finalSolution.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No se encontró solución (o timeout).", Toast.LENGTH_LONG).show();
                    usedSolver = false;
                    Log.e("PuzzleSolver", "solvePuzzle devolvió null/empty");
                    return;
                }

                // Validar estructura de la solución
                if (!validateSolutionSteps(finalSolution)) {
                    Toast.makeText(MainActivity.this, "Solución inválida (datos corruptos). Revisa el solver.", Toast.LENGTH_LONG).show();
                    usedSolver = false;
                    Log.e("PuzzleSolver", "validateSolutionSteps: fallo en validación");
                    return;
                }

                // Si la solución solo contiene el estado inicial -> ya está resuelto
                if (finalSolution.size() <= 1) {
                    Toast.makeText(MainActivity.this, "El puzzle ya está resuelto.", Toast.LENGTH_SHORT).show();
                    usedSolver = false;
                    Log.d("PuzzleSolver", "Puzzle ya estaba resuelto (solución size = " + finalSolution.size() + ")");
                    return;
                }

                // Guardar pasos y arrancar animación desde el primer movimiento real
                solutionSteps = finalSolution;
                currentStep = 1; // IMPORTANT: arrancar desde 1 (0 = estado inicial)
                isSolving = true; // ahora sí estamos en modo animación
                mostrarInfoSolucion();
                Log.d("PuzzleSolver", "Solución válida con " + (solutionSteps.size()-1) + " movimientos. Iniciando animación...");
                ejecutarSolucionPasoAPaso();
            });
        });
    }
    private boolean validateSolutionSteps(List<int[][]> steps) {
        if (steps == null || steps.isEmpty()) return false;

        for (int s = 0; s < steps.size(); s++) {
            int[][] b = steps.get(s);
            if (b == null || b.length != 3) {
                Log.e("PuzzleSolver", "Paso " + s + " inválido: filas != 3");
                return false;
            }
            boolean[] seen = new boolean[9]; // valores 0..8 exactamente una vez
            for (int i = 0; i < 3; i++) {
                if (b[i] == null || b[i].length != 3) {
                    Log.e("PuzzleSolver", "Paso " + s + " inválido: columnas != 3 en fila " + i);
                    return false;
                }
                for (int j = 0; j < 3; j++) {
                    int v = b[i][j];
                    // Aceptamos 0..8 (0 = hueco, 1..8 fichas)
                    if (v < 0 || v > 8) {
                        Log.e("PuzzleSolver", "Paso " + s + " contiene valor fuera de rango: " + v);
                        return false;
                    }
                    if (seen[v]) {
                        Log.e("PuzzleSolver", "Paso " + s + " contiene valor duplicado: " + v);
                        return false;
                    }
                    seen[v] = true;
                }
            }
        }
        return true;
    }




    private void debugEstado() {
        StringBuilder debug = new StringBuilder("Estado actual: [");
        for (int i = 0; i < estadoActual.size(); i++) {
            debug.append(estadoActual.get(i));
            if (i < estadoActual.size() - 1) debug.append(", ");
        }
        debug.append("]");
        Log.d("PuzzleDebug", debug.toString());

        // Verificar si el estado es resoluble (paridad)
        if (!esEstadoResoluble(estadoActual)) {
            Log.w("PuzzleDebug", "⚠️ Estado posiblemente irresoluble");
        }
    }
    private boolean esEstadoResoluble(List<Integer> estado) {
        // Contar inversiones (excluyendo el hueco -1)
        int inversiones = 0;
        for (int i = 0; i < estado.size(); i++) {
            if (estado.get(i) == -1) continue;
            for (int j = i + 1; j < estado.size(); j++) {
                if (estado.get(j) != -1 && estado.get(i) > estado.get(j)) {
                    inversiones++;
                }
            }
        }

        // Para un puzzle 3x3, es resoluble si el número de inversiones es par
        // Y la fila del hueco desde abajo es par (fila 2 = 0, fila 1 = 1, fila 0 = 2)
        int filaHueco = 2 - (posicionPivote / 3);
        return (inversiones % 2 == filaHueco % 2);
    }


    private int[][] convertEstadoToBoard() {
        int[][] board = new int[3][3];

        // Mapear el estado lineal a matriz 3x3
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int index = i * 3 + j;  // Fila i, columna j
                int valor = estadoActual.get(index);
                // Convertir -1 (hueco) a 0 para el solucionador
                board[i][j] = (valor == -1) ? 0 : valor + 1; // +1 porque el solver espera 1-8
            }
        }
        return board;
    }
    // AÑADIR estos métodos nuevos
    private void ejecutarSolucionPasoAPaso() {
        if (!isSolving) {
            Log.d("PuzzleSolver", "ejecutarSolucionPasoAPaso: isSolving == false, no ejecutar");
            return;
        }

        if (solutionSteps == null || solutionSteps.isEmpty()) {
            Log.e("PuzzleSolver", "No hay solutionSteps para ejecutar");
            isSolving = false;
            usedSolver = false;
            return;
        }

        if (currentStep >= solutionSteps.size()) {
            // Terminado
            isSolving = false;
            usedSolver = false;
            Toast.makeText(this, "Solución completada", Toast.LENGTH_SHORT).show();
            Log.d("PuzzleSolver", "Animación completada.");
            return;
        }

        Log.d("PuzzleSolver", "Aplicando paso " + currentStep + " / " + (solutionSteps.size()-1));
        int[][] nextBoard = solutionSteps.get(currentStep);

        // Aplicar
        aplicarEstadoDesdeSolucion(nextBoard);

        // Avanzar contador
        currentStep++;

        // Postergar siguiente paso en UI thread
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Verificamos si el usuario canceló o si isSolving sigue true
            if (!isSolving) {
                Log.d("PuzzleSolver", "Animación interrumpida antes del siguiente paso");
                return;
            }
            ejecutarSolucionPasoAPaso();
        }, 500); // ajustar delay si quieres más lento/rápido
    }





    private void aplicarEstadoDesdeSolucion(int[][] board) {
        if (board == null) return;

        // Asegurar tamaño de estadoActual
        while (estadoActual.size() < 9) estadoActual.add(-2);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int index = i * 3 + j;
                int valor = board[i][j]; // 0..8 (0=hueco, 1..8 fichas)
                int pieza = (valor == 0) ? -1 : valor - 1; // nuestro formato: -1 hueco, 0..7 piezas

                // Set seguro
                estadoActual.set(index, pieza);
            }
        }

        // Actualizar vista y pivote (en UI thread; ya estamos en main cuando esta función es llamada)
        actualizarVistaDesdeEstado();
        actualizarPosicionPivoteInicial();

        Log.d("PuzzleSolver", "Estado aplicado desde solución: " + estadoActual.toString());
    }


    private void actualizarVistaDesdeEstado() {
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            // USAR el mapeo correcto: estadoActual usa orden lógico, vPiezasPuzzle usa orden visual
            int posicionLogica = i; // Para 3x3 simple, asumimos que coinciden
            int valorPieza = estadoActual.get(posicionLogica);
            ImageView view = vPiezasPuzzle.get(i);

            if (valorPieza == -1) {
                // Es el hueco
                view.setImageDrawable(null);
                view.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                // Es una pieza normal
                if (puzzleConImagen && piezasBitmap != null && !piezasBitmap.isEmpty()) {
                    // Usar imagen - el índice de la imagen es el valorPieza
                    if (valorPieza >= 0 && valorPieza < piezasBitmap.size() && piezasBitmap.get(valorPieza) != null) {
                        view.setImageBitmap(piezasBitmap.get(valorPieza));
                        view.setBackground(null);
                    }
                } else {
                    // Usar colores (modo letras)
                    view.setImageDrawable(null);
                    view.setBackgroundColor(getColorForPiece(valorPieza));
                }
            }
        }
    }


    private int getColorForPiece(int pieceNumber) {
        int[] colors = {
                0xFF37F802, 0xFF4CAF50, 0xFFBCDC3E,
                0xFF2196F3, 0xFF03A9F4, 0xFF00BCD4,
                0xFFFF9800, 0xFFFF5722, 0xFF795548
        };
        if (pieceNumber >= 0 && pieceNumber < colors.length) {
            return colors[pieceNumber];
        }
        return 0xFF666666;
    }

    private void showRecords() {
        ArrayList<RecordsController.Record> records = recordsController.getRecordsBySize(3);

        StringBuilder recordsText = new StringBuilder();
        if (records.isEmpty()) {
            recordsText.append("No hay records aún");
        } else {
            for (int i = 0; i < Math.min(records.size(), 5); i++) {
                RecordsController.Record record = records.get(i);
                recordsText.append(i + 1).append(". ")
                        .append(record.getName()).append(" - ")
                        .append(record.getFormattedTime()).append("\n");
            }
        }
        tvRecordsList.setText(recordsText.toString());
    }



    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar borrado")
                .setMessage("¿Estás seguro de que quieres borrar TODOS los records?")
                .setPositiveButton("Sí, borrar", (dialog, which) -> deleteAllRecords())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteAllRecords() {
        boolean success = recordsController.deleteAllRecords();
        if (success) {
            Toast.makeText(this, "Todos los records han sido borrados", Toast.LENGTH_SHORT).show();
            showRecords(); // Actualizar la vista
        } else {
            Toast.makeText(this, "Error al borrar los records", Toast.LENGTH_SHORT).show();
        }
    }
    private void saveRecord() {
        // AÑADIR esta validación al inicio
        if (usedSolver) {
            Toast.makeText(this, "❌ No puedes guardar record cuando usas el resolver automático", Toast.LENGTH_LONG).show();
            return;
        }

        String playerName = etPlayerName.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, "Ingresa un nickname", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tu código existente para calcular tiempo
        long elapsedSeconds = (SystemClock.elapsedRealtime() - chronometer.getBase()) / 1000;

        if (elapsedSeconds <= 0) {
            Toast.makeText(this, "Tiempo no válido para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        long result = recordsController.insertRecord(playerName, elapsedSeconds, 3);

        if (result != -1) {
            Toast.makeText(this, "¡Record guardado! 🏆", Toast.LENGTH_SHORT).show();
            etPlayerName.setText("");
            showRecords();
        } else {
            Toast.makeText(this, "Error al guardar record", Toast.LENGTH_SHORT).show();
        }
    }

    public class RecordsActivity extends AppCompatActivity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_records); // debe existir activity_records.xml
        }


    }

    private void mostrarInfoSolucion() {
        if (solutionSteps != null) {
            int totalMovimientos = solutionSteps.size() - 1;
            String info = "Solución encontrada en " + totalMovimientos + " movimientos";
            Toast.makeText(this, info, Toast.LENGTH_LONG).show();
            Log.d("PuzzleSolver", info);
        }
    }
}


