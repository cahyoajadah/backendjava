package com.bps.library.repository;

import com.bps.library.entity.User;
import com.bps.library.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByNip(String nip);
    boolean existsByEmail(String email);
    boolean existsByNip(String nip);
    List<User> findByUnitKerja(String unitKerja);
    List<User> findByRole(Role role);
    List<User> findByActiveTrue();

    @Query("SELECT COUNT(u) FROM User u WHERE u.unitKerja = :unitKerja")
    long countByUnitKerja(String unitKerja);

    @Query("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :since")
    long countActiveUsersSince(LocalDateTime since);
}