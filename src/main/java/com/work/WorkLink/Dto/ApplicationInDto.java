package com.work.WorkLink.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationInDto {
    @NotBlank(message = "El type es obligatorio")
    @Size(min = 5, message = "El tipo de permiso debe tener al menos 5 caracteres")
    private String type;
    @NotBlank(message = "El estado es obligatorio")
    private String status;
    private float hoursRequested;
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime fromTime;
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime toTime;
    @NotNull(message = "El urgent es obligatorio")
    private Boolean urgent;
    @NotNull(message = "El userId es obligatorio")
    private Long userId;
    @NotNull(message = "El resolverId es obligatorio")
    private Long resolverId;
}
