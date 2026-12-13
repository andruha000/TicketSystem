package ru.stepup.aviatickets.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.stepup.aviatickets.exception.ServiceException;
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.FlightService;
import ru.stepup.aviatickets.service.PlaneService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class FlightsController {
    private final FlightService flightService;
    private final PlaneService planeService;

    @FXML private TableView<Flight> flightsTable;
    @FXML private TableColumn<Flight, String> flightNumberColumn;
    @FXML private TableColumn<Flight, String> airplaneColumn;
    @FXML private TableColumn<Flight, String> departureCityColumn;
    @FXML private TableColumn<Flight, String> arrivalCityColumn;
    @FXML private TableColumn<Flight, String> departureTimeColumn;
    @FXML private TableColumn<Flight, String> arrivalTimeColumn;
    @FXML private TableColumn<Flight, Integer> freeSeatsColumn;
    @FXML private TableColumn<Flight, String> startPriceColumn;
    @FXML private TableColumn<Flight, String> dateCreation;
    @FXML private TableColumn<Flight, String> additionalColumn1;
    @FXML private TableColumn<Flight, String> additionalColumn2;
    @FXML private Label flightCount;
    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private ToggleButton domesticButton;
    @FXML private ToggleButton internationalButton;
    @FXML private ToggleButton privateButton;

    private final ToggleGroup flightTypeToggleGroup = new ToggleGroup();

    public FlightsController(FlightService flightService, PlaneService planeService) {
        this.flightService = flightService;
        this.planeService = planeService;

    }

    @FXML
    public void initialize() {
        domesticButton.setToggleGroup(flightTypeToggleGroup);
        internationalButton.setToggleGroup(flightTypeToggleGroup);
        privateButton.setToggleGroup(flightTypeToggleGroup);
        configureBaseColumns();
        setupFlightTypeToggleGroup();
        setupSelectionListener();
        loadInitialFlights();
    }

    private void configureBaseColumns() {
        flightsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        flightNumberColumn.setCellValueFactory(new PropertyValueFactory<>("flightName"));
        airplaneColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAirplane().getPlaneName()));
        departureCityColumn.setCellValueFactory(new PropertyValueFactory<>("departureCity"));
        arrivalCityColumn.setCellValueFactory(new PropertyValueFactory<>("arrivalCity"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault());
        departureTimeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDepartureTime().format(formatter)));
        arrivalTimeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getArrivalTime().format(formatter)));

        freeSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("freeSeats"));
        startPriceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f ₽", cell.getValue().getStartPrice())));
        dateCreation.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateCreation().format(formatter)));
    }

    private void setupFlightTypeToggleGroup() {
        flightTypeToggleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String type = ((ToggleButton)newVal).getText();
                loadFlightsByType(type);
            }
        });

        domesticButton.setSelected(true);
    }

    private void loadInitialFlights() {
        loadFlightsByType("Внутренние");
    }

    private void loadFlightsByType(String type) {
        try {
            updateAdditionalColumns(type);

            List<? extends Flight> filteredFlights;
            long count;

            if ("Внутренние".equals(type)) {
                filteredFlights = flightService.getFlightsByType(DomesticFlight.class);
                count = flightService.getCountByType(DomesticFlight.class);
            }
            else if ("Международные".equals(type)) {
                filteredFlights = flightService.getFlightsByType(InternationalFlight.class);
                count = flightService.getCountByType(InternationalFlight.class);
            }
            else if ("Частные".equals(type)) {
                filteredFlights = flightService.getFlightsByType(PrivateFlight.class);
                count = flightService.getCountByType(PrivateFlight.class);
            }
            else {
                filteredFlights = List.of();
                count = 0;
            }

            flightsTable.setItems(FXCollections.observableArrayList(filteredFlights));
            updateFlightCount(count);
            flightsTable.setPlaceholder(new Label("Данных пока нет"));

        } catch (ServiceException e) {
            AlertManager.showError("Ошибка загрузки", e.getMessage());
        }
    }

    private void updateFlightCount(long count) {
        flightCount.setText(String.valueOf(count));
    }

    private void updateAdditionalColumns(String type) {
        switch (type) {
            case "Внутренние":
                additionalColumn1.setText("Региональный код");
                additionalColumn1.setCellValueFactory(cell ->
                        new SimpleStringProperty(
                                cell.getValue() instanceof DomesticFlight ?
                                        String.valueOf(((DomesticFlight) cell.getValue()).getRegionalCode()) : ""));
                additionalColumn2.setVisible(false);
                break;

            case "Международные":
                additionalColumn1.setText("Страна прибытия");
                additionalColumn2.setText("Нужна виза");
                additionalColumn2.setVisible(true);

                additionalColumn1.setCellValueFactory(cell ->
                        new SimpleStringProperty(
                                cell.getValue() instanceof InternationalFlight ?
                                        ((InternationalFlight) cell.getValue()).getArrivalCountry() : ""));

                additionalColumn2.setCellValueFactory(cell ->
                        new SimpleStringProperty(
                                cell.getValue() instanceof InternationalFlight ?
                                        (((InternationalFlight) cell.getValue()).isNeedVisa() ? "Да" : "Нет") : ""));
                break;

            case "Частные":
                additionalColumn1.setText("Организация");
                additionalColumn1.setCellValueFactory(cell ->
                        new SimpleStringProperty(
                                cell.getValue() instanceof PrivateFlight ?
                                        ((PrivateFlight) cell.getValue()).getOrganization() : ""));
                additionalColumn2.setVisible(false);
                break;
        }
        flightsTable.refresh();
    }

    private void setupSelectionListener() {
        flightsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean isSelected = newSelection != null;
                    deleteButton.setDisable(!isSelected);
                    updateButton.setDisable(!isSelected);
                });
    }

    @FXML
    private void onAddFlight() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_flight.fxml"));
            loader.setControllerFactory(param -> new AddFlightController(flightService, planeService));

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Добавить рейс");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            refreshFlights();
        } catch (IOException e) {
            AlertManager.showError("Ошибка", "Не удалось открыть форму добавления");
        }
    }

    @FXML
    private void onUpdateFlight() {
        Flight selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_flight.fxml"));
                loader.setControllerFactory(param -> new AddFlightController(flightService, planeService));

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load()));
                AddFlightController controller = loader.getController();
                controller.setFlightForEdit(selected);

                stage.setTitle("Редактировать рейс");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();

                refreshFlights();
            } catch (IOException e) {
                AlertManager.showError("Ошибка", "Не удалось открыть форму редактирования");
            }
        }
    }

    @FXML
    private void onDeleteFlight() {
        Flight selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                flightService.delete(selected.getId());
                refreshFlights();
                AlertManager.showInformation("Успех", "Рейс успешно удален");
            } catch (Exception e) {
                AlertManager.showError("Ошибка удаления", e.getMessage());
            }
        }
    }

    private void refreshFlights() {
        String currentType = ((ToggleButton)flightTypeToggleGroup.getSelectedToggle()).getText();
        loadFlightsByType(currentType);
    }
}