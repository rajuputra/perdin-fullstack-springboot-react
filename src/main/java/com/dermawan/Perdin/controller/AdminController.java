package com.dermawan.Perdin.controller;

import com.dermawan.Perdin.dto.RoleUpdateRequest;
import com.dermawan.Perdin.dto.UserCreateRequest;
import com.dermawan.Perdin.dto.UserResponse;
import com.dermawan.Perdin.entity.User;
import com.dermawan.Perdin.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


     // Endpoint melihat semua daftar user di sistem
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getUsername(), user.getRole()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // Endpoint membuat user / pegawai baru
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UserCreateRequest request) {
        // Cek apakah username sudah dipakai
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Error: Username sudah digunakan!");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        // Enkripsi password menggunakan Bcrypt sebelum disimpan ke DB
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        userRepository.save(user);

        return ResponseEntity.ok("User berhasil dibuat!");
    }

    // Endpoint untuk mengubah role dari suatu user (misal: PEGAWAI diangkat jadi DIVISI_SDM)
    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: User tidak ditemukan"));

        user.setRole(request.getRole());
        userRepository.save(user);

        return ResponseEntity.ok("Role user berhasil diupdate menjadi: " + request.getRole());
    }
}