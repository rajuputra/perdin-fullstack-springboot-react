package com.dermawan.Perdin.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cities")
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "province", nullable = false)
    private String province;

    @Column(name = "island", nullable = false)
    private String island;

    @Column(name = "is_foreign", nullable = false)
    private Boolean isForeign; // true jika luar negeri, false jika dalam negeri
}