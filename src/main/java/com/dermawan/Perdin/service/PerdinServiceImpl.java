package com.dermawan.Perdin.service;

import com.dermawan.Perdin.dto.PerdinResponse;
import com.dermawan.Perdin.dto.PerdinSubmissionRequest;
import com.dermawan.Perdin.entity.City;
import com.dermawan.Perdin.entity.PerdinRequest;
import com.dermawan.Perdin.entity.PerdinStatus;
import com.dermawan.Perdin.entity.User;
import com.dermawan.Perdin.repository.CityRepository;
import com.dermawan.Perdin.repository.PerdinRequestRepository;
import com.dermawan.Perdin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PerdinServiceImpl implements PerdinService {

    private final PerdinRequestRepository perdinRepository;
    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final AllowanceService allowanceService;

    @Override
    @Transactional
    public PerdinResponse submitPerdin(Long userId, PerdinSubmissionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        City origin = cityRepository.findById(request.getOriginCityId())
                .orElseThrow(() -> new RuntimeException("Kota asal tidak ditemukan"));

        City destination = cityRepository.findById(request.getDestinationCityId())
                .orElseThrow(() -> new RuntimeException("Kota tujuan tidak ditemukan"));

        int duration = allowanceService.calculateDuration(request.getStartDate(), request.getEndDate());

        PerdinRequest perdin = new PerdinRequest();
        perdin.setUser(user);
        perdin.setPurpose(request.getPurpose());
        perdin.setStartDate(request.getStartDate());
        perdin.setEndDate(request.getEndDate());
        perdin.setOriginCity(origin);
        perdin.setDestinationCity(destination);
        perdin.setDuration(duration);
        perdin.setStatus(PerdinStatus.PENDING);

        PerdinRequest savedPerdin = perdinRepository.save(perdin);
        return mapToResponse(savedPerdin);
    }

    @Override
    public List<PerdinResponse> getPerdinHistoryByUser(Long userId) {
        return perdinRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PerdinResponse> getAllPerdinByStatus(PerdinStatus status) {
        return perdinRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    @Override
    public List<PerdinResponse> getAllPerdin() {
        return perdinRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // HELPER METHOD (BEST PRACTICE: AGAR KODE TETAP DRY & BERSIH)
    // =========================================================================
    private record AllowanceCalculation(double distance, BigDecimal daily, String currency, BigDecimal total) {}

    private AllowanceCalculation performCalculations(PerdinRequest perdin) {
        City origin = perdin.getOriginCity();
        City dest = perdin.getDestinationCity();

        double distance = allowanceService.calculateDistance(
                origin.getLatitude(), origin.getLongitude(),
                dest.getLatitude(), dest.getLongitude()
        );

        BigDecimal daily = allowanceService.calculateDailyAllowance(origin, dest, distance);
        String currency = allowanceService.determineCurrency(dest);
        BigDecimal total = allowanceService.calculateTotalAllowance(perdin.getDuration(), daily);

        return new AllowanceCalculation(distance, daily, currency, total);
    }

    // =========================================================================
    // FITUR BARU: MENGAMBIL DETAIL DAN MENGHITUNG PROYEKSI (SEBELUM APPROVE)
    // =========================================================================
    @Override
    public PerdinResponse getPerdinDetailWithCalculation(Long perdinId) {
        PerdinRequest perdin = perdinRepository.findById(perdinId)
                .orElseThrow(() -> new RuntimeException("Data Perdin tidak ditemukan"));

        // Map dari Entity DB ke Response DTO
        PerdinResponse response = mapToResponse(perdin);

        // Panggil helper method untuk kalkulasi
        AllowanceCalculation calc = performCalculations(perdin);
        response.setDistance(calc.distance());

        // Jika statusnya PENDING, timpa response DTO dengan data proyeksi uang saku
        // Perhatikan: Kita merubah DTO-nya, BUKAN Entity-nya, jadi data di DB tetap aman (null).
        if (perdin.getStatus() == PerdinStatus.PENDING) {
            response.setDailyAllowance(calc.daily());
            response.setCurrency(calc.currency());
            response.setTotalAllowance(calc.total());
        }

        return response;
    }


    @Override
    @Transactional
    public PerdinResponse approvePerdin(Long perdinId) {
        PerdinRequest perdin = perdinRepository.findById(perdinId)
                .orElseThrow(() -> new RuntimeException("Data Perdin tidak ditemukan"));

        if (perdin.getStatus() != PerdinStatus.PENDING) {
            throw new RuntimeException("Hanya pengajuan berstatus PENDING yang dapat di-approve");
        }

        // Panggil helper method untuk kalkulasi
        AllowanceCalculation calc = performCalculations(perdin);

        // Update Entity untuk disimpan permanen ke DB
        perdin.setStatus(PerdinStatus.APPROVED);
        perdin.setDailyAllowance(calc.daily());
        perdin.setCurrency(calc.currency());
        perdin.setTotalAllowance(calc.total());

        PerdinRequest savedPerdin = perdinRepository.save(perdin);

        PerdinResponse response = mapToResponse(savedPerdin);
        response.setDistance(calc.distance());
        return response;
    }

    @Override
    @Transactional
    public PerdinResponse rejectPerdin(Long perdinId) {
        PerdinRequest perdin = perdinRepository.findById(perdinId)
                .orElseThrow(() -> new RuntimeException("Data Perdin tidak ditemukan"));

        if (perdin.getStatus() != PerdinStatus.PENDING) {
            throw new RuntimeException("Hanya pengajuan berstatus PENDING yang dapat di-reject");
        }

        perdin.setStatus(PerdinStatus.REJECTED);
        PerdinRequest savedPerdin = perdinRepository.save(perdin);
        return mapToResponse(savedPerdin);
    }

    private PerdinResponse mapToResponse(PerdinRequest perdin) {
        // Karena ada field baru (distance) namun tidak disimpan di DB, defaultnya kita set null
        // Hanya diisi saat di-request via endpoint detail.
        return PerdinResponse.builder()
                .id(perdin.getId())
                .username(perdin.getUser().getUsername())
                .purpose(perdin.getPurpose())
                .startDate(perdin.getStartDate())
                .endDate(perdin.getEndDate())
                .originCityName(perdin.getOriginCity().getName())
                .destinationCityName(perdin.getDestinationCity().getName())
                .duration(perdin.getDuration())
                .status(perdin.getStatus())
                .dailyAllowance(perdin.getDailyAllowance())
                .currency(perdin.getCurrency())
                .totalAllowance(perdin.getTotalAllowance())
                .distance(null)
                .build();
    }
}
