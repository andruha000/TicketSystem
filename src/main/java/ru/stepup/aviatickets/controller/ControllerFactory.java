package ru.stepup.aviatickets.controller;

public class ControllerFactory {
    private final DependencyManager dependencyManager;

    public ControllerFactory(DependencyManager dependencyManager) {
        this.dependencyManager = dependencyManager;
    }

    public Object createController(Class<?> controllerClass) {
        try {
            if (FlightsController.class.equals(controllerClass)) {
                return new FlightsController(
                        dependencyManager.getFlightService(),
                        dependencyManager.getPlaneService()
                );
            }
            if (TicketsController.class.equals(controllerClass)) {
                return new TicketsController(
                        dependencyManager.getTicketService(),
                        dependencyManager.getFlightService(),
                        dependencyManager.getPassengerService()
                );
            }
            if (PassengersController.class.equals(controllerClass)) {
                return new PassengersController(
                        dependencyManager.getPassengerService()
                );
            }
            if (PlanesController.class.equals(controllerClass)) {
                return new PlanesController(
                        dependencyManager.getPlaneService()
                );
            }
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            AlertManager.showError("Ошибка", "Ошибка создания контроллера: " + controllerClass.getSimpleName());
            throw new RuntimeException(e);
        }
    }
}