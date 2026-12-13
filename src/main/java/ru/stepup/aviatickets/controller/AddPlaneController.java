package ru.stepup.aviatickets.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.PlaneService;

import java.time.LocalDateTime;

public class AddPlaneController {

    @FXML private TextField planeNameField;
    @FXML private Spinner<Integer> releaseYearSpinner;
    @FXML private Spinner<Integer> placeCountSpinner;
    @FXML private TextField maxFlightTimeField;
    @FXML private ComboBox<String> planeTypeComboBox;

    private Plane planeToEdit;
    private final PlaneService planeService;

    public AddPlaneController(PlaneService planeService) {
        this.planeService = planeService;
    }

    public void setPlaneForEdit(Plane plane) {
        this.planeToEdit = plane;
        fillFormWithPlaneData();
    }

    @FXML
    private void initialize() {
        SpinnerValueFactory<Integer> yearFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1900, LocalDateTime.now().getYear(), 2000);
        releaseYearSpinner.setValueFactory(yearFactory);

        SpinnerValueFactory<Integer> seatsFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 150);
        placeCountSpinner.setValueFactory(seatsFactory);

        maxFlightTimeField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d*)?")) {
                maxFlightTimeField.setText(oldVal);
            }
        });

        planeTypeComboBox.getItems().addAll(
                "Ближнемагистральный",
                "Среднемагистральный",
                "Дальнемагистральный"
        );

        planeTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateFormFields(newVal));
    }

    private void fillFormWithPlaneData() {
        planeNameField.setText(planeToEdit.getPlaneName());
        releaseYearSpinner.getValueFactory().setValue(planeToEdit.getReleaseYear());
        placeCountSpinner.getValueFactory().setValue(planeToEdit.getPlaceCount());

        if (planeToEdit instanceof ShortPlane) {
            planeTypeComboBox.setValue("Ближнемагистральный");
            maxFlightTimeField.setText(String.valueOf(planeToEdit.getMaxFlightTime()));
        } else if (planeToEdit instanceof MediumPlane) {
            planeTypeComboBox.setValue("Среднемагистральный");
            maxFlightTimeField.setText(String.valueOf(planeToEdit.getMaxFlightTime()));
        } else if (planeToEdit instanceof LongPlane) {
            planeTypeComboBox.setValue("Дальнемагистральный");
            maxFlightTimeField.setText(String.valueOf(planeToEdit.getMaxFlightTime()));
        }

        if (planeToEdit != null) {
            placeCountSpinner.setDisable(true);
            releaseYearSpinner.setDisable(true);
        }
    }

    private void updateFormFields(String planeType) {
        maxFlightTimeField.setDisable(planeType == null);
    }

    @FXML
    private void onSave() {
        try {
            if (!validateForm()) {
                return;
            }

            Plane plane = createPlaneFromForm();

            if (planeToEdit != null) {
                planeService.update(plane);
                AlertManager.showInformation("Успех", "Данные самолета обновлены");
            } else {
                planeService.create(plane);
                AlertManager.showInformation("Успех", "Самолет добавлен");
            }

            closeWindow();
        } catch (Exception e) {
            AlertManager.showError("Ошибка", e.getMessage());
        }
    }

    private boolean validateForm() {
        if (planeNameField.getText().trim().isEmpty()) {
            AlertManager.showError("Ошибка", "Введите название самолета");
            return false;
        }

        if (maxFlightTimeField.getText().trim().isEmpty()) {
            AlertManager.showError("Ошибка", "Введите максимальное время полета");
            return false;
        }

        if (planeTypeComboBox.getValue() == null) {
            AlertManager.showError("Ошибка", "Выберите тип самолета");
            return false;
        }

        return true;
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }

    private Plane createPlaneFromForm() throws IllegalArgumentException {
        String name = planeNameField.getText().trim();
        int year = releaseYearSpinner.getValue();
        int places = placeCountSpinner.getValue();
        double maxTime = Double.parseDouble(maxFlightTimeField.getText().trim());
        String type = planeTypeComboBox.getValue();

        return createPlaneInstance(type,
                planeToEdit != null ? planeToEdit.getId() : 0,
                planeToEdit != null ? planeToEdit.getDateCreation() : LocalDateTime.now(),
                name, year, places, maxTime);
    }

    private Plane createPlaneInstance(String type, int id, LocalDateTime date,
                                      String name, int year, int places, double maxTime) {
        return switch (type) {
            case "Ближнемагистральный" -> new ShortPlane(id, date, name, year, places, maxTime);
            case "Среднемагистральный" -> new MediumPlane(id, date, name, year, places, maxTime);
            case "Дальнемагистральный" -> new LongPlane(id, date, name, year, places, maxTime);
            default -> throw new IllegalArgumentException("Неизвестный тип самолета");
        };
    }

    private void closeWindow() {
        ((Stage) planeNameField.getScene().getWindow()).close();
    }
}