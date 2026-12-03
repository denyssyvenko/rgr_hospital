package com.example.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "indicators")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Indicator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    @ToString.Exclude
    private Patient patient;

    @Column(name = "measured_at", nullable = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime measuredAt;

    // Температура тіла, °C
    @Column(precision = 4, scale = 1)
    private BigDecimal temperature;

    // Артеріальний тиск у форматі "120/80"
    @Column(length = 10)
    private String pressure;

    // Пульс, уд/хв
    private Integer pulse;
}
