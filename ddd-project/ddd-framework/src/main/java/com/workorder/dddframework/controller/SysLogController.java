package com.workorder.dddframework.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.domain.entity.SysLog;
import com.workorder.dddframework.security.service.ISysLogService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/logs")
public class SysLogController {

    @Autowired
    private ISysLogService sysLogService;

    /**
     * 日志列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:list')")
    public Result<?> list(SysLogQueryForm queryForm) {
        Page<SysLog> page = new Page<>(queryForm.getPageNum(), queryForm.getPageSize());
        LambdaQueryWrapper<SysLog> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(SysLog::getIsDeleted, 0);
        queryWrapper.like(StringUtils.isNotBlank(queryForm.getModule()), SysLog::getModule, queryForm.getModule());
        queryWrapper.like(StringUtils.isNotBlank(queryForm.getContent()), SysLog::getContent, queryForm.getContent());
        queryWrapper.like(StringUtils.isNotBlank(queryForm.getRequestMethod()), SysLog::getRequestMethod, queryForm.getRequestMethod());
        queryWrapper.like(StringUtils.isNotBlank(queryForm.getIp()), SysLog::getIp, queryForm.getIp());

        if (StringUtils.isNotBlank(queryForm.getStartTime()) && StringUtils.isNotBlank(queryForm.getEndTime())) {
            queryWrapper.between(SysLog::getCreateTime, queryForm.getStartTime(), queryForm.getEndTime());
        }

        queryWrapper.orderByDesc(SysLog::getCreateTime);

        Page<SysLog> logPage = sysLogService.page(page, queryWrapper);
        return Result.success(logPage);
    }

    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:log:query')")
    public Result<?> getById(@PathVariable Long id) {
        SysLog sysLog = sysLogService.getById(id);
        if (sysLog == null || sysLog.getIsDeleted() == 1) {
            return Result.error("日志不存在");
        }
        return Result.success(sysLog);
    }

    /**
     * 删除日志
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:log:remove')")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = sysLogService.removeById(id);
        if (success) {
            return Result.success("日志删除成功");
        } else {
            return Result.error("日志删除失败");
        }
    }

    /**
     * 批量删除日志
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('system:log:remove')")
    public Result<?> batchDelete(@RequestBody BatchDeleteForm form) {
        boolean success = sysLogService.removeByIds(form.getIds());
        if (success) {
            return Result.success("日志批量删除成功");
        } else {
            return Result.error("日志批量删除失败");
        }
    }

    @Data
    public static class SysLogQueryForm {
        private String module;
        private String content;
        private String requestMethod;
        private String ip;
        private String startTime;
        private String endTime;
        private Integer pageNum = 1;
        private Integer pageSize = 10;
    }

    @Data
    public static class BatchDeleteForm {
        private java.util.List<Long> ids;
    }
}