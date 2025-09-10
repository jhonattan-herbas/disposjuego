package com.example.a27_08_2025;

import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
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
import java.util.Collections;
import java.util.List;

import android.graphics.drawable.BitmapDrawable; // Para asignar Bitmaps a ImageV
import android.util.Log; // Para depuración
import android.widget.ImageView; // Cambiado de TextView
import android.widget.TextView; // Puedes mantenerlo si tienes otros TextViews, o quitarlo

public class MainActivity extends AppCompatActivity {


    ImageView tva, tvb, tvc, tvd, tve, tvf, tvg, tvh, tvx;
    Button btDes;

    // Nuevo botón e ImageView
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
        tva = findViewById(R.id.tva); // Asumiendo que mantuviste los IDs
        tvb = findViewById(R.id.tvb);
        tvc = findViewById(R.id.tvc);
        tvd = findViewById(R.id.tvd);
        tve = findViewById(R.id.tve);
        tvf = findViewById(R.id.tvf);
        tvg = findViewById(R.id.tvg);
        tvh = findViewById(R.id.tvh);
        tvx = findViewById(R.id.tvx);

        vPiezasPuzzle.add(tva);
        vPiezasPuzzle.add(tvb);
        vPiezasPuzzle.add(tvc);
        vPiezasPuzzle.add(tvd);
        vPiezasPuzzle.add(tve);
        vPiezasPuzzle.add(tvf);
        vPiezasPuzzle.add(tvg);
        vPiezasPuzzle.add(tvh);
        vPiezasPuzzle.add(tvx);


        btDes = findViewById(R.id.btDes);

        btnUploadImage = findViewById(R.id.btnUploadImage); // Asegúrate de que el ID es correcto en tu XML
        imageViewPuzzlePreview = findViewById(R.id.imageViewPuzzle); // Asegúrate de que el ID es correcto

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

        /*btDes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                desordenar();
            }
        });*/

        btDes.setOnClickListener(v -> {
            if (puzzleConImagen && !piezasBitmap.isEmpty()) {
                desordenarPuzzleImagen();
            } else {
                // Lógica para desordenar letras si quieres mantenerla como fallback
                Toast.makeText(this, "Sube una imagen primero para desordenarla", Toast.LENGTH_SHORT).show();
                // desordenarPuzzleLetras(); // Si tienes una función separada para letras
            }
        });

        // Listener para el nuevo botón de subir imagen
        btnUploadImage.setOnClickListener(v -> {
            // Lanza el selector de imágenes de la galería
            pickImageLauncher.launch("image/*");
        });

        /*for(int i = 0; i < vPiezasPuzzle.size();i++){
            final int x = i;
            vPiezasPuzzle.get(x).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    int columnaNodo = x % 3;
                    int filaNodo = x / 3;

                    if((filaNodo == filaPivot && Math.abs(columnaNodo - columnaPivot) == 1) || (columnaNodo == columnaPivot && Math.abs(filaNodo - filaPivot) == 1)){
                        swap(x, filaNodo, columnaNodo);
                        //Toast.makeText(getApplicationContext(), "Si es adyacente", Toast.LENGTH_SHORT).show();

                    }

                    String msg = " Nodo: "+vNodo.get(x).getText()+" fila: "+filaNodo+" columna: "+columnaNodo;
                    //Toast.makeText(getApplicationContext(),msg, Toast.LENGTH_SHORT).show();
                }
            });
        }*/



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

    // Método mejorado para dividir el bitmap en piezas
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

    private void asignarPiezasALayout() {
        if (piezasBitmap.size() < vPiezasPuzzle.size()) {
            Toast.makeText(this, "No hay suficientes piezas de imagen para el puzzle", Toast.LENGTH_SHORT).show();
            return;
        }

        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            ImageView piezaView = vPiezasPuzzle.get(i);
            if (i < piezasBitmap.size()) { // Asegurar que no nos pasemos del índice
                if (i == posicionPivote) { // La última pieza es el hueco (o la que definas como pivote)
                    piezaView.setImageDrawable(null); // Sin imagen
                    piezaView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray)); // Color del hueco
                } else {
                    piezaView.setImageBitmap(piezasBitmap.get(i));
                    piezaView.setBackgroundResource(0); // Quitar cualquier fondo de color
                }
            }
        }
        // Asegurar que la pieza pivote actual esté visualmente vacía
        vPiezasPuzzle.get(posicionPivote).setImageDrawable(null);
        vPiezasPuzzle.get(posicionPivote).setBackgroundColor(getResources().getColor(android.R.color.darker_gray));

        actualizarPosicionPivoteInicial(); // Re-chequear posición del pivote si algo cambió
    }


    // SWAP para piezas de IMAGEN
    void swapPiezas(int clickedIndex, int newFilaPivot, int newColumnaPivot) {
        ImageView clickedView = vPiezasPuzzle.get(clickedIndex);
        ImageView pivotView = vPiezasPuzzle.get(posicionPivote);

        // Intercambiar las imágenes (Drawables)
        Drawable clickedImage = clickedView.getDrawable();
        Drawable pivotImage = pivotView.getDrawable();

        clickedView.setImageDrawable(pivotImage);
        pivotView.setImageDrawable(clickedImage);

        // Si las piezas también tienen fondos diferentes (aunque no debería ser el caso con imágenes)
        // Drawable clickedBackground = clickedView.getBackground();
        // Drawable pivotBackground = pivotView.getBackground();
        // clickedView.setBackground(pivotBackground);
        // pivotView.setBackground(clickedBackground);


        posicionPivote = clickedIndex;
        filaPivot = newFilaPivot;
        columnaPivot = newColumnaPivot;
    }


    void desordenarPuzzleImagen() {
        if (piezasBitmap.isEmpty() || piezasBitmap.size() < vPiezasPuzzle.size()) {
            Toast.makeText(this, "Carga una imagen y asegúrate de que se dividió correctamente", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear una lista de Drawables (o Bitmaps) de las piezas actuales en la UI
        List<Drawable> drawablesActuales = new ArrayList<>();
        for (ImageView piezaView : vPiezasPuzzle) {
            drawablesActuales.add(piezaView.getDrawable()); // Puede ser null para el hueco
        }

        Collections.shuffle(drawablesActuales); // Mezclar los drawables

        // Reasignar los drawables mezclados a los ImageViews
        for (int i = 0; i < vPiezasPuzzle.size(); i++) {
            vPiezasPuzzle.get(i).setImageDrawable(drawablesActuales.get(i));
            // Si el drawable es null, es el hueco, asegúrate de que tenga el fondo correcto
            if (drawablesActuales.get(i) == null) {
                vPiezasPuzzle.get(i).setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            } else {
                vPiezasPuzzle.get(i).setBackgroundResource(0); // Sin fondo si tiene imagen
            }
        }
        actualizarPosicionPivoteInicial(); // Encontrar dónde quedó el hueco
    }


    // Método para encontrar y establecer la posición del pivote (el hueco)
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

    /*void swap(int x, int fNodo, int cNodo){
        String msg = vNodo.get(x).getText().toString();
        Drawable color = vNodo.get(x).getBackground();
        vNodo.get(x).setText(vNodo.get(posicionPivote).getText());
        vNodo.get(x).setBackground(vNodo.get(posicionPivote).getBackground());

        vNodo.get(posicionPivote).setText(msg);
        vNodo.get(posicionPivote).setBackground(color);


        posicionPivote = x;
        filaPivot = fNodo;
        columnaPivot = cNodo;
    }*/

    /*void desordenar() {
        // Guardamos los textos originales con sus colores
        List<String> textos = new ArrayList<>();
        List<Drawable> colores = new ArrayList<>();

        for (TextView tv : vNodo) {
            textos.add(tv.getText().toString());
            colores.add(tv.getBackground());
        }

        // Creamos una lista de índices [0..8]
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < vNodo.size(); i++) {
            indices.add(i);
        }

        // Mezclamos los índices
        java.util.Collections.shuffle(indices);

        // Reasignamos textos y colores según el nuevo orden
        for (int i = 0; i < vNodo.size(); i++) {
            vNodo.get(i).setText(textos.get(indices.get(i)));
            vNodo.get(i).setBackground(colores.get(indices.get(i)));
        }

        // 🔥 Buscar dónde quedó la X (el hueco)
        for (int i = 0; i < vNodo.size(); i++) {
            if (vNodo.get(i).getText().toString().equals("X")) {
                posicionPivote = i;
                filaPivot = i / 3;
                columnaPivot = i % 3;
                break;
            }
        }
    }*/
    }
