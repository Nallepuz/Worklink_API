package com.work.WorkLink.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolInDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    @Size(min = 15, message = "La descripcion debe tener al menos 15 caracteres")
    private String description;
    private LocalDateTime updated;
    private LocalDateTime created;
    private float accessLevel;
    @NotNull(message = "El active es obligatorio")
    private Boolean active;
}
