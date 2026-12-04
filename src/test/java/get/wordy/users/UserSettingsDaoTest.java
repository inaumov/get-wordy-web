package get.wordy.users;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UserSettingsDao.class)
@Testcontainers(disabledWithoutDocker = true)
@TestPropertySource(properties = {
        "spring.flyway.locations=classpath:db/migration/users"
})
class UserSettingsDaoTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private UserSettingsDao userSettingsDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
    }

    @Test
    void getNoParametersForTheUser() {
        insertUser("user-one");

        assertThat(userSettingsDao.findByUsername("user-one")).isEmpty();
    }

    @Test
    void saveAndReadsMultipleParameters() {
        insertUser("user-one");

        userSettingsDao.save("user-one", "cardsLimitExercise", "12");
        userSettingsDao.save("user-one", "schoolUpdatesEnabled", "false");

        assertThat(userSettingsDao.findByUsername("user-one"))
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "cardsLimitExercise", "12",
                        "schoolUpdatesEnabled", "false"));
    }

    @Test
    void updateExistingParameter() {
        insertUser("user-one");

        userSettingsDao.save("user-one", "cardsLimitExercise", "7");
        userSettingsDao.save("user-one", "cardsLimitExercise", "10");

        assertThat(userSettingsDao.findByUsername("user-one"))
                .containsExactly(Map.entry("cardsLimitExercise", "10"));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_settings WHERE username = ? AND setting_key = ?",
                Integer.class,
                "user-one",
                "cardsLimitExercise")).isEqualTo(1);
    }

    @Test
    void saveParametersToDifferentAccount() {
        insertUser("user-one");
        insertUser("user-two");
        userSettingsDao.save("user-one", "cardsLimitExercise", "8");
        userSettingsDao.save("user-two", "cardsLimitExercise", "15");

        assertThat(userSettingsDao.findByUsername("user-one"))
                .containsExactly(Map.entry("cardsLimitExercise", "8"));
        assertThat(userSettingsDao.findByUsername("user-two"))
                .containsExactly(Map.entry("cardsLimitExercise", "15"));
    }

    @Test
    void databaseRejectsEmptyParameterKeys() {
        insertUser("user-one");

        assertThatThrownBy(() -> userSettingsDao.save("user-one", "", "value"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsEmptyParameterValues() {
        insertUser("user-one");

        assertThatThrownBy(() -> userSettingsDao.save("user-one", "cardsLimitExercise", ""))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insertUser(String username) {
        jdbcTemplate.update("INSERT INTO users (username, password, enabled) VALUES (?, ?, ?)", username, "pass", true);
    }

}
