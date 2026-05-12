package com.dermawan.Perdin.controller;

import com.dermawan.Perdin.dto.CityRequest;
import com.dermawan.Perdin.entity.City;
import com.dermawan.Perdin.repository.CityRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cities")
@RequiredArgsConstructor
public class CityController {

    // Untuk master data sederhana (hanya read-only / GET),
    // kita bisa langsung memanggil Repository tanpa perlu membuat Service khusus.
    private final CityRepository cityRepository;

    @GetMapping
    public ResponseEntity<List<City>> getAllCities() {
        List<City> cities = cityRepository.findAll();
        return ResponseEntity.ok(cities);
    }


     // Endpoint khusus untuk menambahkan master data kota baru
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('DIVISI_SDM')")
    public ResponseEntity<City> createCity(@Valid @RequestBody CityRequest request) {

        // Memindahkan data dari DTO ke Entity
        City newCity = new City();
        newCity.setName(request.getName());
        newCity.setLatitude(request.getLatitude());
        newCity.setLongitude(request.getLongitude());
        newCity.setProvince(request.getProvince());
        newCity.setIsland(request.getIsland());
        newCity.setIsForeign(request.getIsForeign());

        // Simpan ke database
        City savedCity = cityRepository.save(newCity);

        return ResponseEntity.ok(savedCity);
    }


     // Endpoint khusus untuk MENGEDIT master data kota
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DIVISI_SDM')")
    public ResponseEntity<City> updateCity(@PathVariable Long id, @Valid @RequestBody CityRequest request) {
        City existingCity = cityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kota dengan ID " + id + " tidak ditemukan"));

        // Timpa data lama dengan data baru dari DTO
        existingCity.setName(request.getName());
        existingCity.setLatitude(request.getLatitude());
        existingCity.setLongitude(request.getLongitude());
        existingCity.setProvince(request.getProvince());
        existingCity.setIsland(request.getIsland());
        existingCity.setIsForeign(request.getIsForeign());

        // Save akan otomatis melakukan UPDATE jika ID-nya sudah ada di database
        City updatedCity = cityRepository.save(existingCity);

        return ResponseEntity.ok(updatedCity);
    }


     // Endpoint khusus ADMIN untuk MENGHAPUS master data kota
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DIVISI_SDM')")
    public ResponseEntity<?> deleteCity(@PathVariable Long id) {
        if (!cityRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Kota dengan ID " + id + " tidak ditemukan"));
        }

        try {
            cityRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Data kota berhasil dihapus"));
        } catch (DataIntegrityViolationException e) {
            // Jika kota sudah pernah digunakan di transaksi pengajuan Perdin, MySQL akan memblokir penghapusan.
            return ResponseEntity.badRequest().body(Map.of("error", "Gagal menghapus! Kota ini sedang digunakan dalam data histori Perjalanan Dinas."));
        }
    }
}