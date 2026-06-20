package org.example.java_lab2_280117;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.logging.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

public class Main extends Application {
    private Stage primaryStage;
    private ImageView originalImageView;
    private ImageView processedImageView;

    private Button btnScale;
    private Button btnExecute;
    private Button btnSave;
    private Button btnRotateLeft;
    private Button btnRotateRight;
    private ComboBox<String> comboOperations;

    private Image originalImage;
    private Image processedImage;
    private boolean isImageProcessed = false;

    private static final Logger logger = Logger.getLogger(Main.class.getName());


    static {
        try {
            // True -> appending to file
            FileHandler fh = new FileHandler("app.log", true);
            fh.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("[").append(String.format("%1$tF %1$tT", record.getMillis())).append("] ");
                    sb.append("[").append(record.getLevel()).append("] ");
                    sb.append(record.getMessage()).append(System.lineSeparator());
                    if (record.getThrown() != null) {
                        StringWriter sw = new StringWriter();
                        PrintWriter pw = new PrintWriter(sw);
                        record.getThrown().printStackTrace(pw);
                        sb.append(sw.toString()).append(System.lineSeparator());
                    }
                    return sb.toString();
                }
            });
            logger.addHandler(fh);
        } catch (IOException e) {
            System.err.println("Nie udało się zainicjalizować pliku logów: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Przetwarzanie Obrazow");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Header
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        //headerBox.setStyle("-fx-background-color: #00ffaa");
        Label titleLabel = new Label("Aplikacja do przetwarzania obrazow");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ImageView logoView = new ImageView();
        try {
            Image logo = new Image("file:src/main/resources/images/logo.png"); // Wymagany plik logo.png
            logoView.setImage(logo);
            logoView.setFitHeight(50);
            logoView.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("Brak pliku logo.png w katalogu images.");
        }
        headerBox.getChildren().addAll(logoView, titleLabel);
        root.setTop(headerBox);

        Label welcomeLabel = new Label("Witaj! Wybierz plik obrazu, aby rozpoczac przetwarzanie.");
        welcomeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #555555;");

        // PREVIEW
        VBox centerBox = new VBox(10);
        centerBox.setAlignment(Pos.CENTER);

        HBox imagesBox = new HBox(20);
        imagesBox.setAlignment(Pos.CENTER);

        originalImageView = new ImageView();
        originalImageView.setFitWidth(300);
        originalImageView.setFitHeight(300);
        originalImageView.setPreserveRatio(true);
        originalImageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");

        processedImageView = new ImageView();
        processedImageView.setFitWidth(300);
        processedImageView.setFitHeight(300);
        processedImageView.setPreserveRatio(true);

        imagesBox.getChildren().addAll(
                new VBox(5, new Label("Oryginal:"), originalImageView),
                new VBox(5, new Label("Po zmianach:"), processedImageView)
        );
        centerBox.getChildren().addAll(welcomeLabel, imagesBox);
        root.setCenter(centerBox);

        // CONTROL PANEL
        VBox controlsBox = new VBox(15);
        controlsBox.setPadding(new Insets(20, 10, 10, 10));
        controlsBox.setAlignment(Pos.TOP_CENTER);

        // Load Image
        Button btnLoadFile = new Button("Wczytaj plik");

        // Operations
        comboOperations = new ComboBox<>();
        comboOperations.getItems().addAll("Skala szarości", "Negatyw", "Rozmycie", "Progowanie", "Konturowanie");
        comboOperations.setPromptText("Wybierz operacje");

        // Scaling Button
        btnScale = new Button("Skaluj");

        // Rotation Buttons
        btnRotateLeft = new Button("\u21BA 90°");
        btnRotateRight = new Button("90° \u21BB");
        HBox rotateBox = new HBox(10, btnRotateLeft, btnRotateRight);
        rotateBox.setAlignment(Pos.CENTER);

        // Execute
        btnExecute = new Button("Wykonaj");
        btnSave = new Button("Zapisz");

        // DEFAULT STATE
        comboOperations.setDisable(true);
        btnScale.setDisable(true);
        btnRotateLeft.setDisable(true);
        btnRotateRight.setDisable(true);

        btnExecute.setDisable(true);
        btnSave.setDisable(true);

        controlsBox.getChildren().addAll(btnLoadFile, comboOperations, btnExecute, btnScale, rotateBox, btnSave);
        root.setLeft(controlsBox);

        // FOOTER
        HBox footerBox = new HBox();
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(10, 0, 0, 0));
        Label authorLabel = new Label("Autor aplikacji: Szymon Musialik, Nr indeksu: 280117");
        footerBox.getChildren().add(authorLabel);
        root.setBottom(footerBox);

        // EVENTS
        btnLoadFile.setOnAction(e -> handleLoadFile());
        btnScale.setOnAction(e -> handleScaleOperation());
        btnExecute.setOnAction(e -> handleExecuteOperation());
        btnSave.setOnAction(e -> handleSaveFile());
        btnRotateLeft.setOnAction(e -> handleRotate(-90));
        btnRotateRight.setOnAction(e -> handleRotate(90));

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // FILE SELECTION
    private void handleLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Wybierz plik obrazu");
        // Kryterium: Wyłącznie pliki .jpg
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Obrazy JPG", "*.jpg"));

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            if (!file.getName().toLowerCase().endsWith(".jpg")) {
                showToast("Niedozwolony format pliku", Color.RED);
                return;
            }
            try {
                // CLEARING MEMORY
                originalImage = null;
                processedImage = null;
                isImageProcessed = false;
                processedImageView.setImage(null);

                Image newImage = new Image(file.toURI().toString());
                if (newImage.isError()) {
                    showToast("Nie udało się załadować pliku", Color.RED);
                } else {
                    originalImage = newImage;
                    originalImageView.setImage(originalImage);

                    comboOperations.setDisable(false);
                    btnScale.setDisable(false);
                    btnExecute.setDisable(false);
                    btnSave.setDisable(false);
                    btnRotateLeft.setDisable(false);
                    btnRotateRight.setDisable(false);

                    showToast("Pomyślnie załadowano plik", Color.GREEN);
                }
            } catch (Exception ex) {
                showToast("Nie udało się załadować pliku", Color.RED);
            }
        }
    }

    private void handleScaleOperation() {
        Stage modalStage = new Stage();
        modalStage.initModality(Modality.WINDOW_MODAL);
        modalStage.initOwner(primaryStage);
        modalStage.setTitle("Skaluj obraz");

        VBox modalRoot = new VBox(12);
        modalRoot.setPadding(new Insets(20));
        modalRoot.setAlignment(Pos.TOP_LEFT);

        // Current dimensions
        Image source = (processedImage != null) ? processedImage : originalImage;
        int currentW = (int)source.getWidth();
        int currentH = (int)source.getHeight();

        Label infoLabel = new Label("Aktualne wymiary: " + currentW + " x " + currentH + " px");
        infoLabel.setStyle("-fx-text-fill: #555555;");

        // Width
        Label labelW = new Label("Szerokość (px): ");
        TextField fieldW = new TextField(String.valueOf(currentW));
        Label errorW = new Label();
        errorW.setTextFill(Color.RED);
        errorW.setStyle("-fx-font-size: 11px;");

        // Height
        Label labelH = new Label("Wysokość (px): ");
        TextField fieldH = new TextField(String.valueOf(currentH));
        Label errorH = new Label();
        errorH.setTextFill(Color.RED);
        errorH.setStyle("-fx-font-size: 11px;");

        // Dimension Listener
        addDimensionListener(fieldW, errorW);
        addDimensionListener(fieldH, errorH);

        Button btnRestore = new Button("Przywróć oryginalne wymiary");
        btnRestore.setOnAction(e -> {
            fieldH.setText(String.valueOf((int)originalImage.getHeight()));
            fieldW.setText(String.valueOf((int)originalImage.getWidth()));
            errorH.setText("");
            errorW.setText("");
        });

        // Buttons
        HBox btnBox = new HBox(10);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        Button btnConfirm = new Button("Zmień rozmiar");
        Button btnCancel = new Button("Anuluj");

        // Cancel
        btnCancel.setOnAction(e -> {
            fieldH.clear();
            fieldW.clear();
            modalStage.close();
        });

        btnConfirm.setOnAction(e -> {
            boolean valid = true;

            // Width Validation
            String wText = fieldW.getText().trim();

            if (wText.isEmpty()) {
                errorW.setText("Pole jest wymagane");
                valid = false;
            } else {
                int w = Integer.parseInt(wText);
                if (w <= 0 || w > 3000) {
                    errorW.setText("Wartość musi być z zakresu 1-3000");
                    valid = false;
                } else {
                    errorW.setText("");
                }
            }


            // Height Validation
            String hText = fieldH.getText().trim();

            if (hText.isEmpty()) {
                errorH.setText("Pole jest wymagane");
                valid = false;
            } else {
                int h = Integer.parseInt(hText);
                if (h <= 0 || h > 3000) {
                    errorH.setText("Wartość musi być z zakresu 1-3000");
                    valid = false;
                } else {
                    errorH.setText("");
                }
            }

            if (!valid) return;

            // TODO: powtorzenie
            int newH = Integer.parseInt(fieldH.getText().trim());
            int newW = Integer.parseInt(fieldW.getText().trim());

            // Scaling Image Copy
            try {
                Image imgToScale = (processedImage != null) ? processedImage : originalImage;
                processedImage = scaleImage(imgToScale, newW, newH);
                processedImageView.setImage(processedImage);
                isImageProcessed = true;
                showToast("Obraz został przeskalowany do rozmiarów: " + newW + " x " + newH + " px.", Color.GREEN);
                modalStage.close();
            } catch (Exception ex) {
                showToast("Nie udało się przeskalować obrazu", Color.RED);
            }
        });

        btnBox.getChildren().addAll(btnConfirm, btnCancel);
        modalRoot.getChildren().addAll(
            infoLabel,
            labelW, fieldW, errorW,
            labelH, fieldH, errorH,
            btnRestore,
            btnBox
        );

        Scene modalScene = new Scene(modalRoot, 320, 310);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }

    private void addDimensionListener(TextField field, Label errorLabel) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            // Only numbers
            if (!newVal.matches("\\d*")) {
                field.setText(oldVal);
                return;
            }

            // Stay in range
            if (!newVal.isEmpty()) {
                try {
                    int val = Integer.parseInt(newVal);

                    if (val > 3000 || val < 1) {
                        field.setText(oldVal);
                    }
                }
                catch (NumberFormatException ignored) {
                    field.setText(oldVal);
                }
            }
        });
    }

    private Image scaleImage(Image source, int targetW, int targetH) {
        BufferedImage scrBuf = SwingFXUtils.fromFXImage(source, null);

        // Conversion to ARGB
        BufferedImage scaled = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.drawImage(scrBuf, 0, 0, targetW, targetH, null);
        g2d.dispose();

        return SwingFXUtils.toFXImage(scaled, null);
    }

    private void handleRotate(int degrees) {
        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            processedImage = rotateImage(source, degrees);
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            String dir = (degrees > 0) ? "prawo" : "lewo";
            showToast("Obrócono obraz w " + dir, Color.GREEN);
        } catch (Exception ex) {
            showToast("Nie udało się obrócić obrazu", Color.RED);
        }
    }

    private Image rotateImage(Image source, int degrees) {
        BufferedImage srcBuf = SwingFXUtils.fromFXImage(source, null);
        int w = srcBuf.getWidth();
        int h = srcBuf.getHeight();

        // Rotating by 90 degrees switches width and height
        int newW = (degrees == 90 || degrees == -90) ? h : w;
        int newH = (degrees == 90 || degrees == -90) ? w : h;

        BufferedImage rotated = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rotated.createGraphics();

        // Center of the new image
        AffineTransform at = new AffineTransform();
        at.translate(newW / 2.0, newH / 2.0);
        at.rotate(Math.toRadians(degrees));
        at.translate(-w / 2.0, -h / 2.0);

        g2d.setTransform(at);
        g2d.drawImage(srcBuf, 0, 0, null);
        g2d.dispose();

        return SwingFXUtils.toFXImage(rotated, null);
    }

    private void handleExecuteOperation() {
        if (comboOperations.getValue() == null) {
            showToast("Nie wybrano operacji do wykonania", Color.ORANGE);
            return;
        }

        String operation = comboOperations.getValue();
        System.out.println("Operacja: " + operation);

        switch (operation) {
            case "Skala szarości":
                applyGrayscale();
                break;
            case "Negatyw":
                applyNegative();
                break;
            case "Rozmycie":
                applyBlur();
                break;
            case "Progowanie":
                applyThresholdModal();
                break;
            case "Konturowanie":
                applyContour();
                break;
        }
    }

    private void applyContour() {
        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            int w = (int) source.getWidth();
            int h = (int) source.getHeight();
            PixelReader reader = source.getPixelReader();
            WritableImage result = new WritableImage(w, h);
            PixelWriter writer = result.getPixelWriter();

            // Jądra Sobela
            int[][] sobelX = {
                    {-1,  0,  1},
                    {-2,  0,  2},
                    {-1,  0,  1}
            };
            int[][] sobelY = {
                    {-1, -2, -1},
                    { 0,  0,  0},
                    { 1,  2,  1}
            };

            // Najpierw wyznaczamy tablicę jasności (grayscale)
            double[][] gray = new double[w][h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    Color c = reader.getColor(x, y);
                    gray[x][y] = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                }
            }

            // Obliczamy gradient Sobela dla każdego piksela
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    double gx = 0, gy = 0;
                    for (int ky = -1; ky <= 1; ky++) {
                        for (int kx = -1; kx <= 1; kx++) {
                            int nx = Math.max(0, Math.min(w - 1, x + kx));
                            int ny = Math.max(0, Math.min(h - 1, y + ky));
                            gx += sobelX[ky + 1][kx + 1] * gray[nx][ny];
                            gy += sobelY[ky + 1][kx + 1] * gray[nx][ny];
                        }
                    }
                    // Magnituda gradientu
                    double magnitude = Math.min(1.0, Math.sqrt(gx * gx + gy * gy));
                    writer.setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
                }
            }

            processedImage = result;
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            showToast("Konturowanie zostało przeprowadzone pomyślnie!", Color.GREEN);
        } catch (Exception ex) {
            showToast("Nie udało się wykonać konturowania.", Color.RED);
        }
    }

    private void applyThresholdModal() {
        Stage modalStage = new Stage();
        modalStage.initModality(Modality.WINDOW_MODAL);
        modalStage.initOwner(primaryStage);
        modalStage.setTitle("Progowanie");

        VBox modalRoot = new VBox(12);
        modalRoot.setPadding(new Insets(20));
        modalRoot.setAlignment(Pos.TOP_LEFT);

        Label promptLabel = new Label("Podaj wartość progu (0–255):");
        TextField thresholdField = new TextField("128");
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setStyle("-fx-font-size: 11px;");

        // Listener: tylko cyfry z zakresu 0–255
        thresholdField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                thresholdField.setText(oldVal);
                return;
            }
            if (!newVal.isEmpty()) {
                try {
                    int val = Integer.parseInt(newVal);
                    if (val > 255) thresholdField.setText(oldVal);
                } catch (NumberFormatException ignored) {
                    thresholdField.setText(oldVal);
                }
            }
        });

        HBox btnBox = new HBox(10);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        Button btnConfirm = new Button("Wykonaj progowanie");
        Button btnCancel  = new Button("Anuluj");

        btnCancel.setOnAction(e -> modalStage.close());

        btnConfirm.setOnAction(e -> {
            String text = thresholdField.getText().trim();
            if (text.isEmpty()) {
                errorLabel.setText("Pole jest wymagane");
                return;
            }
            int threshold = Integer.parseInt(text);
            modalStage.close();
            applyThreshold(threshold);
        });

        btnBox.getChildren().addAll(btnConfirm, btnCancel);
        modalRoot.getChildren().addAll(promptLabel, thresholdField, errorLabel, btnBox);

        Scene modalScene = new Scene(modalRoot, 300, 160);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }

    private void applyThreshold(int threshold) {
        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            int w = (int) source.getWidth();
            int h = (int) source.getHeight();
            PixelReader reader = source.getPixelReader();
            WritableImage result = new WritableImage(w, h);
            PixelWriter writer = result.getPixelWriter();

            // Próg normalizowany do zakresu 0.0–1.0
            double normalizedThreshold = threshold / 255.0;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    Color c = reader.getColor(x, y);
                    // Luminancja piksela
                    double gray = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                    // Piksel biały lub czarny w zależności od progu
                    Color bw = (gray >= normalizedThreshold) ? Color.WHITE : Color.BLACK;
                    writer.setColor(x, y, bw);
                }
            }

            processedImage = result;
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            showToast("Progowanie zostało przeprowadzone pomyślnie!", Color.GREEN);
        } catch (Exception e) {
            showToast("Nie udało się wykonać progowania.", Color.RED);
        }
    }

    private void applyBlur() {

        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            int w = (int) source.getWidth();
            int h = (int) source.getHeight();
            PixelReader reader = source.getPixelReader();
            WritableImage result = new WritableImage(w, h);
            PixelWriter writer = result.getPixelWriter();

            // Jądro Gaussa 3×3
            double[][] kernel = {
                    {1, 2, 1},
                    {2, 4, 2},
                    {1, 2, 1}
            };
            double kernelSum = 16.0;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    double r = 0, g = 0, b = 0;
                    for (int ky = -1; ky <= 1; ky++) {
                        for (int kx = -1; kx <= 1; kx++) {
                            int nx = Math.max(0, Math.min(w - 1, x + kx));
                            int ny = Math.max(0, Math.min(h - 1, y + ky));
                            Color c = reader.getColor(nx, ny);
                            double weight = kernel[ky + 1][kx + 1];
                            r += c.getRed()   * weight;
                            g += c.getGreen() * weight;
                            b += c.getBlue()  * weight;
                        }
                    }
                    writer.setColor(x, y, new Color(
                            clamp(r / kernelSum),
                            clamp(g / kernelSum),
                            clamp(b / kernelSum),
                            1.0
                    ));
                }
            }

            processedImage = result;
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            showToast("Rozmycie zastosowane pomyślnie!", Color.GREEN);
        } catch (Exception ex) {
            showToast("Nie udało się zastosować rozmycia.", Color.RED);
        }



    }

    private void applyNegative() {
        logger.info("Rozpoczęto współbieżne generowanie negatywu (max 4 wątki).");
        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            int w = (int) source.getWidth();
            int h = (int) source.getHeight();

            PixelReader reader = source.getPixelReader();
            WritableImage result = new WritableImage(w, h);
            PixelWriter writer = result.getPixelWriter();

            int[] buffer = new int[w * h];
            int numThreads = 4;
            Thread[] threads = new Thread[numThreads];
            int chunk = h / numThreads;

            for (int i = 0; i < numThreads; i++) {
                final int startY = i * chunk;
                final int endY = (i == numThreads - 1) ? h : (i + 1) * chunk;

                threads[i] = new Thread(() -> {
                    for (int y = startY; y < endY; y++) {
                        for (int x = 0; x < w; x++) {
                            Color c = reader.getColor(x, y);
                            double r = 1.0 - c.getRed();
                            double g = 1.0 - c.getGreen();
                            double b = 1.0 - c.getBlue();
                            double a = c.getOpacity();

                            int ir = Math.max(0, Math.min(255, (int) Math.round(r * 255)));
                            int ig = Math.max(0, Math.min(255, (int) Math.round(g * 255)));
                            int ib = Math.max(0, Math.min(255, (int) Math.round(b * 255)));
                            int ia = Math.max(0, Math.min(255, (int) Math.round(a * 255)));

                            buffer[y * w + x] = (ia << 24) | (ir << 16) | (ig << 8) | ib;
                        }
                    }
                });
                threads[i].start();
            }

            for (Thread t : threads) {
                t.join();
            }

            writer.setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), buffer, 0, w);

            processedImage = result;
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            showToast("Negatyw został wygenerowany pomyślnie!", Color.GREEN);
            logger.info("Negatyw zakończony sukcesem.");

        } catch (Exception ex) {
            showToast("Nie udało się wykonać negatywu.", Color.RED);
        }
    }

    private void applyGrayscale() {
        try {
            Image source = (processedImage != null) ? processedImage : originalImage;
            int w = (int)source.getWidth();
            int h = (int)source.getHeight();

            PixelReader reader = source.getPixelReader();
            WritableImage result = new WritableImage(w, h);
            PixelWriter writer = result.getPixelWriter();

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    Color c = reader.getColor(x, y);

                    double gray = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                    writer.setColor(x, y, new Color(
                        gray, gray, gray, c.getOpacity()
                    ));
                }
            }

            processedImage = result;
            processedImageView.setImage(processedImage);
            isImageProcessed = true;
            showToast("Skala szarości zastosowana pomyślnie", Color.GREEN);
        } catch (Exception ex) {
            showToast("Nie udało się zastosować skali szarości", Color.RED);
        }
    }

    // SAVING
    private void handleSaveFile() {
        Stage modalStage = new Stage();
        modalStage.initModality(Modality.WINDOW_MODAL);
        modalStage.initOwner(primaryStage);
        modalStage.setTitle("Zapisz jako");

        VBox modalRoot = new VBox(15);
        modalRoot.setPadding(new Insets(20));
        modalRoot.setAlignment(Pos.CENTER);

        if (!isImageProcessed) {
            Label warningLabel = new Label("Na pliku nie zostały wykonane żadne operacje!");
            warningLabel.setTextFill(Color.ORANGE);
            warningLabel.setStyle("-fx-font-weight: bold;");
            modalRoot.getChildren().add(warningLabel);
        }

        Label promptLabel = new Label("Podaj nazwę zapisywanego pliku:");
        TextField nameField = new TextField();
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 100) {
                nameField.setText(oldValue);
            }
        });

        HBox btnBox = new HBox(10);
        btnBox.setAlignment(Pos.CENTER);
        Button btnConfirmSave = new Button("Zapisz");
        Button btnCancel = new Button("Anuluj");

        btnCancel.setOnAction(e -> {
            nameField.clear();
            modalStage.close();
        });

        btnConfirmSave.setOnAction(e -> {
            String fileName = nameField.getText().trim();
            if (fileName.length() < 3) {
                errorLabel.setText("Nazwa pliku jest za krotka ( < 3 znaki ).");
                return;
            }

            if (fileName.length() > 100) {
                errorLabel.setText("Nazwa pliku jest za dluga ( > 100 znakow ).");
                return;
            }

            // PROCESSED IMAGE PATH BUILDER
            String userHome = System.getProperty("user.home");
            File picturesDir = new File(userHome, "Pictures");
            if (!picturesDir.exists()) {
                picturesDir = new File(userHome, "Obrazy");
            }
            if (!picturesDir.exists()) picturesDir.mkdirs();

            String finalFileName = fileName + ".jpg";
            File outputFile = new File(picturesDir, finalFileName);

            if (outputFile.exists()) {
                showToast("Plik " + finalFileName + " juz istnieje w systemie. Podaj inna nazwe pliku!", Color.RED);
                return;
            }

            try {
                Image imageToSave = (processedImage != null) ? processedImage : originalImage;
                BufferedImage bImage = SwingFXUtils.fromFXImage(imageToSave, null);

                boolean success = ImageIO.write(bImage, "jpg", outputFile);
                if (success) {
                    showToast("Zapisano obraz w pliku " + finalFileName, Color.GREEN);
                    modalStage.close();
                } else {
                    showToast("Nie udało się zapisać pliku " + finalFileName, Color.RED);
                }
            } catch (IOException ex) {
                showToast("Nie udało się zapisać pliku " + finalFileName, Color.RED);
            }
        });

        btnBox.getChildren().addAll(btnConfirmSave, btnCancel);
        modalRoot.getChildren().addAll(promptLabel, nameField, errorLabel, btnBox);

        Scene modalScene = new Scene(modalRoot, 350, 200);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }

    private double clamp(double val) {
        return Math.max(0.0, Math.min(1.0, val));
    }

    private void showToast(String message, Color bgColor) {
        Popup popup = new Popup();
        popup.setAutoFix(true);

        Label label = new Label(message);
        label.setStyle("-fx-background-color: " + toHexString(bgColor) + "; " +
                "-fx-text-fill: white; " +
                "-fx-padding: 10px; " +
                "-fx-font-size: 14px; " +
                "-fx-background-radius: 5;");

        popup.getContent().add(label);

        popup.setOnShown(e -> {
            popup.setX(primaryStage.getX() + primaryStage.getWidth() / 2 - popup.getWidth() / 2);
            popup.setY(primaryStage.getY() + primaryStage.getHeight() - 100);
        });

        popup.show(primaryStage);

        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(e -> popup.hide());
        delay.play();
    }

    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }
}