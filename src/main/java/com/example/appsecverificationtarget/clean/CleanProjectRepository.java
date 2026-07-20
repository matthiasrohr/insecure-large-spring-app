package com.example.appsecverificationtarget.clean;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CleanProjectRepository extends JpaRepository<CleanProject, Long> {

    @Query("select p from CleanProject p where p.ownerUsername = :ownerUsername order by p.id")
    List<CleanProject> findOwnedBy(@Param("ownerUsername") String ownerUsername);
}
