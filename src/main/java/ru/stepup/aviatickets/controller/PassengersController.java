package ru.stepup.aviatickets.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.Passenger;
import ru.stepup.aviatickets.service.PassengerService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PassengersController {

    private final PassengerService passengerService;

    @FXML private TableView<Passenger> passengersTable;
    @FXML private TableColumn<Passenger, String> nameColumn;
    @FXML private TableColumn<Passenger, String> passportColumn;
    @FXML private TableColumn<Passenger, String> birthDateColumn;
    @FXML private TableColumn<Passenger, String> genderColumn;
    @FXML private TableColumn<Passenger, String> phoneColumn;
    @FXML private TableColumn<Passenger, Double> baggageColumn;
    @FXML private TableColumn<Passenger, String> dateCreation;
    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private Label passengersCount;

    public PassengersController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadAllPassengers();
        setupSelectionListener();
    }

    private void setupTableColumns() {

        passengersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        nameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFullName()));
        passportColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getPassportNumber())));
        birthDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getBirthDate()
                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))));
        genderColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getGender().getLabel()));
        phoneColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPhoneNumber()));
        baggageColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getBaggageWeight()));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault());
        dateCreation.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateCreation().format(formatter)));
    }

    private void setupSelectionListener() {
        passengersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean isSelected = newSelection != null;
                    deleteButton.setDisable(!isSelected);
                    updateButton.setDisable(!isSelected);
                });
    }

    private void loadAllPassengers() {
        try {
            List<Passenger> allPassengers = passengerService.findAll();
            passengersTable.setItems(FXCollections.observableArrayList(allPassengers));
            updatePassengersCount(passengerService.count());
            passengersTable.setPlaceholder(new Label("Данных пока нет"));
        } catch (Exception e) {
            showAlert("Ошибка загрузки", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updatePassengersCount(long count) {
        passengersCount.setText("" + count);
    }

    @FXML
    private void onAddPassenger() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_passenger.fxml"));
            loader.setControllerFactory(param -> new AddPassengerController(passengerService));

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Зарегистрировать пассажира");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadAllPassengers();
        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось открыть форму добавления", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onUpdatePassenger() {
        Passenger selected = passengersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_passenger.fxml"));
                loader.setControllerFactory(param -> new AddPassengerController(passengerService));

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load()));
                AddPassengerController controller = loader.getController();
                controller.setPassengerForEdit(selected);

                stage.setTitle("Редактировать пассажира");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();

                loadAllPassengers();
            } catch (IOException e) {
                showAlert("Ошибка", "Не удалось открыть форму редактирования", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void onDeletePassenger() {
        Passenger selected = passengersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                passengerService.delete(selected.getId());
                loadAllPassengers();
                showAlert("Успех", "Пассажир успешно удален", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Ошибка удаления", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}