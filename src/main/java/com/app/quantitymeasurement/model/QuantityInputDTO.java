package com.app.quantitymeasurement.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The request body of every operation: two quantities.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityInputDTO {

    // @Valid also runs the checks inside QuantityDTO
    @Valid
    @NotNull(message = "thisQuantityDTO is required")
    private QuantityDTO thisQuantityDTO;

    @Valid
    @NotNull(message = "thatQuantityDTO is required")
    private QuantityDTO thatQuantityDTO;
}
