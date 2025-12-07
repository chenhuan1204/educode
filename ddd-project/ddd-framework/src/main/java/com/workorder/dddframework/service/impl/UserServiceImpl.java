package com.workorder.dddframework.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.domain.entity.SysUser;
import com.workorder.dddframework.mapper.SysUserMapper;
import com.workorder.dddframework.security.model.CustomUserDetails;
import com.workorder.dddframework.security.util.SecurityUtils;
import com.workorder.dddframework.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final SysUserMapper sysUserMapper;

    /**
     * 注册用户
     */
    @Override
    public User registerUser(String name, String nickName, String password, String email, String mobile) {
        // 检查用户名是否已存在
        if (existsByName(name)) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (existsByEmail(email)) {
            throw new RuntimeException("邮箱已存在");
        }

        User user = new User(name, nickName, passwordEncoder.encode(password), email, mobile);
        user.setCreateBy("system");
        user.setLastUpdateBy("system");

        // 转换为PO并保存
        SysUser sysUser = toSysUser(user);
        save(sysUser);
        user.setId(sysUser.getId());

        return user;
    }

    /**
     * 根据ID获取用户
     */
    @Override
    public Optional<User> getUserById(Long id) {
        SysUser sysUser = getById(id);
        if (sysUser == null || sysUser.getDelFlag() == 1) {
            return Optional.empty();
        }
        return Optional.of(toUser(sysUser));
    }

    /**
     * 根据ID获取用户详情（包含部门信息）
     */
    @Override
    public Optional<User> getUserWithDeptById(Long userId) {
        SysUser sysUser = sysUserMapper.selectUserWithDeptById(userId);
        if (sysUser == null || sysUser.getDelFlag() == 1) {
            return Optional.empty();
        }
        return Optional.of(toUser(sysUser));
    }

    /**
     * 根据用户名获取用户
     */
    @Override
    public Optional<User> getUserByName(String name) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getName, name)
                .eq(SysUser::getDelFlag, 0);
        SysUser sysUser = getOne(queryWrapper);
        if (sysUser == null) {
            return Optional.empty();
        }
        return Optional.of(toUser(sysUser));
    }

    /**
     * 根据邮箱获取用户
     */
    @Override
    public Optional<User> getUserByEmail(String email) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getEmail, email)
                .eq(SysUser::getDelFlag, 0);
        SysUser sysUser = getOne(queryWrapper);
        if (sysUser == null) {
            return Optional.empty();
        }
        return Optional.of(toUser(sysUser));
    }

    /**
     * 获取所有用户
     */
    @Override
    public List<User> getAllUsers() {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getDelFlag, 0);
        List<SysUser> sysUsers = list(queryWrapper);

        return sysUsers.stream()
                .map(this::toUser)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户分页列表（包含部门信息）
     */
    @Override
    public IPage<User> getUsers(int pageNum, int pageSize, String userName, Long deptId, Integer status) {
        Page<SysUser> sysUserPage = new Page<>(pageNum, pageSize);
        IPage<SysUser> result = sysUserMapper.selectUserPage(sysUserPage, userName, deptId, status);

        // 转换为User对象
        return result.convert(this::toUser);
    }

    /**
     * 更新用户个人信息
     */
    @Override
    public User updateProfile(Long userId, String nickName, String avatar, String email, String mobile) {
        User user = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 检查邮箱是否被其他用户使用
        if (StrUtil.isNotBlank(email)) {
            Optional<User> existingUser = getUserByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                throw new RuntimeException("邮箱已被其他用户使用");
            }
        }

        user.updateProfile(nickName, avatar, email, mobile);
        user.setLastUpdateBy(user.getId().toString());

        // 更新到数据库
        SysUser sysUser = toSysUser(user);
        updateById(sysUser);

        return user;
    }

    /**
     * 创建用户
     */
    @Override
    public void createUser(User user) {
        // 检查用户名唯一性
        if (existsByName(user.getName())) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱唯一性
        if (StrUtil.isNotBlank(user.getEmail()) && existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        SysUser sysUser = toSysUser(user);
        save(sysUser);
    }

    /**
     * 更新用户信息
     */
    @Override
    public void updateUser(Long userId, User user) {
        User existingUser = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 检查邮箱唯一性
        if (StrUtil.isNotBlank(user.getEmail())) {
            Optional<User> emailUser = getUserByEmail(user.getEmail());
            if (emailUser.isPresent() && !emailUser.get().getId().equals(userId)) {
                throw new RuntimeException("邮箱已被其他用户使用");
            }
        }

        BeanUtil.copyProperties(user, existingUser, "id", "password", "createBy", "createTime");
        existingUser.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(CustomUserDetails::getUsername)
                .orElse("system"));

        updateById(toSysUser(existingUser));
    }

    /**
     * 重置用户密码为初始密码（123456）
     */
    @Override
    public void resetPassword(Long userId) {
        User user = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setPassword(passwordEncoder.encode("123456"));
        user.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(CustomUserDetails::getUsername)
                .orElse("system"));
        updateById(toSysUser(user));
    }

    /**
     * 变更用户密码
     */
    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        user.setLastUpdateBy(user.getId().toString());

        SysUser sysUser = toSysUser(user);
        updateById(sysUser);
    }

    /**
     * 停用用户
     */
    @Override
    public void deactivateUser(Long userId) {
        User user = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.deactivate();
        user.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(CustomUserDetails::getUsername)
                .orElse("admin"));

        SysUser sysUser = toSysUser(user);
        updateById(sysUser);
    }

    /**
     * 启用用户
     */
    @Override
    public void activateUser(Long userId) {
        User user = getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.activate();
        user.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(CustomUserDetails::getUsername)
                .orElse("admin"));

        SysUser sysUser = toSysUser(user);
        updateById(sysUser);
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(Long userId) {
        SysUser sysUser = getById(userId);
        if (sysUser != null) {
            sysUser.setDelFlag(1);
            sysUser.setLastUpdateTime(LocalDateTime.now());
            sysUser.setLastUpdateBy(SecurityUtils.getCurrentUser()
                    .map(CustomUserDetails::getUsername)
                    .orElse("admin"));
            updateById(sysUser);
        }
    }

    /**
     * 批量删除用户
     */
    @Override
    public void deleteUsers(List<Long> ids) {
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(SysUser::getDelFlag, 1)
                .set(SysUser::getLastUpdateTime, LocalDateTime.now())
                .set(SysUser::getLastUpdateBy, SecurityUtils.getCurrentUser()
                        .map(CustomUserDetails::getUsername)
                        .orElse("system"))
                .in(SysUser::getId, ids);
        update(updateWrapper);
    }

    /**
     * 检查用户名是否存在
     */
    @Override
    public boolean existsByName(String name) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getName, name)
                .eq(SysUser::getDelFlag, 0);
        return count(queryWrapper) > 0;
    }

    /**
     * 检查邮箱是否存在
     */
    @Override
    public boolean existsByEmail(String email) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getEmail, email)
                .eq(SysUser::getDelFlag, 0);
        return count(queryWrapper) > 0;
    }

    /**
     * 将SysUser转换为User
     */
    private User toUser(SysUser sysUser) {
        User user = new User("", "", "", "", "");
        BeanUtil.copyProperties(sysUser, user);
        return user;
    }

    /**
     * 将User转换为SysUser
     */
    private SysUser toSysUser(User user) {
        SysUser sysUser = new SysUser();
        BeanUtil.copyProperties(user, sysUser);
        return sysUser;
    }
}