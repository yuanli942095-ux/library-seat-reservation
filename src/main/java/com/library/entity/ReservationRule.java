package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("reservation_rule")
public class ReservationRule {
    @TableId
    private Long id;
    private Integer maxHoursPerDay;
    private Integer maxAdvanceDays;
    private Integer checkInEarlyMin;
    private Integer checkInWindowMin;
    private Integer tempLeaveLimitMin;
    private Integer violationPenalty;
    private Integer minCreditToReserve;
}
