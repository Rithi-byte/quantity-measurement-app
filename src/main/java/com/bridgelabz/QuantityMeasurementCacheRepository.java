package com.bridgelabz;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

// Keeps the history in a list, and in a file so it is still there after a restart.
public class QuantityMeasurementCacheRepository implements IQuantityMeasurementRepository {

    // another file can be chosen with -Dquantity.repository.file=...
    private static final String FILE_PROPERTY = "quantity.repository.file";
    private static final String DEFAULT_FILE = "quantity_measurements.ser";

    private static QuantityMeasurementCacheRepository instance;

    private final File file;
    private final List<QuantityMeasurementEntity> cache = new ArrayList<>();

    // not private, so that tests can use their own file
    QuantityMeasurementCacheRepository(File file) {
        this.file = file;
        loadFromDisk();
    }

    public static synchronized QuantityMeasurementCacheRepository getInstance() {
        if (instance == null) {
            instance = new QuantityMeasurementCacheRepository(
                    new File(System.getProperty(FILE_PROPERTY, DEFAULT_FILE)));
        }
        return instance;
    }

    @Override
    public synchronized void save(QuantityMeasurementEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        saveToDisk(entity);
        cache.add(entity);
    }

    // returns a copy, so callers cannot change the history
    @Override
    public synchronized List<QuantityMeasurementEntity> getAllMeasurements() {
        return new ArrayList<>(cache);
    }

    private void saveToDisk(QuantityMeasurementEntity entity) {
        boolean append = file.length() > 0;
        try (FileOutputStream out = new FileOutputStream(file, true);
                ObjectOutputStream objects =
                        append ? new AppendableObjectOutputStream(out) : new ObjectOutputStream(out)) {
            objects.writeObject(entity);
        } catch (IOException e) {
            throw new QuantityMeasurementException("Could not save to " + file, e);
        }
    }

    private void loadFromDisk() {
        if (file.length() == 0) {
            return;
        }
        try (FileInputStream in = new FileInputStream(file);
                ObjectInputStream objects = new ObjectInputStream(in)) {
            while (true) {
                cache.add((QuantityMeasurementEntity) objects.readObject());
            }
        } catch (EOFException e) {
            // reached the end of the file, everything is loaded
        } catch (IOException | ClassNotFoundException e) {
            throw new QuantityMeasurementException("Could not read " + file, e);
        }
    }
}
