package com.dermawan.Perdin.repository;

import com.dermawan.Perdin.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Method ini sangat penting untuk proses Login (Spring Security)
    // Spring Data JPA otomatis akan membuat query: SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);

    // Mengecek apakah username sudah terpakai saat admin membuat user baru
    boolean existsByUsername(String username);
}