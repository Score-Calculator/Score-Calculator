package mg.scorecalculator.dao;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import mg.scorecalculator.model.account.UserAccount;

public interface UserAccountDao
{

    Optional<UserAccount> findByRegistrationNumber(Connection connection, String registrationNumber);

    Optional<UserAccount> findById(Connection connection, Long id);

    Boolean existsByRegistrationNumber(Connection connection, String registrationNumber);

    Long insert(Connection connection, UserAccount account);

    List<UserAccount> findByStatus(Connection connection, String status);

    Boolean updateStatus(Connection connection, Long id, String status);

    Boolean updatePassword(Connection connection, Long id, String passwordHash, String salt);
}