package ru.stepup.aviatickets.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.sql.SQLException;

public class MainController {
    @FXML private StackPane contentArea;
    @FXML private Button flightsButton;
    @FXML private Button airplaneButton;
    @FXML private Button ticketsButton;
    @FXML private Button passengersButton;


    private ControllerFactory controllerFactory;
    private Button currentSelectedButton;

    @FXML
    public void initialize() {
        try {
            DependencyManager dependencyManager = new DependencyManager();
            this.controllerFactory = new ControllerFactory(dependencyManager);
            setupButtons();
            loadInitialView();
        } catch (SQLException e) {
            AlertManager.showError("Ошибка инициализации", "Ошибка подключения к базе данных");
            disableNavigation();
        }
    }

    private void setupButtons() {
        flightsButton.setOnAction(e -> {
            loadView("/flights.fxml");
            setActiveButton(flightsButton);
        });

        airplaneButton.setOnAction(e -> {
            loadView("/planes.fxml");
            setActiveButton(airplaneButton);
        });

        ticketsButton.setOnAction(e -> {
            loadView("/tickets.fxml");
            setActiveButton(ticketsButton);
        });

        passengersButton.setOnAction(e -> {
            loadView("/passengers.fxml");
            setActiveButton(passengersButton);
        });
    }

    private void setActiveButton(Button button) {
        if (currentSelectedButton != null) {
            currentSelectedButton.getStyleClass().remove("active");
        }
        button.getStyleClass().add("active");
        currentSelectedButton = button;
    }

    private void loadInitialView() {
        loadView("/flights.fxml");
        setActiveButton(flightsButton);
    }


    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(controllerFactory::createController);
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            AlertManager.showError("Ошибка навигации", "Ошибка подключения к странице: " + fxmlPath);
        }
    }

    private void disableNavigation() {
        flightsButton.setDisable(true);
        ticketsButton.setDisable(true);
        passengersButton.setDisable(true);
        airplaneButton.setDisable(true);
    }
}