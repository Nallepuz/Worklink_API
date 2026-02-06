package com.work.WorkLink.Dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignedInDto {

    @NotBlank(message = "El comentario es obligatorio")
    @Size(min = 10, message = "El comentario debe tener al menos 10 caracteres")
    private String comments;
    private LocalDate date;
    private float turnCost;
    @NotNull(message = "El confirmed es obligatorio")
    private Boolean confirmed;
    @NotNull(message = "El userId es obligatorio")
    private Long userId;
    @NotNull(message = "El turnId es obligatorio")
    private Long turnId;
}
