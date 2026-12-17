package com.library.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.entity.Announcement;
import com.library.entity.ReadingRoom;
import com.library.entity.ReservationRule;
import com.library.entity.Seat;
import com.library.entity.SysUser;
import com.library.mapper.AnnouncementMapper;
import com.library.mapper.ReadingRoomMapper;
import com.library.mapper.ReservationRuleMapper;
import com.library.mapper.SeatMapper;
import com.library.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DemoDataLoader implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final ReadingRoomMapper readingRoomMapper;
    private final SeatMapper seatMapper;
    private final ReservationRuleMapper reservationRuleMapper;
    private final AnnouncementMapper announcementMapper;

    @Override
    public void run(String... args) {
        if (sysUserMapper.selectCount(null) == 0) {
            seedAccounts();
        }
        ensureRoom("一楼自习区", 1, 80);
        ensureRoom("二楼阅览室", 2, 72);
    }

    private void seedAccounts() {
        user("2023001", "123456", "陈可", "2023001", "READER", 100);
        user("2023002", "123456", "林夏", "2023002", "READER", 100);
        user("admin", "admin123", "馆员周宁", null, "STAFF", 100);
        ReservationRule rule = new ReservationRule();
        rule.setId(1L);
        rule.setMaxHoursPerDay(6);
        rule.setMaxAdvanceDays(3);
        rule.setCheckInEarlyMin(15);
        rule.setCheckInWindowMin(30);
        rule.setTempLeaveLimitMin(30);
        rule.setViolationPenalty(10);
        rule.setMinCreditToReserve(60);
        reservationRuleMapper.insert(rule);
        announcement();
    }

    private void announcement() {
        Announcement announcement = new Announcement();
        announcement.setTitle("预约须知");
        announcement.setContent("座位按 2 小时一段预约，08:00 至 22:00 共 7 段。签到窗口为时段开始前 15 分钟到开始后 30 分钟，暂离不超过 30 分钟。");
        announcement.setPublisherId(3L);
        announcement.setCreateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
    }

    private void user(String username, String password, String name, String studentNo, String role, int credit) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw(password));
        user.setRealName(name);
        user.setStudentNo(studentNo);
        user.setRole(role);
        user.setStatus(1);
        user.setCreditScore(credit);
        user.setCreateTime(LocalDateTime.now());
        sysUserMapper.insert(user);
    }

    private void ensureRoom(String name, int floor, int count) {
        ReadingRoom room = readingRoomMapper.selectOne(new LambdaQueryWrapper<ReadingRoom>().eq(ReadingRoom::getName, name));
        if (room == null) {
            room = new ReadingRoom();
            room.setName(name);
            room.setFloorNo(floor);
            room.setCreateTime(LocalDateTime.now());
            readingRoomMapper.insert(room);
        }
        long existing = seatMapper.selectCount(new LambdaQueryWrapper<Seat>().eq(Seat::getRoomId, room.getId()));
        for (int i = (int) existing + 1; i <= count; i++) {
            Seat seat = new Seat();
            seat.setRoomId(room.getId());
            seat.setSeatNo(floor + "-" + (i < 10 ? "0" + i : String.valueOf(i)));
            seat.setSeatType(i % 8 == 1 || i % 8 == 0 ? "靠窗" : "普通");
            seat.setHasPower(i % 2 == 0 ? 1 : 0);
            seat.setStatus("IDLE");
            seatMapper.insert(seat);
        }
    }
}
