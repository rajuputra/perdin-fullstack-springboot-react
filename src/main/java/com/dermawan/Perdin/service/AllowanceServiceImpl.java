package com.dermawan.Perdin.service;

import com.dermawan.Perdin.entity.City;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class AllowanceServiceImpl implements AllowanceService {

    // Radius bumi dalam kilometer untuk rumus Haversine
    private static final int EARTH_RADIUS_KM = 6371;

    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    @Override
    public int calculateDuration(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Tanggal pulang tidak boleh sebelum tanggal berangkat");
        }
        // Ditambah 1 karena hari keberangkatan dihitung sebagai 1 hari penuh
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }


    @Override
    public BigDecimal calculateDailyAllowance(City origin, City destination, double distanceKm) {
        // 1. Cek Luar Negeri (Aturan Khusus: USD 50)
        if (Boolean.TRUE.equals(destination.getIsForeign())) {
            return new BigDecimal("50.00");
        }

        // 2. Cek Jarak <= 60km (Tidak dapat uang saku)
        if (distanceKm <= 60.0) {
            return BigDecimal.ZERO;
        }

        // --- Logika untuk Jarak > 60km (Dalam Negeri) ---

        // 3. Satu Provinsi (Rp 200.000)
        if (origin.getProvince().equalsIgnoreCase(destination.getProvince())) {
            return new BigDecimal("200000.00");
        }

        // 4. Beda Provinsi, Tapi Masih Satu Pulau (Rp 250.000)
        if (origin.getIsland().equalsIgnoreCase(destination.getIsland())) {
            return new BigDecimal("250000.00");
        }

        // 5. Beda Provinsi dan Beda Pulau (Luar Pulau) (Rp 300.000)
        return new BigDecimal("300000.00");
    }

    @Override
    public String determineCurrency(City destination) {
        if (Boolean.TRUE.equals(destination.getIsForeign())) {
            return "USD";
        }
        return "IDR";
    }

    @Override
    public BigDecimal calculateTotalAllowance(int duration, BigDecimal dailyAllowance) {
        return dailyAllowance.multiply(new BigDecimal(duration));
    }
}
