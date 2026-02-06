package com.work.WorkLink.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "application")
@Table(name = "application")

public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String type;
    @Column
    private String status;
    @CreationTimestamp
    @Column(name = "created_date")
    private LocalDateTime created;

    @Column(name="hours_requested")
    private float hoursRequested;
    @Column(name="from_time")
    private LocalTime fromTime;
    @Column(name="to_time")
    private LocalTime toTime;

    @Column(name = "resolved_date")
    private LocalDateTime resolved;
    @Column
    private Boolean urgent;

    // RELACIÓN CON USER COMO SOLICITANTE
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    // RELACIÓN CON USER COMO RESOLVER DE LA SOLICITUD
    @ManyToOne
    @JoinColumn(name = "resolver_id")
    private User resolver;
}
