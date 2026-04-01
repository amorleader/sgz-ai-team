package com.sgzmatch.services.audit;

import com.sgzmatch.models.entity.UserActionLog;
import com.sgzmatch.models.repo.UserActionLogRepository;
import org.springframework.stereotype.Service;

@Service
public class UserActionLogService {

    private final UserActionLogRepository userActionLogRepository;

    public UserActionLogService(UserActionLogRepository userActionLogRepository) {
        this.userActionLogRepository = userActionLogRepository;
    }

    public void log(Long userId, String actionType, String resourceType, String resourceId, String extra) {
        UserActionLog log = new UserActionLog();
        log.setUserId(userId);
        log.setActionType(actionType);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setExtra(extra);
        userActionLogRepository.save(log);
    }
}
