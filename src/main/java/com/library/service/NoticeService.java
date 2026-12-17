package com.library.service;

import com.library.entity.Notification;
import com.library.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NotificationMapper notificationMapper;

    public void push(Long userId, String type, String content, LocalDateTime now) {
        Notification notice = new Notification();
        notice.setUserId(userId);
        notice.setNoticeType(type);
        notice.setContent(content);
        notice.setReadFlag(0);
        notice.setCreateTime(now);
        notificationMapper.insert(notice);
    }
}
