package com.workorder.dddframework.service;



import com.workorder.dddcore.domain.entity.User;
import com.workorder.dddcore.mapper.UserRepository;
import com.workorder.dddframework.domain.entity.UserJpa;
import com.workorder.dddframework.mapper.UserJpaRepository;
import com.workorder.dddframework.mapper.UserMybatisMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Primary
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    // 可以选择使用JPA或MyBatis Plus，这里以JPA为例
    private final UserJpaRepository userJpaRepository;
    private final UserMybatisMapper userMybatisMapper;

    @Override
    public User save(User user) {
        UserJpa userJpa = UserJpa.fromDomain(user);
        UserJpa saved = userJpaRepository.save(userJpa);
        return saved.toDomain();
    }

    @Override
    public Optional<User> findById(Long id) {
        return userJpaRepository.findById(id)
                .map(UserJpa::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username)
                .map(UserJpa::toDomain);
    }

    @Override
    public List<User> findAll() {
        return userJpaRepository.findAll().stream()
                .map(UserJpa::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        userJpaRepository.deleteById(id);
    }
}