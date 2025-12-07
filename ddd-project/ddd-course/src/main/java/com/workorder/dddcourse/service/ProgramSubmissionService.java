package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.dto.CodeSubmitDTO;
import com.workorder.dddcourse.domain.entity.ProgramSubmission;
import com.workorder.dddcourse.domain.vo.ProgramSubmissionVO;

/**
 * 提交记录Service接口
 */
public interface ProgramSubmissionService extends IService<ProgramSubmission> {

    /**
     * 提交代码
     */
    ProgramSubmission submitCode(CodeSubmitDTO submitDTO, Long userId, String username);

    /**
     * 判题
     */
    void judgeSubmission(Long submissionId);

    /**
     * 分页查询用户提交记录
     */
    IPage<ProgramSubmissionVO> getUserSubmissionPage(Page<ProgramSubmissionVO> page,
                                                     Long userId, Long levelId, Integer status);

    /**
     * 分页查询所有提交记录(管理员)
     */
    IPage<ProgramSubmissionVO> getSubmissionPage(Page<ProgramSubmissionVO> page,
                                                 String username, Long levelId, Integer status);

    /**
     * 查询用户在某关卡的最新提交
     */
    ProgramSubmission getLatestSubmission(Long userId, Long levelId);

    /**
     * 重新判题
     */
    void rejudge(Long submissionId);
}
