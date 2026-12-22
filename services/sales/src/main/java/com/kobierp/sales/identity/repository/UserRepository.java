package com.kobierp.sales.identity.repository;

import com.kobierp.sales.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    //spring method adıyla sorguyu kendi üretir
    boolean existsByEmail(String email);
}
