package com.work.WorkLink.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolOutDto {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime updated;
    private LocalDateTime created;
    private float accessLevel;
    private boolean active;
}
