package com.dermawan.Perdin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CityRequest {

    @NotBlank(message = "Nama kota tidak boleh kosong")
    private String name;

    @NotNull(message = "Latitude tidak boleh kosong")
    private Double latitude;

    @NotNull(message = "Longitude tidak boleh kosong")
    private Double longitude;

    @NotBlank(message = "Provinsi tidak boleh kosong")
    private String province;

    @NotBlank(message = "Pulau tidak boleh kosong")
    private String island;

    @NotNull(message = "Status luar negeri (isForeign) tidak boleh kosong")
    private Boolean isForeign;
}
