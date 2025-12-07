package com.workorder.dddframework.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.workorder.dddframework.api.model.User;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User registerUser(String name, String nickName, String password, String email, String mobile);

    Optional<User> getUserById(Long id);

    Optional<User> getUserByName(String name);

    Optional<User> getUserByEmail(String email);

    List<User> getAllUsers();

    User updateProfile(Long userId, String nickName, String avatar, String email, String mobile);

    void changePassword(Long userId, String oldPassword, String newPassword);

    void deactivateUser(Long userId);

    void activateUser(Long userId);

    void deleteUser(Long userId);

    boolean existsByName(String name);

    boolean existsByEmail(String email);

    /**
     * 获取用户分页列表（支持条件查询）
     */
    IPage<User> getUsers(int pageNum, int pageSize, String userName, Long deptId, Integer status);

    void deleteUsers(List<Long> ids);

    void createUser(@Valid User user);

    void updateUser(Long userId, @Valid User user);

    void resetPassword(Long userId);

    /**
     * 根据ID获取用户详情（包含部门信息）
     */
    Optional<User> getUserWithDeptById(Long userId);
}