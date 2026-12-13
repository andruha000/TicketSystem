package ru.stepup.aviatickets.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.PlaneService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PlanesController {

    private final PlaneService planeService;

    @FXML private TableView<Plane> planesTable;
    @FXML private TableColumn<Plane, String> nameColumn;
    @FXML private TableColumn<Plane, Integer> yearColumn;
    @FXML private TableColumn<Plane, Integer> seatsColumn;
    @FXML private TableColumn<Plane, Double> flightTimeColumn;
    @FXML private TableColumn<Plane, String> typeColumn;
    @FXML private TableColumn<Plane, String> dateCreation;

    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private Label planesCount;

    public PlanesController(PlaneService planeService) {
        this.planeService = planeService;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadAllPlanes();
        setupSelectionListener();
    }

    private void setupTableColumns() {

        planesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("planeName"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("releaseYear"));
        seatsColumn.setCellValueFactory(new PropertyValueFactory<>("placeCount"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault());
        dateCreation.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateCreation().format(formatter)));

        flightTimeColumn.setCellValueFactory(cellData -> {
            Plane plane = cellData.getValue();
            if (plane instanceof ShortPlane) {
                return new SimpleObjectProperty<>(plane.getMaxFlightTime());
            } else if (plane instanceof MediumPlane) {
                return new SimpleObjectProperty<>(plane.getMaxFlightTime());
            } else if (plane instanceof LongPlane) {
                return new SimpleObjectProperty<>(plane.getMaxFlightTime());
            }
            return new SimpleObjectProperty<>(0.0);
        });

        typeColumn.setCellValueFactory(cellData -> {
            Plane plane = cellData.getValue();
            if (plane instanceof ShortPlane) {
                return new SimpleStringProperty("Ближнемагистральный");
            } else if (plane instanceof MediumPlane) {
                return new SimpleStringProperty("Среднемагистральный");
            } else if (plane instanceof LongPlane) {
                return new SimpleStringProperty("Дальнемагистральный");
            }
            return new SimpleStringProperty("Неизвестный");
        });
    }

    private void setupSelectionListener() {
        planesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean isSelected = newSelection != null;
                    deleteButton.setDisable(!isSelected);
                    updateButton.setDisable(!isSelected);
                });
    }

    private void loadAllPlanes() {
        try {
            List<Plane> allPlanes = planeService.findAll();
            planesTable.setItems(FXCollections.observableArrayList(allPlanes));
            updatePlanesCount(planeService.count());
            planesTable.setPlaceholder(new Label("Данных пока нет"));
        } catch (Exception e) {
            AlertManager.showError("Ошибка загрузки", e.getMessage());
        }
    }

    private void updatePlanesCount(long count) {
        planesCount.setText("" + count);
    }

    @FXML
    private void onAddPlane() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_plane.fxml"));
            loader.setControllerFactory(param -> new AddPlaneController(planeService));

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Добавить самолет");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadAllPlanes();
        } catch (IOException e) {
            AlertManager.showError("Ошибка", "Не удалось открыть форму добавления");
        }
    }

    @FXML
    private void onUpdatePlane() {
        Plane selected = planesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_plane.fxml"));
                loader.setControllerFactory(param -> new AddPlaneController(planeService));

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load()));
                AddPlaneController controller = loader.getController();
                controller.setPlaneForEdit(selected);

                stage.setTitle("Редактировать самолет");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();

                loadAllPlanes();
            } catch (IOException e) {
                AlertManager.showError("Ошибка", "Не удалось открыть форму редактирования");
            }
        }
    }

    @FXML
    private void onDeletePlane() {
        Plane selected = planesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                planeService.delete(selected.getId());
                loadAllPlanes();
                AlertManager.showInformation("Успех", "Самолет успешно удален");
            } catch (Exception e) {
                AlertManager.showError("Ошибка удаления", e.getMessage());
            }
        }
    }
}