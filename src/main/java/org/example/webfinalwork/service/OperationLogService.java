package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.OperationLog;
import org.example.webfinalwork.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 操作审计日志（统一写入入口） */
@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public void log(Long userId, String username, String type, String table,
                    Long recordId, String description, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperationType(type);
        log.setTableName(table);
        log.setRecordId(recordId);
        log.setDescription(description);
        log.setIpAddress(ip);
        operationLogMapper.insert(log);
    }
}
