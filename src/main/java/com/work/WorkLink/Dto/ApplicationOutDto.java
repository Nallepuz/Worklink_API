package com.work.WorkLink.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationOutDto {

    private Long id;
    private String type;
    private String status;
    private float hoursRequested;
    private LocalDateTime created;
    private LocalTime fromTime;
    private LocalTime toTime;
    private boolean urgent;
    private LocalDateTime resolved;
    private Long userId;
    private Long resolverId;

}
