package com.library.domain.policy;

import com.library.domain.TimeSlotCode;
import com.library.entity.ReservationRule;
import com.library.entity.Seat;
import com.library.entity.SysUser;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReserveFacts {
    private SysUser reader;
    private ReservationRule rule;
    private LocalDateTime now;
    private LocalDate date;
    private List<String> slotCodes;
    private List<TimeSlotCode> slots;
    private Seat seat;
    private int usedHours;
    private List<String> ownConflict;
    private List<String> seatConflict;

    public String join(List<String> labels) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < labels.size(); i++) {
            if (i > 0) {
                builder.append("、");
            }
            builder.append(labels.get(i));
        }
        return builder.toString();
    }
}
