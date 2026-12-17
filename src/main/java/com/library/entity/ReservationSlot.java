package com.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("reservation_slot")
public class ReservationSlot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private String slotCode;
}
