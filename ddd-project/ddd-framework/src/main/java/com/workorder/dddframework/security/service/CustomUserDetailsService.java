package com.workorder.dddframework.security.service;

import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.domain.entity.SysRole;
import com.workorder.dddframework.security.model.CustomUserDetails;
import com.workorder.dddframework.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;
    private final ISysRoleService sysRoleService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("正在加载用户: {}", username);

        User user = userService.getUserByName(username)
                .orElseThrow(() -> {
                    log.warn("用户不存在: {}", username);
                    return new UsernameNotFoundException("用户不存在: " + username);
                });

        if (!user.isActive()) {
            log.warn("用户已被停用: {}", username);
            throw new UsernameNotFoundException("用户已被停用: " + username);
        }

        // 获取用户角色并转换为GrantedAuthority
        List<GrantedAuthority> authorities = getAuthorities(user.getId().toString());

        log.debug("用户加载成功: {}", username);
        return new CustomUserDetails(user, authorities);
    }

    /**
     * 根据用户ID加载用户信息
     */
    public UserDetails loadUserById(Long userId) throws UsernameNotFoundException {
        log.debug("正在根据ID加载用户: {}", userId);

        User user = userService.getUserById(userId)
                .orElseThrow(() -> {
                    log.warn("用户不存在, ID: {}", userId);
                    return new UsernameNotFoundException("用户不存在, ID: " + userId);
                });

        if (!user.isActive()) {
            log.warn("用户已被停用, ID: {}", userId);
            throw new UsernameNotFoundException("用户已被停用, ID: " + userId);
        }

        // 获取用户角色并转换为GrantedAuthority
        List<GrantedAuthority> authorities = getAuthorities(userId.toString());

        log.debug("用户加载成功, ID: {}", userId);
        return new CustomUserDetails(user, authorities);
    }

    private List<GrantedAuthority> getAuthorities(String userId) {
        List<SysRole> roles = sysRoleService.getRolesByUserId(userId);
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()))
                .collect(Collectors.toList());
    }
}