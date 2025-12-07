package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddcourse.domain.vo.EduClassStudentScoreVO;
import com.workorder.dddcourse.service.EduClassStudentScoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/edu/classes/{classId}/scores")
@RequiredArgsConstructor
@Slf4j
public class EduClassStudentScoreController {

    private final EduClassStudentScoreService scoreService;

    /**
     * 班级关卡成绩分页
     */
    @GetMapping("/page")
    @Log(module = "课程班级成绩管理", content = "分页查询班级关卡成绩", saveResponse = false)
    public Result<IPage<EduClassStudentScoreVO>> getScorePage(@PathVariable Long classId,
                                                              @RequestParam(required = false) Long levelId,
                                                              @RequestParam(defaultValue = "1") int pageNum,
                                                              @RequestParam(defaultValue = "10") int pageSize,
                                                              @RequestParam(required = false) String userName) {
        try {
            Page<EduClassStudentScoreVO> page = new Page<>(pageNum, pageSize);
            IPage<EduClassStudentScoreVO> result = scoreService.getScorePage(page, classId, levelId, userName);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询班级关卡成绩失败", e);
            return Result.error("查询班级关卡成绩失败");
        }
    }

    /**
     * 合并关卡成绩为最终成绩（支持 MAX/AVG/LATEST）
     */
    @PostMapping("/merge")
    @Log(module = "课程班级成绩管理", content = "合并关卡成绩", saveRequest = true, saveResponse = true)
    public Result<Boolean> mergeScores(@PathVariable Long classId,
                                       @RequestBody MergeRequest request) {
        try {
            boolean ok = scoreService.mergeLevelScores(classId, request.getLevelId(), request.getUserIds(), request.getMergeType());
            return ok ? Result.success(true) : Result.error("合并成绩失败");
        } catch (RuntimeException e) {
            log.error("合并成绩失败", e);
            return Result.error(e.getMessage());
        }
    }

    public static class MergeRequest {
        private Long levelId;
        private List<Long> userIds;
        private String mergeType; // MAX/AVG/LATEST
        public Long getLevelId() { return levelId; }
        public void setLevelId(Long levelId) { this.levelId = levelId; }
        public List<Long> getUserIds() { return userIds; }
        public void setUserIds(List<Long> userIds) { this.userIds = userIds; }
        public String getMergeType() { return mergeType; }
        public void setMergeType(String mergeType) { this.mergeType = mergeType; }
    }
}
