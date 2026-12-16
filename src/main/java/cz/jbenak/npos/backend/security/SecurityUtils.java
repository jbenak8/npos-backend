package cz.jbenak.npos.backend.security;

import lombok.experimental.UtilityClass;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@UtilityClass
public final class SecurityUtils {

    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails userDetails) {
                return userDetails.getUsername();
            } else {
                assert principal != null;
                return principal.toString();
            }
        }
        throw new UnauthorizedException("No user logged in");
    }

    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    public static void authenticateAsSystem() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("system", null, List.of()));
    }

    public static void authenticate(UserDetails userDetails) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
    }

    public static void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }
}
