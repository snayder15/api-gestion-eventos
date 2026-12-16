package com.gestion.eventos.api.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EventRequestDto {
    @NotBlank(message = "El nombre del evento no puede estar vacio")
    private String name;

    @NotNull(message = "La fecha no puede ser nula")
    private LocalDate date;

    @NotBlank(message = "La ubicación no puede estar vacia")
    private String location;
}
