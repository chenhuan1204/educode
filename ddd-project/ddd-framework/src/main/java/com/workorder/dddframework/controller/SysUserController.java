package com.workorder.dddframework.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.security.util.SecurityUtils;
import com.workorder.dddframework.service.UserService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户接口
 */
@RestController
@RequestMapping("/api/sys/users")
@RequiredArgsConstructor
public class SysUserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<Result<User>> getProfile() {
        Long currentUserId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));

        User user = userService.getUserWithDeptById(currentUserId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return ResponseEntity.ok(Result.success(user));
    }

    @PutMapping("/profile")
    public ResponseEntity<Result<?>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));

        try {
            User user = userService.updateProfile(
                    currentUserId,
                    request.getNickName(),
                    request.getAvatar(),
                    request.getEmail(),
                    request.getMobile()
            );
            return ResponseEntity.ok(Result.success("个人信息更新成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<Result<?>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("用户未登录"));

        try {
            if (StrUtil.isBlank(request.getOldPassword()) || StrUtil.isBlank(request.getNewPassword())) {
                return ResponseEntity.ok(Result.error("密码不能为空"));
            }

            userService.changePassword(currentUserId, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok(Result.success("密码修改成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 获取用户分页列表
     */
    @GetMapping("/page")
    public ResponseEntity<Result<IPage<User>>> getUserPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status) {

        try {
            IPage<User> userPage = userService.getUsers(pageNum, pageSize, userName, deptId, status);
            return ResponseEntity.ok(Result.success(userPage));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("查询用户列表失败"));
        }
    }

    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Result<User>> getUserById(@PathVariable Long userId) {
        try {
            User user = userService.getUserWithDeptById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            return ResponseEntity.ok(Result.success(user));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("查询用户详情失败"));
        }
    }

    /**
     * 创建用户
     */
    @PostMapping
    public ResponseEntity<Result<?>> createUser(@Valid @RequestBody User user) {
        try {
            userService.createUser(user);
            return ResponseEntity.ok(Result.success("用户创建成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 更新用户
     */
    @PutMapping("/{userId}")
    public ResponseEntity<Result<?>> updateUser(@PathVariable Long userId, @Valid @RequestBody User user) {
        try {
            userService.updateUser(userId, user);
            return ResponseEntity.ok(Result.success("用户更新成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Result<?>> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(Result.success("用户删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("删除用户失败"));
        }
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Result<?>> deleteUsers(@RequestBody List<Long> ids) {
        try {
            userService.deleteUsers(ids);
            return ResponseEntity.ok(Result.success("批量删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("批量删除失败"));
        }
    }

    /**
     * 重置用户密码
     */
    @PostMapping("/{userId}/reset-password")
    public ResponseEntity<Result<?>> resetPassword(@PathVariable Long userId) {
        try {
            userService.resetPassword(userId);
            return ResponseEntity.ok(Result.success("密码重置成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 启用用户
     */
    @PostMapping("/{userId}/activate")
    public ResponseEntity<Result<?>> activateUser(@PathVariable Long userId) {
        try {
            userService.activateUser(userId);
            return ResponseEntity.ok(Result.success("用户启用成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 停用用户
     */
    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<Result<?>> deactivateUser(@PathVariable Long userId) {
        try {
            userService.deactivateUser(userId);
            return ResponseEntity.ok(Result.success("用户停用成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 更新个人信息请求参数
     */
    @Data
    public static class UpdateProfileRequest {
        private String nickName;
        private String avatar;
        private String email;
        private String mobile;
    }

    /**
     * 修改密码请求参数
     */
    @Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}