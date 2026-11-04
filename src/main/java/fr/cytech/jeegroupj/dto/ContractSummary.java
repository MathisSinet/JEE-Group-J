package fr.cytech.jeegroupj.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractSummary(
    String number,
    String insuranceType,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal premium,
    String status
) {}