package com.example.appsecverificationtarget.projectsearch;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProjectSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProjectSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ProjectSearchResult> search(String ownerUsername, String nameFilter, String sortColumn) {
        String sql = "select id, owner_username, name, reference_code from clean_projects"
                + " where owner_username = '" + ownerUsername + "'"
                + " and name like '%" + nameFilter + "%'"
                + " order by " + sortColumn;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new ProjectSearchResult(
                rs.getLong("id"),
                rs.getString("owner_username"),
                rs.getString("name"),
                rs.getString("reference_code")
        ));
    }
}
