package com.dermawan.Perdin.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PerdinSubmissionRequest {

    @NotBlank(message = "Tujuan perjalanan dinas tidak boleh kosong")
    private String purpose;

    @NotNull(message = "Tanggal berangkat tidak boleh kosong")
    @FutureOrPresent(message = "Tanggal berangkat tidak boleh di masa lalu")
    private LocalDate startDate;

    @NotNull(message = "Tanggal pulang tidak boleh kosong")
    @FutureOrPresent(message = "Tanggal pulang tidak boleh di masa lalu")
    private LocalDate endDate;

    @NotNull(message = "Kota asal tidak boleh kosong")
    private Long originCityId;

    @NotNull(message = "Kota tujuan tidak boleh kosong")
    private Long destinationCityId;
}