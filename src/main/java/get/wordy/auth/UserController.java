package get.wordy.auth;

import get.wordy.core.api.IClassAccessService;
import get.wordy.core.api.bean.ClassViewerInfo;
import get.wordy.school.SchoolService;
import get.wordy.users.CustomUserDetails;
import get.wordy.users.EmailAlreadyInUseException;
import get.wordy.users.ProfileEditForm;
import get.wordy.users.UserService;
import get.wordy.users.UserProfile;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final UserService userService;
    private final IClassAccessService classAccessService;
    private final SchoolService schoolService;

    public UserController(UserService userService, IClassAccessService classAccessService, SchoolService schoolService) {
        this.userService = userService;
        this.classAccessService = classAccessService;
        this.schoolService = schoolService;
    }

    @PostMapping(value = "/profile", consumes = "application/x-www-form-urlencoded")
    public String updateProfile(@Valid @ModelAttribute("userProfile") ProfileEditForm profileForm,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                BindingResult result,
                                Model model) {

        log.info("Attempt to update account for user: {}", userDetails.getUsername());
        boolean passwordProvided = profileForm.getPassword() != null && !profileForm.getPassword().isBlank();
        boolean confirmationProvided = profileForm.getMatchingPassword() != null && !profileForm.getMatchingPassword().isBlank();
        if ((passwordProvided || confirmationProvided)
                && !Objects.equals(profileForm.getPassword(), profileForm.getMatchingPassword())) {
            result.rejectValue("matchingPassword", "password.mismatch", "Passwords do not match");
        }

        if (!result.hasErrors()) {
            try {
                UserProfile savedProfile = userService.saveUser(profileForm, userDetails.getUsername());
                profileForm.setFirstName(savedProfile.getFirstName());
                profileForm.setLastName(savedProfile.getLastName());
                profileForm.setEmail(savedProfile.getEmail());
                model.addAttribute("profileUpdated", true);
            } catch (EmailAlreadyInUseException exception) {
                result.rejectValue("email", "email.in.use", "Email is already in use");
            }
        }

        profileForm.setPassword(null);
        profileForm.setMatchingPassword(null);
        populateAccountModel(model, userDetails);
        return "account";
    }

    private void populateAccountModel(Model model, CustomUserDetails userDetails) {
        model.addAttribute("settings", userService.getSettings(userDetails.getUsername()));
        model.addAttribute("hasClassAccess", hasClassAccess(userDetails.getUsername()));
        if (userDetails.hasPermissionOrRole("P_MANAGE_CLASSES")) {
            model.addAttribute("schoolInfo", schoolService.getSchoolInfoByOwner(userDetails.getUsername()));
        }
        if (userDetails.hasPermissionOrRole("P_SHARED_CLASS")) {
            model.addAttribute("schoolInfo", schoolService.getSchoolInfoByViewer(userDetails.getUsername()));
        }
    }

    @GetMapping("/my-classes")
    public ResponseEntity<List<ClassViewerInfo>> getParticipantClasses(Principal user) {
        List<ClassViewerInfo> classes = classAccessService.getParticipantClasses(user.getName());
        return ResponseEntity.ok(classes);
    }

    @PostMapping(value = "/settings", consumes = "application/x-www-form-urlencoded")
    public String updateSettings(@Valid @ModelAttribute("settings") Settings settings,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 Model model) {
        boolean hasClassAccess = hasClassAccess(userDetails.getUsername());
        if (result.hasErrors()) {
            UserProfile profile = userService.getProfile(userDetails.getUsername());
            ProfileEditForm profileForm = new ProfileEditForm();
            profileForm.setFirstName(profile.getFirstName());
            profileForm.setLastName(profile.getLastName());
            profileForm.setEmail(profile.getEmail());
            model.addAttribute("userProfile", profileForm);
            populateAccountModel(model, userDetails);
            model.addAttribute("settings", settings);
            return "account";
        }
        userService.updateSettings(userDetails.getUsername(), settings, hasClassAccess);
        return "redirect:/account";  // redirect to refresh page
    }

    private boolean hasClassAccess(String username) {
        return !classAccessService.getParticipantClasses(username).isEmpty();
    }

}
