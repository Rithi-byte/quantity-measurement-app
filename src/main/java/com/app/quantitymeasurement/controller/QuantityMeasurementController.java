package com.app.quantitymeasurement.controller;

import com.app.quantitymeasurement.model.OperationType;
import com.app.quantitymeasurement.model.QuantityInputDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Turns web requests into service calls. Errors are handled in one place, GlobalExceptionHandler.
@RestController
@RequestMapping("/api/v1/quantities")
@Tag(name = "Quantity Measurements", description = "Compare, convert and calculate quantities, and see the history")
public class QuantityMeasurementController {

    private final IQuantityMeasurementService service;

    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = service;
    }

    @Operation(summary = "Check if two quantities are equal")
    @PostMapping("/compare")
    public QuantityMeasurementDTO performComparison(@Valid @RequestBody QuantityInputDTO input) {
        return service.compare(input.getThisQuantityDTO(), input.getThatQuantityDTO());
    }

    @Operation(summary = "Convert the first quantity to the unit of the second")
    @PostMapping("/convert")
    public QuantityMeasurementDTO performConversion(@Valid @RequestBody QuantityInputDTO input) {
        return service.convert(input.getThisQuantityDTO(), input.getThatQuantityDTO());
    }

    @Operation(summary = "Add two quantities")
    @PostMapping("/add")
    public QuantityMeasurementDTO performAddition(
            @Valid @RequestBody QuantityInputDTO input,
            @Parameter(description = "Unit of the answer, for example INCHES. The first quantity's unit if left out.")
            @RequestParam(required = false) String targetUnit) {
        return service.add(input.getThisQuantityDTO(), input.getThatQuantityDTO(), targetUnit);
    }

    @Operation(summary = "Subtract the second quantity from the first")
    @PostMapping("/subtract")
    public QuantityMeasurementDTO performSubtraction(
            @Valid @RequestBody QuantityInputDTO input,
            @Parameter(description = "Unit of the answer, for example INCHES. The first quantity's unit if left out.")
            @RequestParam(required = false) String targetUnit) {
        return service.subtract(input.getThisQuantityDTO(), input.getThatQuantityDTO(), targetUnit);
    }

    @Operation(summary = "Divide the first quantity by the second")
    @PostMapping("/divide")
    public QuantityMeasurementDTO performDivision(@Valid @RequestBody QuantityInputDTO input) {
        return service.divide(input.getThisQuantityDTO(), input.getThatQuantityDTO());
    }

    @Operation(summary = "All operations of one kind, for example ADD")
    @GetMapping("/history/operation/{operation}")
    public List<QuantityMeasurementDTO> getOperationHistory(@PathVariable OperationType operation) {
        return service.getHistoryByOperation(operation);
    }

    @Operation(summary = "All operations on one measurement type, for example LengthUnit")
    @GetMapping("/history/type/{measurementType}")
    public List<QuantityMeasurementDTO> getMeasurementTypeHistory(@PathVariable String measurementType) {
        return service.getHistoryByMeasurementType(measurementType);
    }

    @Operation(summary = "All operations that failed")
    @GetMapping("/history/errored")
    public List<QuantityMeasurementDTO> getErrorHistory() {
        return service.getErrorHistory();
    }

    @Operation(summary = "How many operations of one kind have worked")
    @GetMapping("/count/{operation}")
    public long getOperationCount(@PathVariable OperationType operation) {
        return service.getOperationCount(operation);
    }
}
