package com.workorder.dddframework.security.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.workorder.dddframework.domain.entity.SysLog;
import org.springframework.stereotype.Service;

@Service
public interface ISysLogService extends IService<SysLog> {
    /**
     * 保存日志
     */
    void saveLog(SysLog sysLog);

    /**
     * 异步保存日志
     */
    void asyncSaveLog(SysLog sysLog);
}
