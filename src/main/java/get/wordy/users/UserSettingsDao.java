package get.wordy.users;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class UserSettingsDao {

    private static final String FIND_SETTINGS_SQL = """
            SELECT setting_key, setting_value
            FROM user_settings
            WHERE username = ?
            """;

    private static final String SAVE_SETTING_SQL = """
            INSERT INTO user_settings (username, setting_key, setting_value)
            VALUES (?, ?, ?)
            ON CONFLICT (username, setting_key) DO UPDATE
            SET setting_value = EXCLUDED.setting_value
            """;

    private final JdbcTemplate jdbcTemplate;

    public UserSettingsDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, String> findByUsername(String username) {
        return jdbcTemplate.query(FIND_SETTINGS_SQL,
                        (rs, rowNum) -> Map.entry(
                                rs.getString("setting_key"),
                                rs.getString("setting_value")),
                        username)
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public void save(String username, String settingKey, String settingValue) {
        jdbcTemplate.update(SAVE_SETTING_SQL,
                username,
                settingKey,
                settingValue);
    }
}
