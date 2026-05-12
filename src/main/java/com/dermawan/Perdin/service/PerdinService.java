package com.dermawan.Perdin.service;

import com.dermawan.Perdin.dto.PerdinResponse;
import com.dermawan.Perdin.dto.PerdinSubmissionRequest;
import com.dermawan.Perdin.entity.PerdinStatus;

import java.util.List;

public interface PerdinService {

    // Untuk Pegawai: Mengajukan Perdin
    PerdinResponse submitPerdin(Long userId, PerdinSubmissionRequest request);

    // Untuk Pegawai: Melihat history pengajuan miliknya
    List<PerdinResponse> getPerdinHistoryByUser(Long userId);

    // Untuk SDM: Melihat semua pengajuan berdasarkan status tertentu (misal: PENDING)
    List<PerdinResponse> getAllPerdinByStatus(PerdinStatus status);

    // Untuk SDM: Menyetujui pengajuan & menghitung uang saku
    PerdinResponse approvePerdin(Long perdinId);

    // Untuk SDM: Menolak pengajuan
    PerdinResponse rejectPerdin(Long perdinId);

    // Untuk SDM: Melihat detail 1 pengajuan beserta kalkulasi proyeksi uang sakunya
    PerdinResponse getPerdinDetailWithCalculation(Long perdinId);

    List<PerdinResponse> getAllPerdin();
}