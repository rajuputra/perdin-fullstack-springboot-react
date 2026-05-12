package com.dermawan.Perdin.service;

import com.dermawan.Perdin.entity.City;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface AllowanceService {

    double calculateDistance(double lat1, double lon1, double lat2, double lon2);

    int calculateDuration(LocalDate startDate, LocalDate endDate);

    BigDecimal calculateDailyAllowance(City origin, City destination, double distanceKm);

    String determineCurrency(City destination);

    BigDecimal calculateTotalAllowance(int duration, BigDecimal dailyAllowance);
}
