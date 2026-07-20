package com.example.appsecverificationtarget.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, Long> {

    List<DocumentRecord> findByOwnerUsernameOrderById(String username);

    @Query(value = "select * from documents where tag = :tag", nativeQuery = true)
    List<DocumentRecord> findByTagParameterized(@Param("tag") String tag);
}
