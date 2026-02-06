package com.work.WorkLink.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserOutDto {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private float hoursBalance;
    private boolean active;
    private Long rolId;

    // OMITIR EN ACCESO A DATOS
    private Double longitud;
    private Double latitud;
}
