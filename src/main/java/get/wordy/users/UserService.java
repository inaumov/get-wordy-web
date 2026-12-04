package get.wordy.users;

import get.wordy.auth.Settings;
import get.wordy.users.exception.UserAlreadyExistException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

@Slf4j
@Service
@Transactional
public class UserService implements IUserService {

    private static final String CARDS_LIMIT_EXERCISE = "cardsLimitExercise";
    private static final String SCHOOL_UPDATES_ENABLED = "schoolUpdatesEnabled";

    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;
    private final UserSettingsDao userSettingsDao;

    public UserService(PasswordEncoder passwordEncoder,
                       CustomUserDetailsService userDetailsService,
                       UserSettingsDao userSettingsDao) {
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.userSettingsDao = userSettingsDao;
    }

    @Override
    @Transactional
    public UserDto registerUser(UserDto userDto, String userGroup)
            throws UserAlreadyExistException {

        if (emailExists(userDto.getEmail())) {
            throw new UserAlreadyExistException("Account already exists with email: " + userDto.getEmail());
        }

        // the rest of the registration operation
        UserDetails user = User.builder()
                .username(userDto.getFirstName() + userDto.getLastName() + "-temp")
                .password(userDto.getPassword())
                .passwordEncoder(passwordEncoder::encode)
                .roles("USER")
                .build();

        userDetailsService.createUser(user);

        UserProfile userProfile = UserProfile.builder()
                .username(user.getUsername())
                .firstName(userDto.getFirstName())
                .lastName(userDto.getLastName())
                .email(userDto.getEmail())
                .build();
        userDetailsService.createUserProfile(userProfile);
        userDetailsService.addUserToGroup(user.getUsername(), userGroup);

        log.info("New account in '{}' group has been created for email: {}", userGroup, userDto.getEmail());
        return userDto.withUsername(user.getUsername());
    }

    @Override
    public UserProfile saveUser(ProfileEditForm profileForm, String username) {
        if (userDetailsService.emailExistsForAnotherUser(profileForm.getEmail(), username)) {
            throw new EmailAlreadyInUseException();
        }

        UserProfile profile = UserProfile.builder()
                .username(username)
                .firstName(profileForm.getFirstName())
                .lastName(profileForm.getLastName())
                .email(profileForm.getEmail())
                .build();

        try {
            userDetailsService.updateUserProfile(profile);
            if (profileForm.getPassword() != null && !profileForm.getPassword().isBlank()) {
                userDetailsService.updatePassword(username, passwordEncoder.encode(profileForm.getPassword()));
            }
        } catch (DuplicateKeyException exception) {
            throw new EmailAlreadyInUseException(exception);
        }
        return profile;
    }

    @Override
    public UserDto findUserByEmail(String email) {
        return mapToUserDto(userDetailsService.loadUserByUsername(email));
    }

    public UserProfile getProfile(String username) {
        return userDetailsService.loadUserProfile(username);
    }

    @Override
    public List<UserDto> findAllUsers() {
        List<CustomUserDetails> users = List.of();
        return users.stream()
                .map(this::mapToUserDto)
                .toList();
    }

    @Override
    public Settings getSettings(String userId) {
        var savedSettings = userSettingsDao.findByUsername(userId);
        Settings defaults = Settings.defaults();
        return new Settings(
                parseCardsLimit(savedSettings.get(CARDS_LIMIT_EXERCISE), defaults.cardsLimitExercise()),
                parseSchoolUpdatesEnabled(savedSettings.get(SCHOOL_UPDATES_ENABLED), defaults.schoolUpdatesEnabled())
        );
    }

    @Override
    public void updateSettings(String userId, Settings settings, boolean canUpdateSchoolPreference) {
        log.debug("Updating settings for the the user = {}. New settings: {}", userId, settings);
        var savedSettings = userSettingsDao.findByUsername(userId);
        Settings defaults = Settings.defaults();

        int currentCardsLimit = parseCardsLimit(savedSettings.get(CARDS_LIMIT_EXERCISE), defaults.cardsLimitExercise());
        if (settings.cardsLimitExercise() != currentCardsLimit || savedSettings.containsKey(CARDS_LIMIT_EXERCISE)) {
            userSettingsDao.save(userId, CARDS_LIMIT_EXERCISE, String.valueOf(settings.cardsLimitExercise()));
        }

        String currentSchoolUpdatesValue = savedSettings.get(SCHOOL_UPDATES_ENABLED);
        Boolean currentSchoolUpdates = parseSchoolUpdatesEnabled(currentSchoolUpdatesValue,
                defaults.schoolUpdatesEnabled());
        if (canUpdateSchoolPreference && settings.schoolUpdatesEnabled() != null
                && (!settings.schoolUpdatesEnabled().equals(currentSchoolUpdates)
                || currentSchoolUpdatesValue != null)) {
            userSettingsDao.save(userId, SCHOOL_UPDATES_ENABLED, String.valueOf(settings.schoolUpdatesEnabled()));
        }
    }

    private int parseCardsLimit(String value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            int cardsLimit = Integer.parseInt(value);
            return cardsLimit >= 1 && cardsLimit <= 100 ? cardsLimit : defaultValue;
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private Boolean parseSchoolUpdatesEnabled(String value, Boolean defaultValue) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        return defaultValue;
    }

    private boolean emailExists(String email) {
        return userDetailsService.checkEmailExists(email);
    }

    private UserDto mapToUserDto(CustomUserDetails user) {
        UserDto userDto = new UserDto();
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
        return userDto;
    }

}
