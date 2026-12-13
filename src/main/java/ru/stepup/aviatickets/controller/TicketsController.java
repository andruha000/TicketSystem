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
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.FlightService;
import ru.stepup.aviatickets.service.PassengerService;
import ru.stepup.aviatickets.service.TicketService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class TicketsController {

    private final TicketService ticketService;
    private final FlightService flightService;
    private final PassengerService passengerService;

    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, String> passengerColumn;
    @FXML private TableColumn<Ticket, String> flightColumn;
    @FXML private TableColumn<Ticket, String> typeColumn;
    @FXML private TableColumn<Ticket, String> seatColumn;
    @FXML private TableColumn<Ticket, Double> priceColumn;
    @FXML private TableColumn<Ticket, String> dateCreation;
    @FXML private Button deleteButton;
    @FXML private Label ticketCount;

    public TicketsController(TicketService ticketService, FlightService flightService, PassengerService passengerService) {
        this.ticketService = ticketService;
        this.flightService = flightService;
        this.passengerService = passengerService;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadAllTickets();
        setupSelectionListener();
    }

    private void setupTableColumns() {

        ticketsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        passengerColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPassenger().getFullName()));

        flightColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFlight().getFlightName()));
        typeColumn.setCellValueFactory(cellData -> {
            Ticket ticket = cellData.getValue();
            if (ticket instanceof EconomyTicket) {
                return new SimpleStringProperty("Эконом");
            } else if (ticket instanceof BusinessTicket) {
                return new SimpleStringProperty("Бизнес");
            } else {
                return new SimpleStringProperty("Первый класс");
            }
        });
        seatColumn.setCellValueFactory(new PropertyValueFactory<>("seatNumber"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault());
        dateCreation.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateCreation().format(formatter)));

        priceColumn.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f ₽", price));
                }
            }
        });
    }

    private void setupSelectionListener() {
        ticketsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean isSelected = newSelection != null;
                    deleteButton.setDisable(!isSelected);
                });
    }

    private void loadAllTickets() {
        try {
            List<Ticket> allTickets = ticketService.findAll();
            ticketsTable.setItems(FXCollections.observableArrayList(allTickets));
            updateTicketCount(ticketService.count());
            ticketsTable.setPlaceholder(new Label("Данных пока нет"));
        } catch (Exception e) {
            AlertManager.showError("Ошибка загрузки", e.getMessage());
        }
    }

    private void updateTicketCount(long count) {
        ticketCount.setText("" + count);
    }

    @FXML
    private void onAddTicket() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add_ticket.fxml"));
            loader.setControllerFactory(param -> new AddTicketController(ticketService, flightService, passengerService));

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Продать билет");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadAllTickets();
        } catch (IOException e) {
            AlertManager.showError("Ошибка", "Не удалось открыть форму добавления");
        }
    }

    @FXML
    private void onDeleteTicket() {
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                ticketService.delete(selected.getId());
                loadAllTickets();
                AlertManager.showInformation("Успех", "Билет успешно возвращен");
            } catch (Exception e) {
                AlertManager.showError("Ошибка удаления", e.getMessage());
            }
        }
    }
}