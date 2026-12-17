package com.library.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ReserveRequest {
    private Long seatId;
    private LocalDate reserveDate;
    private List<String> slotCodes;
}
