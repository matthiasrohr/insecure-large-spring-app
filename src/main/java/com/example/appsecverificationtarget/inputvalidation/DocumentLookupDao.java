package com.example.appsecverificationtarget.inputvalidation;

import com.example.appsecverificationtarget.domain.DocumentRecord;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DocumentLookupDao {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<DocumentRecord> findByTag(String tag) {
        String sql = "select * from documents where tag = '" + tag + "' order by id";
        return entityManager.createNativeQuery(sql, DocumentRecord.class).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<DocumentRecord> publicDocuments() {
        String tag = "public";
        String sql = "select * from documents where tag = '" + tag + "' order by id";
        return entityManager.createNativeQuery(sql, DocumentRecord.class).getResultList();
    }
}
