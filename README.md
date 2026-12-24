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
| UC17 | Spring Boot REST services with JPA | `feature/uc17_spring_framework_integration_rest_services_and_jpa` |

After the use cases, three more branches were added:

| What it adds | Branch |
| --- | --- |
| MySQL as the database | `feature/mysql_database` |
| A web page for the application | `feature/web_ui` |
| H2 as the default database, MySQL with the `prod` profile | `feature/h2_default_with_mysql_profile` |

## Run it

Java 21 is needed. Maven is downloaded by the wrapper the first time.

```
git checkout develop
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

| Page | Address |
| --- | --- |
| The application | http://localhost:8080 |
| Try the API (Swagger) | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |

### Database

H2 is the default. It needs no setup, and the data is gone when the application stops. Its console is at
http://localhost:8080/h2-console, with the JDBC URL `jdbc:h2:mem:quantitymeasurementdb`, the user `sa` and no password.

To keep the history in MySQL, use the `prod` profile. It connects to `localhost:3306` as `root`, and creates the
database the first time. The password is read from the environment variable `DB_PASSWORD`. `DB_USERNAME` and `DB_URL`
can be set to use another user or server.

```
$env:DB_PASSWORD = Read-Host 'MySQL password'
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

## API

All addresses start with `/api/v1/quantities`.

| Request | What it does |
| --- | --- |
| POST `/compare` | are the two quantities equal? |
| POST `/convert` | converts the first quantity to the unit of the second |
| POST `/add` | adds them, optionally with `?targetUnit=INCHES` |
| POST `/subtract` | subtracts the second from the first, optionally with `?targetUnit=INCHES` |
| POST `/divide` | divides the first by the second |
| GET `/history/operation/{operation}` | past operations, for example `ADD` |
| GET `/history/type/{measurementType}` | past operations on one type, for example `LengthUnit` |
| GET `/history/errored` | operations that failed |
| GET `/count/{operation}` | how many of these worked |

Every POST takes the same body:

```json
{
  "thisQuantityDTO": {"value": 1.0, "unit": "FEET", "measurementType": "LengthUnit"},
  "thatQuantityDTO": {"value": 12.0, "unit": "INCHES", "measurementType": "LengthUnit"}
}
```

## Rounding

Sums and differences are rounded to two decimal places. Conversions and divisions are not rounded.
