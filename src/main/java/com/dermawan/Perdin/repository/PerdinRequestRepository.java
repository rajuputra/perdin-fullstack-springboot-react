package com.dermawan.Perdin.repository;

import com.dermawan.Perdin.entity.PerdinRequest;
import com.dermawan.Perdin.entity.PerdinStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PerdinRequestRepository extends JpaRepository<PerdinRequest, Long> {

    // Untuk Pegawai: Mengambil history perdin berdasarkan ID user (Pegawai yang login)
    List<PerdinRequest> findByUserId(Long userId);

    // Untuk Divisi SDM: Mengambil semua pengajuan berdasarkan status (Misal: melihat semua yang PENDING)
    List<PerdinRequest> findByStatus(PerdinStatus status);
}
