package get.wordy.auth;

import get.wordy.school.SchoolService;
import get.wordy.core.api.IClassAccessService;
import get.wordy.users.UserProfile;
import get.wordy.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/users")
public class AuthController {

    private final UserService userService;
    private final SchoolService schoolService;
    private final IClassAccessService classAccessService;

    public AuthController(UserService userService, SchoolService schoolService, IClassAccessService classAccessService) {
        this.userService = userService;
        this.schoolService = schoolService;
        this.classAccessService = classAccessService;
    }

    @GetMapping("/auth/status")
    public ResponseEntity<Map<String, Object>> checkLoginStatus(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        HttpHeaders headers = new HttpHeaders();
        headers.setCacheControl(CacheControl.noStore());
        if (authentication != null && authentication.isAuthenticated()) {
            response.put("loggedIn", true);
            response.put("username", authentication.getName());
            UserProfile profile = userService.getProfile(authentication.getName());
            response.put("displayName", String.format("%s %s", profile.getFirstName(), profile.getLastName()));
        } else {
            response.put("loggedIn", false);
        }
        return ResponseEntity.ok().headers(headers).body(response);
    }

    @GetMapping("/meta")
    public ResponseEntity<Meta> getUserPermissions(Authentication authentication) {
        log.info("Retrieving permissions for the user = {}", authentication.getName());

        // extract authorities
        List<String> allowedPermissions = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Meta.MetaBuilder meta = Meta.builder()
                .permissions(allowedPermissions);
        if (allowedPermissions.contains("P_MANAGE_CLASSES")) {
            meta = meta.school(schoolService.getSchoolInfoByOwner(authentication.getName()));
        } else if (allowedPermissions.contains("P_SHARED_CLASS")) {
            meta = meta.school(schoolService.getSchoolInfoByViewer(authentication.getName()));
        }
        return ResponseEntity.ok(meta.build());
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings(Authentication authentication) {
        Settings settings = userService.getSettings(authentication.getName());
        Map<String, Object> userSettings = new HashMap<>();
        userSettings.put("cardsLimitExercise", settings.cardsLimitExercise());
        if (!classAccessService.getParticipantClasses(authentication.getName()).isEmpty()) {
            userSettings.put("schoolUpdatesEnabled", settings.schoolUpdatesEnabled());
        }
        return ResponseEntity.ok(userSettings);
    }

}
