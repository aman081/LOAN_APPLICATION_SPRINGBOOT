package com.groww.loan_application.user.repository;

import com.groww.loan_application.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    //Jpa will handle implementations at run time

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);



}
