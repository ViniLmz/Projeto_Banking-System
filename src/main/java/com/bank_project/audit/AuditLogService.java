
package com.bank_project.audit;

import com.bank_project.user.AppUser;
import com.bank_project.user.CurrentUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private static final Logger log =
            LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final CurrentUserService currentUserService;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            CurrentUserService currentUserService
    ) {
        this.auditLogRepository = auditLogRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void log(
            String action,
            String resourceType,
            String resourceId,
            String description
    ) {
        AppUser currentUser = currentUserService.getCurrentUser();

        saveLog(
                currentUser,
                action,
                resourceType,
                resourceId,
                description
        );
    }

    @Transactional
    public void logForUser(
            AppUser user,
            String action,
            String resourceType,
            String resourceId,
            String description
    ) {
        saveLog(
                user,
                action,
                resourceType,
                resourceId,
                description
        );
    }

    private void saveLog(
            AppUser user,
            String action,
            String resourceType,
            String resourceId,
            String description
    ) {
        AuditLog auditLog = new AuditLog(
                user.getId(),
                user.getUsername(),
                action,
                resourceType,
                resourceId,
                description
        );

        auditLogRepository.save(auditLog);

        log.debug(
                "Audit record saved. actorId={}, action={}, resourceType={}",
                user.getId(),
                action,
                resourceType
        );
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> findWithFilters(
            Long actorId,
            String action,
            String resourceType,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    ) {
        log.debug(
                "Searching audit records. actorId={}, action={}, resourceType={}, page={}, size={}",
                actorId,
                action,
                resourceType,
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        Page<AuditLogResponse> result =
                auditLogRepository.findWithFilters(
                        actorId,
                        action,
                        resourceType,
                        startDate,
                        endDate,
                        pageable
                ).map(AuditLogResponse::from);

        log.debug(
                "Audit search completed. returnedRecords={}, totalRecords={}",
                result.getNumberOfElements(),
                result.getTotalElements()
        );

        return result;
    }
}
