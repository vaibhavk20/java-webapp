package com.vfk.javawebapp.repositories;

import com.vfk.javawebapp.entities.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying   // this query changes data
    @Query("delete from RefreshToken t where t.tokenHash = :hash")
    int deleteByHash(@Param("hash") String hash);   // rows deleted

    @Modifying
    @Query("delete from RefreshToken t where t.email = :email")
    int deleteByEmail(@Param("email") String email);
}
