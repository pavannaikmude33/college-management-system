package com.pavan.college.repository;
import com.pavan.college.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User, Long> {
    java.util.Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
