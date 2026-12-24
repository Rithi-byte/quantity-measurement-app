package com.bridgelabz;

import com.bridgelabz.QuantityDTO.LengthUnit;
import com.bridgelabz.QuantityDTO.TemperatureUnit;
import com.bridgelabz.QuantityDTO.VolumeUnit;
import com.bridgelabz.QuantityDTO.WeightUnit;

// Starts the application: builds the layers, then leaves the work to the controller.
public class QuantityMeasurementApp {

    private static QuantityMeasurementApp instance;

    private final IQuantityMeasurementRepository repository;
    private final QuantityMeasurementController controller;

    private QuantityMeasurementApp() {
        repository = QuantityMeasurementCacheRepository.getInstance();
        controller = createController(createService(repository));
    }

    public static synchronized QuantityMeasurementApp getInstance() {
        if (instance == null) {
            instance = new QuantityMeasurementApp();
        }
        return instance;
    }

    // factory methods, the only place that knows which classes are used
    static IQuantityMeasurementService createService(IQuantityMeasurementRepository repository) {
        return new QuantityMeasurementServiceImpl(repository);
    }

    static QuantityMeasurementController createController(IQuantityMeasurementService service) {
        return new QuantityMeasurementController(service);
    }

    public QuantityMeasurementController getController() {
        return controller;
    }

    public IQuantityMeasurementRepository getRepository() {
        return repository;
    }

    public static void main(String[] args) {
        QuantityMeasurementApp app = getInstance();
        QuantityMeasurementController controller = app.getController();

        System.out.println("--- Length ---");
        QuantityDTO oneFoot = new QuantityDTO(1.0, LengthUnit.FEET);
        QuantityDTO twelveInches = new QuantityDTO(12.0, LengthUnit.INCHES);
        controller.performComparison(oneFoot, twelveInches);
        controller.performConversion(oneFoot, new QuantityDTO(0.0, LengthUnit.INCHES));
        controller.performAddition(oneFoot, twelveInches);
        controller.performAddition(oneFoot, twelveInches, "YARDS");

        System.out.println("--- Weight ---");
        QuantityDTO tenKilograms = new QuantityDTO(10.0, WeightUnit.KILOGRAM);
        controller.performSubtraction(tenKilograms, new QuantityDTO(5000.0, WeightUnit.GRAM));
        controller.performDivision(tenKilograms, new QuantityDTO(5.0, WeightUnit.KILOGRAM));

        System.out.println("--- Volume ---");
        controller.performConversion(
                new QuantityDTO(1.0, VolumeUnit.GALLON), new QuantityDTO(0.0, VolumeUnit.LITRE));

        System.out.println("--- Temperature ---");
        QuantityDTO hundredCelsius = new QuantityDTO(100.0, TemperatureUnit.CELSIUS);
        controller.performComparison(hundredCelsius, new QuantityDTO(212.0, TemperatureUnit.FAHRENHEIT));

        System.out.println("--- Errors ---");
        try {
            controller.performAddition(hundredCelsius, new QuantityDTO(50.0, TemperatureUnit.CELSIUS));
        } catch (QuantityMeasurementException e) {
            System.out.println(e.getMessage());
        }
        try {
            controller.performAddition(oneFoot, tenKilograms);
        } catch (QuantityMeasurementException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Operations saved so far: " + app.getRepository().getAllMeasurements().size());
    }
}
