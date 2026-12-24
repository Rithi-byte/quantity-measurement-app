package com.app.quantitymeasurement;

import com.app.quantitymeasurement.controller.QuantityMeasurementController;
import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.TemperatureUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.VolumeUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.WeightUnit;
import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.app.quantitymeasurement.repository.RepositoryFactory;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import com.app.quantitymeasurement.service.QuantityMeasurementServiceImpl;
import com.app.quantitymeasurement.util.ApplicationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Starts the application: builds the layers, then leaves the work to the controller.
public class QuantityMeasurementApp {

    private static final Logger logger = LoggerFactory.getLogger(QuantityMeasurementApp.class);

    private static QuantityMeasurementApp instance;

    private final IQuantityMeasurementRepository repository;
    private final QuantityMeasurementController controller;

    private QuantityMeasurementApp() {
        ApplicationConfig config = new ApplicationConfig();
        repository = RepositoryFactory.create(config);
        controller = createController(createService(repository));
        logger.info("Application started with the {} repository", config.getRepositoryType());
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

    public void deleteAllMeasurements() {
        repository.deleteAll();
    }

    // closes the database connections; the next getInstance() starts again
    public void closeResources() {
        repository.releaseResources();
        synchronized (QuantityMeasurementApp.class) {
            instance = null;
        }
    }

    public static void main(String[] args) {
        QuantityMeasurementApp app = getInstance();
        try {
            app.runExamples();
            app.reportMeasurements();
            // start clean the next time; remove this line to keep the history
            app.deleteAllMeasurements();
        } finally {
            app.closeResources();
        }
    }

    private void runExamples() {
        logger.info("--- Length ---");
        QuantityDTO oneFoot = new QuantityDTO(1.0, LengthUnit.FEET);
        QuantityDTO twelveInches = new QuantityDTO(12.0, LengthUnit.INCHES);
        controller.performComparison(oneFoot, twelveInches);
        controller.performConversion(oneFoot, new QuantityDTO(0.0, LengthUnit.INCHES));
        controller.performAddition(oneFoot, twelveInches);
        controller.performAddition(oneFoot, twelveInches, "YARDS");

        logger.info("--- Weight ---");
        QuantityDTO tenKilograms = new QuantityDTO(10.0, WeightUnit.KILOGRAM);
        controller.performSubtraction(tenKilograms, new QuantityDTO(5000.0, WeightUnit.GRAM));
        controller.performDivision(tenKilograms, new QuantityDTO(5.0, WeightUnit.KILOGRAM));

        logger.info("--- Volume ---");
        controller.performConversion(
                new QuantityDTO(1.0, VolumeUnit.GALLON), new QuantityDTO(0.0, VolumeUnit.LITRE));

        logger.info("--- Temperature ---");
        QuantityDTO hundredCelsius = new QuantityDTO(100.0, TemperatureUnit.CELSIUS);
        controller.performComparison(hundredCelsius, new QuantityDTO(212.0, TemperatureUnit.FAHRENHEIT));

        logger.info("--- Errors ---");
        try {
            controller.performAddition(hundredCelsius, new QuantityDTO(50.0, TemperatureUnit.CELSIUS));
        } catch (QuantityMeasurementException e) {
            logger.info("Output: {}", e.getMessage());
        }
        try {
            controller.performAddition(oneFoot, tenKilograms);
        } catch (QuantityMeasurementException e) {
            logger.info("Output: {}", e.getMessage());
        }
    }

    private void reportMeasurements() {
        logger.info("--- Saved measurements: {} ---", repository.getTotalCount());
        for (QuantityMeasurementEntity entity : repository.getAllMeasurements()) {
            logger.info("{} {}", entity.getCreatedAt(), entity);
        }
        logger.info("Length measurements: {}", repository.getMeasurementsByType("LengthUnit").size());
        logger.info("Add operations: {}", repository.getMeasurementsByOperation("ADD").size());
        logger.info("Connection pool: {}", repository.getPoolStatistics());
    }
}
