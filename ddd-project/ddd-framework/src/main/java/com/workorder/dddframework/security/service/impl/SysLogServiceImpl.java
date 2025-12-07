package com.workorder.dddframework.security.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddframework.domain.entity.SysLog;
import com.workorder.dddframework.mapper.SysLogMapper;
import com.workorder.dddframework.security.service.ISysLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements ISysLogService {
    @Override
    public void saveLog(SysLog sysLog) {
        try {
            this.save(sysLog);
        } catch (Exception e) {
            log.error("保存系统日志失败: {}", e);
        }
    }

    @Async
    @Override
    public void asyncSaveLog(SysLog sysLog) {
        saveLog(sysLog);
    }
}
