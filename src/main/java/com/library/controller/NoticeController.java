package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.CommonResult;
import com.library.entity.Announcement;
import com.library.entity.Notification;
import com.library.mapper.AnnouncementMapper;
import com.library.mapper.NotificationMapper;
import com.library.security.AuthGuard;
import com.library.security.LoginUser;
import com.library.service.ViolationService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class NoticeController {

    private final AnnouncementMapper announcementMapper;
    private final NotificationMapper notificationMapper;
    private final ViolationService violationService;

    @GetMapping("/api/announcements")
    public CommonResult announcements() {
        AuthGuard.current();
        return CommonResult.markSuccess(announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getId)));
    }

    @PostMapping("/api/announcements")
    public CommonResult publish(@RequestBody Announcement announcement) {
        LoginUser user = AuthGuard.require("STAFF");
        if (!StringUtils.hasText(announcement.getTitle()) || !StringUtils.hasText(announcement.getContent())) {
            return CommonResult.markFailed("40000", "公告标题和内容不能为空");
        }
        announcement.setPublisherId(user.getUserId());
        announcement.setCreateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
        return CommonResult.markSuccess();
    }

    @GetMapping("/api/notifications")
    public CommonResult notifications() {
        LoginUser user = AuthGuard.current();
        List<Notification> rows = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, user.getUserId())
                .orderByDesc(Notification::getId));
        return CommonResult.markSuccess(rows);
    }

    @PostMapping("/api/notifications/{id}/read")
    public CommonResult read(@PathVariable("id") Long id) {
        LoginUser user = AuthGuard.current();
        Notification notice = notificationMapper.selectById(id);
        if (notice != null && user.getUserId().equals(notice.getUserId())) {
            notice.setReadFlag(1);
            notificationMapper.updateById(notice);
        }
        return CommonResult.markSuccess();
    }

    @GetMapping("/api/violations")
    public CommonResult violations() {
        return CommonResult.markSuccess(violationService.list());
    }
}
