package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.entity.OperationLog;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.OperationLogMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Value("${bbs.page-size:10}")
    private int pageSize;

    public PageResult<User> findUsersPaged(int page, String keyword, String role, Integer status) {
        int safePage = Math.max(page, 1);
        String kw = blankToNull(keyword);
        String r = blankToNull(role);
        int total = userMapper.countAdmin(kw, r, status);
        int offset = (safePage - 1) * pageSize;
        List<User> items = userMapper.findAdminPaged(kw, r, status, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public PageResult<OperationLog> findLogsPaged(int page, String keyword, String operationType, String tableName) {
        int safePage = Math.max(page, 1);
        String kw = blankToNull(keyword);
        String type = blankToNull(operationType);
        String table = blankToNull(tableName);
        int total = operationLogMapper.countAdmin(kw, type, table);
        int offset = (safePage - 1) * pageSize;
        List<OperationLog> items = operationLogMapper.findAdminPaged(kw, type, table, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
