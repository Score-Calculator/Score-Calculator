package mg.scorecalculator.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mg.scorecalculator.dao.UserAccountDao;
import mg.scorecalculator.exception.DataAccessException;
import mg.scorecalculator.model.account.UserAccount;

public class JdbcUserAccountDao implements UserAccountDao {

    // Instance constant (not static, as the rules require)
    private final String columns =
        "id, registration_number, email, role, password_hash, salt, status, created_at";

    @Override
    public Optional<UserAccount> findByRegistrationNumber(Connection connection, String registrationNumber) {
        String sql = "SELECT " + columns + " FROM user_account WHERE registration_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, registrationNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to read the account by registration number", e);
        }
    }

    @Override
    public Optional<UserAccount> findById(Connection connection, Long id) {
        String sql = "SELECT " + columns + " FROM user_account WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to read the account by id", e);
        }
    }

    @Override
    public Boolean existsByRegistrationNumber(Connection connection, String registrationNumber) {
        String sql = "SELECT 1 FROM user_account WHERE registration_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, registrationNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return Boolean.valueOf(resultSet.next());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to check the registration number", e);
        }
    }

    @Override
    public Long insert(Connection connection, UserAccount account) {
        String sql = "INSERT INTO user_account "
            + "(registration_number, email, role, password_hash, salt, status, created_at) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement =
                 connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setObject(1, account.getRegistrationNumber());
            statement.setObject(2, account.getEmail());
            statement.setObject(3, account.getRole());
            statement.setObject(4, account.getPasswordHash());
            statement.setObject(5, account.getSalt());
            statement.setObject(6, account.getStatus());
            statement.setObject(7, LocalDateTime.now());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getObject(1, Long.class);
                }
                throw new DataAccessException("No generated id returned for the new account", null);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert the account", e);
        }
    }

    @Override
    public List<UserAccount> findByStatus(Connection connection, String status) {
        String sql = "SELECT " + columns + " FROM user_account WHERE status = ? ORDER BY created_at";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<UserAccount> accounts = new ArrayList<>();
                while (resultSet.next()) {
                    accounts.add(map(resultSet));
                }
                return accounts;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to list the accounts by status", e);
        }
    }

    @Override
    public Boolean updateStatus(Connection connection, Long id, String status) {
        String sql = "UPDATE user_account SET status = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, status);
            statement.setObject(2, id);
            return Boolean.valueOf(statement.executeUpdate() > 0);
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update the account status", e);
        }
    }

    @Override
    public Boolean updatePassword(Connection connection, Long id, String passwordHash, String salt) {
        String sql = "UPDATE user_account SET password_hash = ?, salt = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, passwordHash);
            statement.setObject(2, salt);
            statement.setObject(3, id);
            return Boolean.valueOf(statement.executeUpdate() > 0);
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update the account password", e);
        }
    }

    // Private, non-static helper: converts one row into a UserAccount
    private UserAccount map(ResultSet resultSet) throws SQLException {
        UserAccount account = new UserAccount();
        account.setId(resultSet.getObject("id", Long.class));
        account.setRegistrationNumber(resultSet.getObject("registration_number", String.class));
        account.setEmail(resultSet.getObject("email", String.class));
        account.setRole(resultSet.getObject("role", String.class));
        account.setPasswordHash(resultSet.getObject("password_hash", String.class));
        account.setSalt(resultSet.getObject("salt", String.class));
        account.setStatus(resultSet.getObject("status", String.class));
        account.setCreatedAt(resultSet.getObject("created_at", LocalDateTime.class));
        return account;
    }
}