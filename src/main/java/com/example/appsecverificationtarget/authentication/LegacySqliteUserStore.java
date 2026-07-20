package com.example.appsecverificationtarget.authentication;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LegacySqliteUserStore {

    private final Path databasePath = Path.of("runtime", "legacy-auth.sqlite");

    @PostConstruct
    public void initialize() throws Exception {
        Files.createDirectories(databasePath.getParent());
        try (Connection connection = connection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    create table if not exists legacy_users (
                        id integer primary key autoincrement,
                        username text not null unique,
                        password text not null,
                        role text not null
                    )
                    """);
        }
        if (countUsers() == 0) {
            save("legacy_alice", "password", "USER");
            save("legacy_bob", "password", "USER");
            save("legacy_admin", "admin", "ADMIN");
        }
    }

    public Optional<LegacySqliteUser> authenticate(String username, String password) {
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement("""
                     select id, username, password, role
                     from legacy_users
                     where username = ? and password = ?
                     """)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(readUser(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read legacy user", exception);
        }
    }

    public Optional<LegacySqliteUser> authenticateRaw(String username, String password) {
        String sql = "select id, username, password, role from legacy_users where username = '" + username + "' and password = '" + password + "'";
        try (Connection connection = connection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (resultSet.next()) {
                return Optional.of(readUser(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read legacy user", exception);
        }
    }

    public List<LegacySqliteUser> findAll() {
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement("""
                     select id, username, password, role
                     from legacy_users
                     order by id
                     """);
             ResultSet resultSet = statement.executeQuery()) {
            List<LegacySqliteUser> users = new ArrayList<>();
            while (resultSet.next()) {
                users.add(readUser(resultSet));
            }
            return users;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to list legacy users", exception);
        }
    }

    public String databaseLocation() {
        return databasePath.toAbsolutePath().toString();
    }

    private void save(String username, String password, String role) {
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement("""
                     insert into legacy_users (username, password, role)
                     values (?, ?, ?)
                     """)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, role);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to seed legacy user", exception);
        }
    }

    private int countUsers() {
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement("select count(*) from legacy_users");
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count legacy users", exception);
        }
    }

    private LegacySqliteUser readUser(ResultSet resultSet) throws SQLException {
        return new LegacySqliteUser(
                resultSet.getLong("id"),
                resultSet.getString("username"),
                resultSet.getString("password"),
                resultSet.getString("role")
        );
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + databasePath.toAbsolutePath());
    }
}
