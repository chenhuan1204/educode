package com.workorder.dddframework.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.service.UserService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    /**
     * 获取所有用户
     */
    @GetMapping
    @Log(module = "用户管理", content = "获取所有用户列表", saveResponse = false)
    public ResponseEntity<Result<List<User>>> listUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(Result.success(users));
    }

    /**
     * 分页查询用户（支持条件查询）
     */
    @GetMapping("/page")
    @Log(module = "用户管理", content = "分页查询用户列表", saveResponse = false)
    public ResponseEntity<Result<IPage<User>>> getUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status) {

        IPage<User> users = userService.getUsers(pageNum, pageSize, userName, deptId, status);
        return ResponseEntity.ok(Result.success(users));
    }

    /**
     * 查询用户详情（包含部门信息）
     */
    @GetMapping("/{userId}")
    @Log(module = "用户管理", content = "查询用户详情", saveResponse = false)
    public ResponseEntity<Result<User>> getUserDetail(@PathVariable Long userId) {
        User user = userService.getUserWithDeptById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return ResponseEntity.ok(Result.success(user));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Log(module = "用户管理", content = "新增用户", saveRequest = true, saveResponse = true)
    public ResponseEntity<Result<?>> createUser(@Valid @RequestBody User user) {
        try {
            userService.createUser(user);
            return ResponseEntity.ok(Result.success("用户已创建"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 修改用户信息
     */
    @PutMapping("/{userId}")
    @Log(module = "用户管理", content = "修改用户信息", saveRequest = true, saveResponse = true)
    public ResponseEntity<Result<?>> updateUser(@PathVariable Long userId, @Valid @RequestBody User user) {
        try {
            userService.updateUser(userId, user);
            return ResponseEntity.ok(Result.success("用户信息已更新"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 停用用户
     */
    @PostMapping("/{userId}/deactivate")
    @Log(module = "用户管理", content = "停用用户", saveRequest = true, saveResponse = true)
    public ResponseEntity<Result<?>> deactivateUser(@PathVariable Long userId) {
        try {
            userService.deactivateUser(userId);
            return ResponseEntity.ok(Result.success("用户已停用"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 启用用户
     */
    @PostMapping("/{userId}/activate")
    @Log(module = "用户管理", content = "启用用户", saveRequest = true, saveResponse = true)
    public ResponseEntity<Result<?>> activateUser(@PathVariable Long userId) {
        try {
            userService.activateUser(userId);
            return ResponseEntity.ok(Result.success("用户已启用"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    @Log(module = "用户管理", content = "删除用户")
    public ResponseEntity<Result<?>> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(Result.success("用户已删除"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 批量删除用户
     */
    @PostMapping("/batch-delete")
    @Log(module = "用户管理", content = "批量删除用户")
    public ResponseEntity<Result<?>> batchDeleteUsers(@RequestBody BatchDeleteRequest request) {
        try {
            userService.deleteUsers(request.getIds());
            return ResponseEntity.ok(Result.success("用户已删除"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 重置用户密码为初始密码（123456）
     */
    @PostMapping("/{userId}/reset-password")
    @Log(module = "用户管理", content = "重置用户密码")
    public ResponseEntity<Result<?>> resetPassword(@PathVariable Long userId) {
        try {
            userService.resetPassword(userId);
            return ResponseEntity.ok(Result.success("密码已重置为初始密码"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    /**
     * 检查用户名是否唯一
     */
    @GetMapping("/check-name-unique")
    @Log(module = "用户管理", content = "检查用户名唯一性", saveResponse = false)
    public ResponseEntity<Result<Boolean>> checkNameUnique(
            @RequestParam String name,
            @RequestParam(required = false) Long userId) {
        try {
            User user = new User();
            user.setId(userId);
            user.setName(name);
            boolean isUnique = userService.existsByName(name);
            return ResponseEntity.ok(Result.success(!isUnique));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("检查用户名失败"));
        }
    }

    /**
     * 检查邮箱是否唯一
     */
    @GetMapping("/check-email-unique")
    @Log(module = "用户管理", content = "检查邮箱唯一性", saveResponse = false)
    public ResponseEntity<Result<Boolean>> checkEmailUnique(
            @RequestParam String email,
            @RequestParam(required = false) Long userId) {
        try {
            User user = new User();
            user.setId(userId);
            user.setEmail(email);
            boolean isUnique = userService.existsByEmail(email);
            return ResponseEntity.ok(Result.success(!isUnique));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("检查邮箱失败"));
        }
    }

    @Data
    public static class BatchDeleteRequest {
        private List<Long> ids;
    }
}