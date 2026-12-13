package ru.stepup.aviatickets.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.stepup.aviatickets.model.Gender;
import ru.stepup.aviatickets.model.Passenger;
import ru.stepup.aviatickets.service.PassengerService;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AddPassengerController {
    @FXML private TextField fullNameField;
    @FXML private TextField passportField;
    @FXML private DatePicker birthDatePicker;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private TextField phoneField;
    @FXML private Spinner<Double> baggageSpinner;

    private Passenger passengerToEdit;
    private final PassengerService passengerService;

    public AddPassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    public void setPassengerForEdit(Passenger passenger) {
        this.passengerToEdit = passenger;
        fillFormWithPassengerData();
    }

    @FXML
    private void initialize() {
        setupGenderComboBox();
        setupBaggageSpinner();
        setupDatePicker();
    }

    private void setupGenderComboBox() {
        genderComboBox.getItems().addAll(Gender.values());

        genderComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Gender item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getLabel());
            }
        });

        genderComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Gender item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getLabel());
            }
        });
    }

    private void setupBaggageSpinner() {
        SpinnerValueFactory.DoubleSpinnerValueFactory factory =
                new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0, 100.0, 0.0, 0.5);
        baggageSpinner.setValueFactory(factory);
        baggageSpinner.setEditable(true);
    }

    private void setupDatePicker() {
        birthDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });
    }

    private void fillFormWithPassengerData() {
        fullNameField.setText(passengerToEdit.getFullName());
        passportField.setText(String.valueOf(passengerToEdit.getPassportNumber()));
        birthDatePicker.setValue(passengerToEdit.getBirthDate());
        genderComboBox.setValue(passengerToEdit.getGender());
        phoneField.setText(passengerToEdit.getPhoneNumber());
        baggageSpinner.getValueFactory().setValue(passengerToEdit.getBaggageWeight());

        if (passengerToEdit != null) {
            birthDatePicker.setDisable(true);
            genderComboBox.setDisable(true);
        }
    }

    @FXML
    private void onSave() {
        try {
            if (!validateForm()) {
                return;
            }

            Passenger passenger = createPassengerFromForm();

            if (passengerToEdit != null) {
                passengerService.update(passenger);
                AlertManager.showInformation("Успех", "Данные пассажира обновлены");
            } else {
                passengerService.create(passenger);
                AlertManager.showInformation("Успех", "Пассажир добавлен");
            }

            closeWindow();
        } catch (Exception e) {
            AlertManager.showError("Ошибка", e.getMessage());
        }
    }

    private boolean validateForm() {
        if (isFieldEmpty(fullNameField, "ФИО")) {
            return false;
        }

        if (isFieldEmpty(passportField, "Номер паспорта")) {
            return false;
        }

        if (!isValidPassportNumber(passportField.getText().trim())) {
            AlertManager.showError("Ошибка", "Номер паспорта должен содержать только цифры");
            passportField.requestFocus();
            return false;
        }

        if (birthDatePicker.getValue() == null) {
            AlertManager.showError("Ошибка", "Укажите дату рождения");
            birthDatePicker.requestFocus();
            return false;
        }

        if (genderComboBox.getValue() == null) {
            AlertManager.showError("Ошибка", "Выберите пол");
            genderComboBox.requestFocus();
            return false;
        }

        return !isFieldEmpty(phoneField, "Номер телефона");
    }

    private boolean isFieldEmpty(TextField field, String fieldName) {
        if (field.getText().trim().isEmpty()) {
            AlertManager.showError("Ошибка", fieldName + " не может быть пустым");
            field.requestFocus();
            return true;
        }
        return false;
    }

    private boolean isValidPassportNumber(String passport) {
        return passport.matches("\\d+");
    }

    private Passenger createPassengerFromForm() {
        String fullName = fullNameField.getText().trim();
        int passportNumber = Integer.parseInt(passportField.getText().trim());
        LocalDate birthDate = birthDatePicker.getValue();
        Gender gender = genderComboBox.getValue();
        String phoneNumber = phoneField.getText().trim();
        double baggageWeight = baggageSpinner.getValue();

        return new Passenger(
                passengerToEdit != null ? passengerToEdit.getId() : 0,
                passengerToEdit != null ? passengerToEdit.getDateCreation() : LocalDateTime.now(),
                fullName,
                birthDate,
                gender,
                phoneNumber,
                passportNumber,
                baggageWeight
        );
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) fullNameField.getScene().getWindow()).close();
    }
}