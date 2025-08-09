package com.longtn.vocab.repository;

import com.longtn.vocab.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
