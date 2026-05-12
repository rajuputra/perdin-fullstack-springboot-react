package com.dermawan.Perdin.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "perdin_requests")
public class PerdinRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relasi ke User (Pegawai yang mengajukan)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "purpose", nullable = false, length = 500)
    private String purpose;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // Relasi ke Kota Asal
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_city_id", nullable = false)
    private City originCity;

    // Relasi ke Kota Tujuan
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_city_id", nullable = false)
    private City destinationCity;

    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PerdinStatus status = PerdinStatus.PENDING; // Default status saat pertama kali diajukan

    @Column(name = "daily_allowance", precision = 15, scale = 2)
    private BigDecimal dailyAllowance;

    @Column(name = "currency", length = 3)
    private String currency; // "IDR" atau "USD"

    @Column(name = "total_allowance", precision = 15, scale = 2)
    private BigDecimal totalAllowance;
}
