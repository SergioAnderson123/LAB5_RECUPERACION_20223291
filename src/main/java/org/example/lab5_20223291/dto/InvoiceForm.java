package org.example.lab5_20223291.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class InvoiceForm {

    @NotBlank(message = "El tipo es obligatorio")
    private String type;

    @NotNull(message = "La fecha es obligatoria")
    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate date;

    @NotNull(message = "El cliente es obligatorio")
    private Integer customerId;

    private List<Integer> productIds;
    private List<Integer> quantities;

}