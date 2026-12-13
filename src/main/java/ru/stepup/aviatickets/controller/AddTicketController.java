package ru.stepup.aviatickets.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.FlightService;
import ru.stepup.aviatickets.service.PassengerService;
import ru.stepup.aviatickets.service.TicketService;

import java.time.LocalDateTime;
import java.util.List;

public class AddTicketController {
    @FXML private ComboBox<Passenger> passengerComboBox;
    @FXML private ComboBox<Flight> flightComboBox;
    @FXML private ComboBox<String> ticketTypeComboBox;
    @FXML private TextField seatNumberField;
    private final TicketService ticketService;
    private final FlightService flightService;
    private final PassengerService passengerService;

    public AddTicketController(TicketService ticketService, FlightService flightService, PassengerService passengerService) {
        this.ticketService = ticketService;
        this.flightService = flightService;
        this.passengerService = passengerService;
    }

    @FXML
    private void initialize() {
        setupTicketTypeComboBox();
        loadPassengers();
        loadFlights();
    }

    private void setupTicketTypeComboBox() {
        ticketTypeComboBox.getItems().addAll("Эконом", "Бизнес", "Первый класс");
    }

    private void loadPassengers() {
        try {
            List<Passenger> passengers = passengerService.findAll();
            passengerComboBox.getItems().setAll(passengers);
        } catch (Exception e) {
            AlertManager.showError("Ошибка", "Не удалось загрузить пассажиров: " + e.getMessage());
        }
    }

    private void loadFlights() {
        try {
            List<Flight> flights = flightService.findAll();
            flightComboBox.getItems().setAll(flights);
        } catch (Exception e) {
            AlertManager.showError("Ошибка", "Не удалось загрузить рейсы: " + e.getMessage());
        }
    }

    @FXML
    private void onSave() {
        try {
            if (!validateForm()) {
                return;
            }

            Ticket ticket = createTicketFromForm();

            ticketService.create(ticket);
            AlertManager.showInformation("Успех", "Билет добавлен");

            closeWindow();
        } catch (Exception e) {
            AlertManager.showError("Ошибка", e.getMessage());
        }
    }

    private boolean validateForm() {
        if (passengerComboBox.getValue() == null) {
            AlertManager.showError("Ошибка", "Выберите пассажира");
            passengerComboBox.requestFocus();
            return false;
        }

        if (flightComboBox.getValue() == null) {
            AlertManager.showError("Ошибка", "Выберите рейс");
            flightComboBox.requestFocus();
            return false;
        }

        if (ticketTypeComboBox.getValue() == null) {
            AlertManager.showError("Ошибка", "Выберите класс билета");
            ticketTypeComboBox.requestFocus();
            return false;
        }

        if (seatNumberField.getText().trim().isEmpty()) {
            AlertManager.showError("Ошибка", "Введите номер места");
            seatNumberField.requestFocus();
            return false;
        }

        return true;
    }

    private Ticket createTicketFromForm() {
        Passenger passenger = passengerComboBox.getValue();
        Flight flight = flightComboBox.getValue();
        String seatNumber = seatNumberField.getText().trim();
        String ticketType = ticketTypeComboBox.getValue();

        return createTicketInstance(
                ticketType,
                LocalDateTime.now(),
                passenger,
                flight,
                seatNumber
        );
    }

    private Ticket createTicketInstance(String type, LocalDateTime date,
                                        Passenger passenger, Flight flight,
                                        String seatNumber) {
        return switch (type) {
            case "Эконом" -> new EconomyTicket(0,date, passenger, flight, seatNumber, 0);
            case "Бизнес" -> new BusinessTicket(0,date, passenger, flight, seatNumber, 0);
            case "Первый класс" -> new FirstClassTicket(0,date, passenger, flight, seatNumber, 0);
            default -> throw new IllegalArgumentException("Неизвестный тип билета");
        };
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }
    private void closeWindow() {
        ((Stage) passengerComboBox.getScene().getWindow()).close();
    }
}