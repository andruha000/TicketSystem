package ru.stepup.aviatickets.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.*;
import ru.stepup.aviatickets.service.FlightService;
import ru.stepup.aviatickets.service.PlaneService;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class AddFlightController {
    @FXML private ComboBox<Plane> planeComboBox;
    @FXML private TextField flightNumberField;
    @FXML private TextField departureCityField;
    @FXML private TextField arrivalCityField;
    @FXML private DatePicker departureDatePicker;
    @FXML private Spinner<Integer> departureHourSpinner;
    @FXML private Spinner<Integer> departureMinuteSpinner;
    @FXML private DatePicker arrivalDatePicker;
    @FXML private Spinner<Integer> arrivalHourSpinner;
    @FXML private Spinner<Integer> arrivalMinuteSpinner;
    @FXML private Spinner<Integer> freeSeatsSpinner;
    @FXML private TextField startPriceField;
    @FXML private TextField regionalCodeField;
    @FXML private TextField arrivalCountryField;
    @FXML private CheckBox needVisaCheckBox;
    @FXML private TextField organizationField;
    @FXML private ComboBox<String> flightTypeComboBox;

    private Flight flightToEdit;
    private final FlightService flightService;
    private final PlaneService planeService;

    public AddFlightController(FlightService flightService, PlaneService planeService) {
        this.flightService = flightService;
        this.planeService = planeService;
    }

    public void setFlightForEdit(Flight flight) {
        this.flightToEdit = flight;
        fillFormWithFlightData();
    }

    @FXML
    private void initialize() {
        setupTimeSpinners();
        setupSeatsSpinner();
        setupPriceField();
        setupFlightTypeComboBox();
        loadPlanes();
    }

    private void setupTimeSpinners() {
        setupTimeSpinner(departureHourSpinner, 23, 12);
        setupTimeSpinner(departureMinuteSpinner, 59, 0);
        setupTimeSpinner(arrivalHourSpinner, 23, 14);
        setupTimeSpinner(arrivalMinuteSpinner, 59, 0);
    }

    private void setupTimeSpinner(Spinner<Integer> spinner, int max, int initial) {
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, max, initial);
        spinner.setValueFactory(factory);
        spinner.setEditable(true);

        spinner.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                spinner.getEditor().setText(oldVal);
            } else if (!newVal.isEmpty()) {
                int value = Integer.parseInt(newVal);
                if (value < 0 || value > max) {
                    spinner.getEditor().setText(oldVal);
                }
            }
        });
    }

    private void setupSeatsSpinner() {
        SpinnerValueFactory.IntegerSpinnerValueFactory seatsFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 100);
        freeSeatsSpinner.setValueFactory(seatsFactory);
        freeSeatsSpinner.setEditable(true);
    }

    private void setupPriceField() {
        startPriceField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d{0,2})?")) {
                startPriceField.setText(oldVal);
            }
        });
    }

    private void setupFlightTypeComboBox() {
        flightTypeComboBox.getItems().addAll("Внутренний", "Международный", "Частный");
        flightTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateFormFields(newVal));
    }

    private void loadPlanes() {
        try {
            planeComboBox.getItems().addAll(planeService.findAll());
        } catch (Exception e) {
            AlertManager.showError("Ошибка", "Не удалось загрузить список самолетов");
        }
    }

    private void fillFormWithFlightData() {
        try {
            planeComboBox.setValue(flightToEdit.getAirplane());
            flightNumberField.setText(flightToEdit.getFlightName());
            departureCityField.setText(flightToEdit.getDepartureCity());
            arrivalCityField.setText(flightToEdit.getArrivalCity());

            departureDatePicker.setValue(flightToEdit.getDepartureTime().toLocalDate());
            departureHourSpinner.getValueFactory().setValue(flightToEdit.getDepartureTime().getHour());
            departureMinuteSpinner.getValueFactory().setValue(flightToEdit.getDepartureTime().getMinute());

            arrivalDatePicker.setValue(flightToEdit.getArrivalTime().toLocalDate());
            arrivalHourSpinner.getValueFactory().setValue(flightToEdit.getArrivalTime().getHour());
            arrivalMinuteSpinner.getValueFactory().setValue(flightToEdit.getArrivalTime().getMinute());

            freeSeatsSpinner.getValueFactory().setValue(flightToEdit.getFreeSeats());
            startPriceField.setText(String.format("%.2f", flightToEdit.getStartPrice()));

            if (flightToEdit instanceof DomesticFlight df) {
                flightTypeComboBox.setValue("Внутренний");
                regionalCodeField.setText(String.valueOf(df.getRegionalCode()));
            } else if (flightToEdit instanceof InternationalFlight inf) {
                flightTypeComboBox.setValue("Международный");
                arrivalCountryField.setText(inf.getArrivalCountry());
                needVisaCheckBox.setSelected(inf.isNeedVisa());
            } else if (flightToEdit instanceof PrivateFlight pf) {
                flightTypeComboBox.setValue("Частный");
                organizationField.setText(pf.getOrganization());
            }
        } catch (Exception e) {
            AlertManager.showError("Ошибка", e.getMessage());
        }
    }

    private void updateFormFields(String flightType) {
        regionalCodeField.setDisable(!flightType.equals("Внутренний"));
        arrivalCountryField.setDisable(!flightType.equals("Международный"));
        needVisaCheckBox.setDisable(!flightType.equals("Международный"));
        organizationField.setDisable(!flightType.equals("Частный"));
    }

    @FXML
    private void onSave() {
        try {
            if (!validateForm()) {
                return;
            }

            Flight flight = createFlightFromForm();

            if (flightToEdit != null) {
                flightService.update(flight);
                AlertManager.showInformation("Успех", "Данные рейса обновлены");
            } else {
                flightService.create(flight);
                AlertManager.showInformation("Успех", "Рейс добавлен");
            }

            closeWindow();
        } catch (Exception e) {
            AlertManager.showError("Ошибка", e.getMessage());
        }
    }

    private boolean validateForm() {
        if (planeComboBox.getValue() == null) {
            showValidationError("Не выбран самолет", planeComboBox);
            return false;
        }

        if (isFieldEmpty(flightNumberField, "Номер рейса")) {
            return false;
        }

        if (isFieldEmpty(departureCityField, "Город вылета")) {
            return false;
        }

        if (isFieldEmpty(arrivalCityField, "Город прибытия")) {
            return false;
        }

        if (departureDatePicker.getValue() == null) {
            showValidationError("Не выбрана дата вылета", departureDatePicker);
            return false;
        }

        if (arrivalDatePicker.getValue() == null) {
            showValidationError("Не выбрана дата прибытия", arrivalDatePicker);
            return false;
        }

        if (isFieldEmpty(startPriceField, "Стартовая цена")) {
            return false;
        }

        String flightType = flightTypeComboBox.getValue();
        if (flightType == null) {
            showValidationError("Не выбран тип рейса", flightTypeComboBox);
            return false;
        }

        if (flightType.equals("Внутренний") && isFieldEmpty(regionalCodeField, "Региональный код")) {
            return false;
        }

        if (flightType.equals("Международный") && isFieldEmpty(arrivalCountryField, "Страна прибытия")) {
            return false;
        }

        return !flightType.equals("Частный") || !isFieldEmpty(organizationField, "Организация");
    }

    private boolean isFieldEmpty(TextField field, String fieldName) {
        if (field.getText().trim().isEmpty()) {
            showValidationError(fieldName + " не может быть пустым", field);
            return true;
        }
        return false;
    }

    private void showValidationError(String message, Control control) {
        AlertManager.showError("Ошибка валидации", message);
        control.requestFocus();
    }

    private Flight createFlightFromForm() {
        Plane plane = planeComboBox.getValue();
        String flightNumber = flightNumberField.getText().trim();
        String departureCity = departureCityField.getText().trim();
        String arrivalCity = arrivalCityField.getText().trim();

        LocalDateTime departureTime = LocalDateTime.of(
                departureDatePicker.getValue(),
                LocalTime.of(
                        departureHourSpinner.getValue(),
                        departureMinuteSpinner.getValue()
                )
        );

        LocalDateTime arrivalTime = LocalDateTime.of(
                arrivalDatePicker.getValue(),
                LocalTime.of(
                        arrivalHourSpinner.getValue(),
                        arrivalMinuteSpinner.getValue()
                )
        );

        int freeSeats = freeSeatsSpinner.getValue();
        double startPrice = Double.parseDouble(startPriceField.getText().trim());
        String flightType = flightTypeComboBox.getValue();

        return switch (flightType) {
            case "Внутренний" -> new DomesticFlight(
                    flightToEdit != null ? flightToEdit.getId() : 0,
                    flightToEdit != null ? flightToEdit.getDateCreation() : LocalDateTime.now(),
                    plane, flightNumber, departureCity, arrivalCity,
                    departureTime, arrivalTime, freeSeats,
                    Integer.parseInt(regionalCodeField.getText().trim()),
                    startPrice
            );
            case "Международный" -> new InternationalFlight(
                    flightToEdit != null ? flightToEdit.getId() : 0,
                    flightToEdit != null ? flightToEdit.getDateCreation() : LocalDateTime.now(),
                    plane, flightNumber, departureCity, arrivalCity,
                    departureTime, arrivalTime, freeSeats,
                    needVisaCheckBox.isSelected(),
                    arrivalCountryField.getText().trim(),
                    startPrice
            );
            case "Частный" -> new PrivateFlight(
                    flightToEdit != null ? flightToEdit.getId() : 0,
                    flightToEdit != null ? flightToEdit.getDateCreation() : LocalDateTime.now(),
                    plane, flightNumber, departureCity, arrivalCity,
                    departureTime, arrivalTime, freeSeats,
                    organizationField.getText().trim(),
                    startPrice
            );
            default -> throw new IllegalArgumentException("Неизвестный тип рейса");
        };
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) planeComboBox.getScene().getWindow()).close();
    }
}