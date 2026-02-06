package com.work.WorkLink.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    @Email(message = "El email no tiene un formato válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres")
    private String password;
    @Pattern(
            regexp = "^[0-9]{9}$",
            message = "El teléfono debe tener 9 dígitos numéricos"
    )
    private String phone;
    @Min(value = -1000, message = "hoursBalance no puede ser menor de -1000")
    @Max(value = 1000, message = "hoursBalance no puede ser mayor de 1000")
    private float hoursBalance;
    private boolean active;
    @NotNull(message = "El rolId es obligatorio")
    private Long rolId;

    // OMITIR EN ACCESO
    private Double longitud;
    private Double latitud;
}
