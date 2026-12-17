package com.library.job;

import com.library.service.ViolationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ViolationScanJob {

    private final ViolationService violationService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void scan() {
        try {
            violationService.scan();
        } catch (Exception ex) {
            log.error("违约扫描失败", ex);
        }
    }
}
