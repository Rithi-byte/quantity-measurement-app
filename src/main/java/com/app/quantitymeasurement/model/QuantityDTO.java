package com.app.quantitymeasurement.model;

import com.app.quantitymeasurement.unit.IMeasurable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One quantity sent by the user. The annotations check it before the service is called.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityDTO {

    private static final String TYPES = "LengthUnit|WeightUnit|VolumeUnit|TemperatureUnit";

    // Units as the outside world sees them. The service maps them to the real units by name.
    public interface IMeasurableUnit {

        String getUnitName();

        String getMeasurementType();
    }

    public enum LengthUnit implements IMeasurableUnit {
        FEET, INCHES, YARDS, CENTIMETERS;

        @Override
        public String getUnitName() {
            return name();
        }

        @Override
        public String getMeasurementType() {
            return "LengthUnit";
        }
    }

    public enum WeightUnit implements IMeasurableUnit {
        KILOGRAM, GRAM, POUND;

        @Override
        public String getUnitName() {
            return name();
        }

        @Override
        public String getMeasurementType() {
            return "WeightUnit";
        }
    }

    public enum VolumeUnit implements IMeasurableUnit {
        LITRE, MILLILITRE, GALLON;

        @Override
        public String getUnitName() {
            return name();
        }

        @Override
        public String getMeasurementType() {
            return "VolumeUnit";
        }
    }

    public enum TemperatureUnit implements IMeasurableUnit {
        CELSIUS, FAHRENHEIT, KELVIN;

        @Override
        public String getUnitName() {
            return name();
        }

        @Override
        public String getMeasurementType() {
            return "TemperatureUnit";
        }
    }

    @NotNull(message = "Value is required")
    private Double value;

    @NotEmpty(message = "Unit is required")
    private String unit;

    @NotNull(message = "Measurement type is required")
    @Pattern(regexp = TYPES, message = "Measurement type must be one of " + TYPES)
    private String measurementType;

    public QuantityDTO(double value, IMeasurableUnit unit) {
        this(value, unit.getUnitName(), unit.getMeasurementType());
    }

    // NaN and Infinity are not amounts, and a database cannot store them
    @JsonIgnore
    @AssertTrue(message = "Value must be a finite number")
    public boolean isValueFinite() {
        return value == null || Double.isFinite(value);
    }

    // FEET belongs to LengthUnit, but KILOGRAM does not. Other mistakes already have their own message above.
    @JsonIgnore
    @AssertTrue(message = "Unit must be valid for the specified measurement type")
    public boolean isUnitValidForType() {
        if (unit == null || unit.isEmpty() || measurementType == null || !measurementType.matches(TYPES)) {
            return true;
        }
        try {
            IMeasurable.fromName(measurementType, unit);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
