package com.dermawan.Perdin.controller;

import com.dermawan.Perdin.dto.PerdinResponse;
import com.dermawan.Perdin.dto.PerdinSubmissionRequest;
import com.dermawan.Perdin.entity.PerdinStatus;
import com.dermawan.Perdin.security.UserDetailsImpl;
import com.dermawan.Perdin.service.PerdinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/perdin")
@RequiredArgsConstructor
public class PerdinController {

    private final PerdinService perdinService;

    // Endpoint untuk PEGAWAI mengajukan Perdin
    @PostMapping
    @PreAuthorize("hasRole('PEGAWAI')")
    public ResponseEntity<PerdinResponse> submitPerdin(
            @Valid @RequestBody PerdinSubmissionRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // Mengambil ID User yang sedang login dari token JWT
        Long userId = userDetails.getId();

        PerdinResponse response = perdinService.submitPerdin(userId, request);
        return ResponseEntity.ok(response);
    }

    // Endpoint untuk PEGAWAI melihat histori pengajuannya sendiri
    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('PEGAWAI')")
    public ResponseEntity<List<PerdinResponse>> getMyPerdinHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        Long userId = userDetails.getId();
        List<PerdinResponse> responses = perdinService.getPerdinHistoryByUser(userId);
        return ResponseEntity.ok(responses);
    }


    // Endpoint untuk melihat semua pengajuan (bisa difilter status)
    // misal: GET /api/perdin?status=PENDING
    @GetMapping
    @PreAuthorize("hasRole('DIVISI_SDM')")
    public ResponseEntity<List<PerdinResponse>> getAllPerdin(
            @RequestParam(required = false) PerdinStatus status) {

        List<PerdinResponse> responses;
        if (status != null) {
            responses = perdinService.getAllPerdinByStatus(status);
        } else {
            responses = perdinService.getAllPerdin();
        }

        return ResponseEntity.ok(responses);
    }

    // Endpoint untuk DIVISI_SDM menyetujui pengajuan
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('DIVISI_SDM')")
    public ResponseEntity<PerdinResponse> approvePerdin(@PathVariable("id") Long id) {
        PerdinResponse response = perdinService.approvePerdin(id);
        return ResponseEntity.ok(response);
    }

    // Endpoint untuk DIVISI_SDM menolak pengajuan
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('DIVISI_SDM')")
    public ResponseEntity<PerdinResponse> rejectPerdin(@PathVariable("id") Long id) {
        PerdinResponse response = perdinService.rejectPerdin(id);
        return ResponseEntity.ok(response);
    }

    // Endpoint untuk DIVISI_SDM melihat DETAIL satu pengajuan sebelum di-approve/reject.
    @GetMapping("/{id}/detail")
    @PreAuthorize("hasRole('DIVISI_SDM')")
    public ResponseEntity<PerdinResponse> getPerdinDetail(@PathVariable("id") Long id) {
        PerdinResponse response = perdinService.getPerdinDetailWithCalculation(id);
        return ResponseEntity.ok(response);
    }
}