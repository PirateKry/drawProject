package org.example.drawproject;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import Model.*;
import Model_Rebild.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class HelloController {
    @FXML private DrCanvas_R drawingCanvas;
    @FXML private Label toolLabel;

    //защита
    @FXML private Button styleButton;

    //дабвление стилей
    @FXML private Button styleFillButton;
    @FXML private Button styleBorderButton;
    @FXML private Button styleShadowButton;

    //элементы управления кнопки выбора инструмента
    @FXML private Button circleButton;
    @FXML private Button squareButton;
    @FXML private Button triangleButton;
    @FXML private Button polygonButton;
    @FXML private Button clearButton;
    //кнопки сохранения
    @FXML private Button savePngButton;
    @FXML private Button saveTextButton;
    @FXML private Button loadTextButton;

    //элементы управления общий цвет
    @FXML private ColorPicker colorPicker;

    //элементы управления растра (параметры фигур)
    @FXML private Spinner<Double> circleRadSpinner;
    @FXML private Spinner<Double> squareASpinner;
    @FXML private Spinner<Double> squareBSpinner;
    @FXML private Spinner<Double> triangleASpinner;
    @FXML private Spinner<Double> triangleBSpinner;
    @FXML private Spinner<Double> triangleCSpinner;

    //элементы управления полигона (декораторы векторного полигона)
    @FXML private CheckBox    fillCheck;
    @FXML private ColorPicker fillColorPicker;
    @FXML private CheckBox    borderCheck;
    @FXML private ColorPicker borderColorPicker;
    @FXML private Spinner<Double> borderWidthSpinner;
    @FXML private CheckBox    shadowCheck;
    @FXML private ColorPicker shadowColorPicker;
    @FXML private Spinner<Double> shadowDxSpinner;
    @FXML private Spinner<Double> shadowDySpinner;

    private PixelFactory_R factory;

    //растровые инструменты (пишут в raster)
    private CircleTool_R   circleTool;
    private SquareTool_R   squareTool;
    private TriangleTool_R triangleTool;

    //векторный инструмент (пишет в vector через декораторы)
    private PolygonTool_R polygonTool;

    private PolygonTool_R polygonToolShAndBord;
    private String pendingStyleAction = null; // "FILL", "BORDER", "SHADOW" или null

    //инициализация
    @FXML
    public void initialize() {
        factory = new PixelFactory_R();

        //растровые инструменты
        circleTool   = new CircleTool_R(drawingCanvas, factory);
        squareTool   = new SquareTool_R(drawingCanvas, factory);
        triangleTool = new TriangleTool_R(drawingCanvas, factory);

        //векторный инструмент: декораторы применяются в момент finish()
        polygonTool = new PolygonTool_R(drawingCanvas, p -> decoratePolygon(p));

        //защита
        //polygonToolShAndBord = new PolygonTool_R(drawingCanvas, p -> decoratePolygonShadowAndBorder(p));

        styleFillButton.setOnAction(e -> {pendingStyleAction = "FILL"; toolLabel.setText("Режим: Кликните на полигон, чтобы добавить ЗАЛИВКУ");
        });

        styleBorderButton.setOnAction(e -> {pendingStyleAction = "BORDER"; toolLabel.setText("Режим: Кликните на полигон, чтобы добавить КОНТУР");
        });

        styleShadowButton.setOnAction(e -> {pendingStyleAction = "SHADOW"; toolLabel.setText("Режим: Кликните на полигон, чтобы добавить ТЕНЬ");
        });

        //при выборе обычных инструментов сбрасываем режим стиля
        circleButton.setOnAction(e -> { pendingStyleAction = null; selectTool(circleTool); });
        squareButton.setOnAction(e -> { pendingStyleAction = null; selectTool(squareTool); });
        triangleButton.setOnAction(e -> { pendingStyleAction = null; selectTool(triangleTool); });
        polygonButton.setOnAction(e -> { pendingStyleAction = null; selectTool(polygonTool); });


        //спиннеры растровых параметров
        circleRadSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 200, 20));
        squareASpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 40));
        squareBSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 40));
        triangleASpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 50));
        triangleBSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 50));
        triangleCSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 50));

        //спиннер «толкает» значение в инструмент
        circleRadSpinner.valueProperty().addListener((o, ov, nv) -> circleTool.setRad(nv));
        squareASpinner.valueProperty().addListener((o, ov, nv) -> squareTool.setA(nv));
        squareBSpinner.valueProperty().addListener((o, ov, nv) -> squareTool.setB(nv));
        triangleASpinner.valueProperty().addListener((o, ov, nv) -> triangleTool.setA(nv));
        triangleBSpinner.valueProperty().addListener((o, ov, nv) -> triangleTool.setB(nv));
        triangleCSpinner.valueProperty().addListener((o, ov, nv) -> triangleTool.setC(nv));

        //начальные значения
        circleTool.setRad(circleRadSpinner.getValue());
        squareTool.setA(squareASpinner.getValue());
        squareTool.setB(squareBSpinner.getValue());
        triangleTool.setA(triangleASpinner.getValue());
        triangleTool.setB(triangleBSpinner.getValue());
        triangleTool.setC(triangleCSpinner.getValue());

        //спиннеры декораторов
        borderWidthSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 20, 2));
        shadowDxSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(-50, 50, 5));
        shadowDySpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(-50, 50, 5));

        //цвет по умолчанию
        colorPicker.setValue(Color.BLACK);
        applyColor(colorPicker.getValue());
        colorPicker.setOnAction(e -> applyColor(colorPicker.getValue()));

        //обработчик событий нажатия кнопок
        //circleButton.setOnAction(e -> selectTool(circleTool));
        squareButton.setOnAction(e -> selectTool(squareTool));
        triangleButton.setOnAction(e -> selectTool(triangleTool));
        polygonButton.setOnAction(e -> selectTool(polygonTool));
        clearButton.setOnAction(e -> drawingCanvas.clear());

        //инструмент по умолчанию
        selectTool(circleTool);

        savePngButton.setOnAction(e -> onSavePng());
        saveTextButton.setOnAction(e -> onSaveText());
        loadTextButton.setOnAction(e -> onLoadText());

        styleButton.setOnAction(e -> {
            pendingStyleAction = "ALL_STYLES";
            toolLabel.setText("Режим: Кликните на полигон, чтобы применить стиль (Красная заливка, Синяя тень, Зеленый контур)");
        });

        drawingCanvas.setOnMouseClicked(e -> {
            // 1. Проверяем логику стилей
            if (pendingStyleAction != null) {
                int index = drawingCanvas.findShapeIndexAt(e.getX(), e.getY());
                if (index != -1) {
                    Shape currentShape = drawingCanvas.getVector().get(index);
                    Shape newShape = rebuildShapeWithStyle(currentShape, pendingStyleAction);

                    drawingCanvas.getVector().set(index, newShape);
                    drawingCanvas.repaint();
                    pendingStyleAction = null;
                }
                return; // Если в режиме стиля — дальше не идем
            }

            // 2. ЛОГИКА ЗАВЕРШЕНИЯ ПОЛИГОНА (двойной клик)
            if (e.getClickCount() == 2 && drawingCanvas.getCurTool() instanceof PolygonTool_R pt) {
                pt.finish(); // Завершаем полигон
                drawingCanvas.repaint(); // Перерисовываем холст
            }
        });
    }

    private void onSavePng() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Сохранить PNG");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG", "*.png"));
        File file = fc.showSaveDialog(drawingCanvas.getScene().getWindow());
        if (file == null) return;
        try {
            PngSaver.save(drawingCanvas, file);
        } catch (IOException ex) {
            showError("Не удалось сохранить PNG", ex);
        }
    }

    private void onSaveText() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Сохранить вектор");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Vector text", "*.txt"));
        File file = fc.showSaveDialog(drawingCanvas.getScene().getWindow());
        if (file == null) return;
        try {
            VectorTextSaver.save(drawingCanvas.getVector(), file);   // ← только vector
        } catch (IOException ex) {
            showError("Не удалось сохранить вектор", ex);
        }
    }

    private void onLoadText() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Загрузить вектор");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Vector text", "*.txt"));
        File file = fc.showOpenDialog(drawingCanvas.getScene().getWindow());
        if (file == null) return;
        try {
            List<Shape> loaded = VectorTextLoader.load(file);

            // === ВРЕМЕННАЯ ОТЛАДКА ===
            System.out.println("Загружено фигур: " + loaded.size());
            if (loaded.isEmpty()) {
                showError("Файл пуст или формат не распознан", new Exception("Список пуст"));
                return;
            }
            // =========================

            drawingCanvas.getVector().clear();
            drawingCanvas.getVector().addAll(loaded);
            drawingCanvas.repaint();
        } catch (Exception ex) {
            showError("Не удалось загрузить вектор", ex);
        }
    }

    private void showError(String msg, Exception ex) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg + "\n" + ex.getMessage());
        a.showAndWait();
    }

    //общий цвет для всех инструментов
    private void applyColor(Color c) {
        circleTool.setColor(c);
        squareTool.setColor(c);
        triangleTool.setColor(c);
        polygonTool.setColor(c);   // цвет контура полигона
    }

    //Выбор активного инструмента
    private void selectTool(Tool tool) {
        drawingCanvas.setCurTool(tool);
        toolLabel.setText("Инструмент: " + tool.getName());
    }

    //сборка цепочки декораторов для полигона
    public Shape decoratePolygon(Polygon p) {
        Shape shape = p;

        // 1. Заливка
        if (fillCheck.isSelected()) {
            shape = new FillDecorator(shape, fillColorPicker.getValue());
        }
        // 2. Тень
        if (shadowCheck.isSelected()) {
            shape = new ShadowDecorator(shape, shadowColorPicker.getValue(),
                    shadowDxSpinner.getValue(), shadowDySpinner.getValue());
        }
        // 3. Контур
        if (borderCheck.isSelected()) {
            shape = new BorderDecorator(shape, borderColorPicker.getValue(),
                    borderWidthSpinner.getValue());
        }
        return shape;
    }




    // Добавьте этот метод в HelloController

    private Shape rebuildShapeWithStyle(Shape currentShape, String actionToReplace) {
        Polygon basePoly = drawingCanvas.getBasePolygon(currentShape);
        if (basePoly == null) return currentShape;

        // 1. Собираем параметры существующих декораторов
        Color existingFillColor = null;
        Color existingBorderColor = null;
        double existingBorderWidth = 0;
        Color existingShadowColor = null;
        double existingShadowDx = 0;
        double existingShadowDy = 0;

        Shape temp = currentShape;
        while (temp instanceof ShapeDecorator dec) {
            if (dec instanceof FillDecorator f) {
                existingFillColor = f.getFillColor();
            } else if (dec instanceof BorderDecorator b) {
                existingBorderColor = b.getStrokeColor();
                existingBorderWidth = b.getWidth();
            } else if (dec instanceof ShadowDecorator s) {
                existingShadowColor = s.getShadowColor();
                existingShadowDx = s.getDx();
                existingShadowDy = s.getDy();
            }
            temp = dec.getInner();
        }

        // 2. Обновляем параметры в зависимости от того, что мы меняем
        if (actionToReplace.equals("FILL")) {
            existingFillColor = fillColorPicker.getValue();
        } else if (actionToReplace.equals("BORDER")) {
            existingBorderColor = borderColorPicker.getValue();
            existingBorderWidth = borderWidthSpinner.getValue();
        } else if (actionToReplace.equals("SHADOW")) {
            existingShadowColor = shadowColorPicker.getValue();
            existingShadowDx = shadowDxSpinner.getValue();
            existingShadowDy = shadowDySpinner.getValue();
        } else if (actionToReplace.equals("ALL_STYLES")) {
            // Применяем заранее заданный стиль
            existingFillColor = Color.RED;
            existingShadowColor = Color.BLUE;
            existingShadowDx = 15;
            existingShadowDy = 15;
            existingBorderColor = Color.GREEN;
            existingBorderWidth = 5;
        }

        // 3. Собираем фигуру заново в ПРАВИЛЬНОМ порядке (Заливка -> Тень -> Контур)
        Shape newShape = basePoly;

        if (existingFillColor != null) {
            newShape = new FillDecorator(newShape, existingFillColor);
        }

        if (existingShadowColor != null) {
            newShape = new ShadowDecorator(newShape, existingShadowColor, existingShadowDx, existingShadowDy);
        }

        if (existingBorderColor != null) {
            newShape = new BorderDecorator(newShape, existingBorderColor, existingBorderWidth);
        }

        return newShape;
    }
}