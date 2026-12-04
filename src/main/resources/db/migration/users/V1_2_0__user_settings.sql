CREATE TABLE IF NOT EXISTS user_settings
(
    username      VARCHAR(50)  NOT NULL,
    setting_key   VARCHAR(100) NOT NULL,
    setting_value VARCHAR(255) NOT NULL,
    PRIMARY KEY (username, setting_key),
    CONSTRAINT ck_user_settings_key_not_empty CHECK (length(setting_key) > 0),
    CONSTRAINT ck_user_settings_value_not_empty CHECK (length(setting_value) > 0),
    CONSTRAINT fk_user_settings_user FOREIGN KEY (username) REFERENCES users (username)
        ON UPDATE CASCADE ON DELETE CASCADE
);
