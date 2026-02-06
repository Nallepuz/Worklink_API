package com.work.WorkLink.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignedOutDto {
    private Long id;
    private String comments;
    private LocalDate date;
    private float turnCost;
    private boolean confirmed;
    private Long userId;
    private Long turnId;
}
