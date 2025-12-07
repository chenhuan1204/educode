package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.ProgramSubmission;
import com.workorder.dddcourse.domain.vo.ProgramSubmissionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 提交记录Mapper接口
 */
@Mapper
public interface ProgramSubmissionMapper extends BaseMapper<ProgramSubmission> {

    /**
     * 分页查询用户提交记录
     */
    IPage<ProgramSubmissionVO> selectUserSubmissionPage(Page<ProgramSubmissionVO> page,
                                                        @Param("userId") Long userId,
                                                        @Param("levelId") Long levelId,
                                                        @Param("status") Integer status);

    /**
     * 分页查询所有提交记录(管理员)
     */
    IPage<ProgramSubmissionVO> selectSubmissionPage(Page<ProgramSubmissionVO> page,
                                                    @Param("username") String username,
                                                    @Param("levelId") Long levelId,
                                                    @Param("status") Integer status);

    /**
     * 查询用户在某关卡的最新提交
     */
    ProgramSubmission selectLatestSubmission(@Param("userId") Long userId,
                                             @Param("levelId") Long levelId);
}
