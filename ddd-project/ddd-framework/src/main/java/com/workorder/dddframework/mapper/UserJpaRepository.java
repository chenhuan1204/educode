package com.workorder.dddframework.mapper;


import com.workorder.dddframework.domain.entity.UserJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpa, Long> {
    Optional<UserJpa> findByUsername(String username);
    Optional<UserJpa> findByEmail(String email);
}