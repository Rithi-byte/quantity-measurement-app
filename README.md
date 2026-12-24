# Quantity Measurement App

A Java application that compares, converts and calculates quantities in different units.

| Measurement | Units |
| --- | --- |
| Length | FEET, INCHES, YARDS, CENTIMETERS |
| Weight | KILOGRAM, GRAM, POUND |
| Volume | LITRE, MILLILITRE, GALLON |
| Temperature | CELSIUS, FAHRENHEIT, KELVIN (compare and convert only) |

## Branches

- `main` has this README
- `develop` has the complete application
- each use case has its own feature branch, listed below

## Use cases

| Use case | What it adds | Branch |
| --- | --- | --- |
| UC1 | Compare two lengths in feet | `feature/uc1_feet_measurement_equality` |
| UC2 | Compare lengths in inches as well | `feature/uc2_feet_and_inches_measurement_equality` |
| UC3 | One class for every length unit | `feature/uc3_generic_quantity_class` |
| UC4 | Yards and centimeters | `feature/uc4_extended_unit_support` |
| UC5 | Convert a length to another unit | `feature/uc5_unit_to_unit_conversion` |
| UC6 | Add two lengths | `feature/uc6_addition_of_two_length_units` |
| UC7 | Choose the unit of the sum | `feature/uc7_addition_with_target_unit_specification` |
| UC8 | Move LengthUnit to its own file | `feature/uc8_refactoring_unit_enum_to_standalone` |
| UC9 | Kilograms, grams and pounds | `feature/uc9_weight_measurement` |
| UC10 | One generic Quantity class for every measurement | `feature/uc10_generic_quantity_class_with_unit_interface` |
| UC11 | Litres, millilitres and gallons | `feature/uc11_volume_measurement` |
| UC12 | Subtract and divide | `feature/uc12_subtraction_and_division_operations` |
| UC13 | Keep the arithmetic in one place | `feature/uc13_centralized_arithmetic_logic` |
| UC14 | Celsius, Fahrenheit and Kelvin, without arithmetic | `feature/uc14_temperature_measurement` |
| UC15 | Controller, service and repository layers | `feature/uc15_n_tier_architecture` |
| UC16 | Save measurements in a database with JDBC | `feature/uc16_database_integration_with_jdbc` |
