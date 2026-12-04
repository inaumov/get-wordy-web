package get.wordy.users;

import get.wordy.auth.Settings;

import java.util.List;

public interface IUserService {

    UserDto registerUser(UserDto userDto, String role);

    UserProfile saveUser(ProfileEditForm profileForm, String username);

    UserDto findUserByEmail(String email);

    List<UserDto> findAllUsers();

    void updateSettings(String userId, Settings settings, boolean canUpdateSchoolPreference);

    Settings getSettings(String userId);

}
