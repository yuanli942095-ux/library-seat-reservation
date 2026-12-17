package com.library.domain;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum TimeSlotCode {
    S08("08", "08:00-10:00", LocalTime.of(8, 0)),
    S10("10", "10:00-12:00", LocalTime.of(10, 0)),
    S12("12", "12:00-14:00", LocalTime.of(12, 0)),
    S14("14", "14:00-16:00", LocalTime.of(14, 0)),
    S16("16", "16:00-18:00", LocalTime.of(16, 0)),
    S18("18", "18:00-20:00", LocalTime.of(18, 0)),
    S20("20", "20:00-22:00", LocalTime.of(20, 0));

    public static final int HOURS = 2;

    private final String code;
    private final String label;
    private final LocalTime start;

    TimeSlotCode(String code, String label, LocalTime start) {
        this.code = code;
        this.label = label;
        this.start = start;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public LocalTime getStart() {
        return start;
    }

    public static List<TimeSlotCode> all() {
        return Arrays.asList(values());
    }

    public static TimeSlotCode of(String code) {
        for (TimeSlotCode slot : values()) {
            if (slot.code.equals(code)) {
                return slot;
            }
        }
        return null;
    }

    public static List<TimeSlotCode> parse(List<String> codes) {
        List<TimeSlotCode> slots = new ArrayList<TimeSlotCode>();
        if (codes == null) {
            return slots;
        }
        for (String code : codes) {
            TimeSlotCode slot = of(code);
            if (slot != null && !slots.contains(slot)) {
                slots.add(slot);
            }
        }
        Collections.sort(slots, new java.util.Comparator<TimeSlotCode>() {
            @Override
            public int compare(TimeSlotCode left, TimeSlotCode right) {
                return left.start.compareTo(right.start);
            }
        });
        return slots;
    }
}
