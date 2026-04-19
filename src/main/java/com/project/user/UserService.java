package com.project.user;

import com.project.calendar.EventRepository;
import com.project.calendar.EventParticipantRepository;
import com.project.logs.EventLogService;
import com.project.notify.NotificationRepository;
import com.project.user.dto.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder enc;
    private final EventLogService events;

    private final NotificationRepository notificationRepo;
    private final EventParticipantRepository eventParticipantRepo;
    private final EventRepository eventRepo;

    public UserService(
            UserRepository repo,
            PasswordEncoder enc,
            EventLogService events,
            NotificationRepository notificationRepo,
            EventParticipantRepository eventParticipantRepo,
            EventRepository eventRepo
    ) {
        this.repo = repo;
        this.enc = enc;
        this.events = events;
        this.notificationRepo = notificationRepo;
        this.eventParticipantRepo = eventParticipantRepo;
        this.eventRepo = eventRepo;
    }

    private Authentication auth() { return SecurityContextHolder.getContext().getAuthentication(); }
    private String actor()       { return auth().getName(); }
    private boolean isAdmin()    { return auth().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")); }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String normEmail(String s) {
        return s == null ? null : s.trim().toLowerCase();
    }

    private User saveHandlingDup(User u) {
        try {
            return repo.save(u);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            String msg = String.valueOf(e.getMostSpecificCause()).toLowerCase();
            if (msg.contains("uk_users_login")) throw new RuntimeException("login_taken");
            if (msg.contains("uk_users_email")) throw new RuntimeException("email_taken");
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<User> listAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public User get(String id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("user_not_found"));
    }

    @Transactional
    public User create(CreateUserRequest r) {
        String phone = trimOrNull(r.phone);
        String email = normEmail(r.email);
        String login = r.login == null ? null : r.login.trim();

        if (login == null || login.isBlank()) throw new IllegalArgumentException("bad_login");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("bad_email");

        if (repo.existsByLoginIgnoreCase(login)) throw new IllegalArgumentException("login_taken");
        if (repo.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("email_taken");

        if (r.password == null || r.password.isBlank())
            throw new IllegalArgumentException("bad_password");

        // backend ожидает confirmPassword (как у тебя в DTO)
        if (r.confirmPassword == null || !r.password.equals(r.confirmPassword))
            throw new IllegalArgumentException("password_confirmation_mismatch");

        var u = new User();
        u.setId(UUID.randomUUID().toString());
        u.setLogin(login);
        u.setEmail(email);
        u.setFirstName(r.firstName == null ? "" : r.firstName.trim());
        u.setLastName(r.lastName == null ? "" : r.lastName.trim());
        u.setPhone(phone);
        u.setRole(r.role == null ? Role.USER : r.role);
        u.setPasswordHash(enc.encode(r.password));

        var saved = saveHandlingDup(u);

        events.log(actor(), "CREATE", "USER", saved.getId(),
                "{\"login\":\""+saved.getLogin()+"\",\"role\":\""+saved.getRole()+"\"}");

        return saved;
    }

    /**
     * ADMIN update любого пользователя — БЕЗ delete внутри!
     */
    @Transactional
    public User updateAdmin(String id, UpdateUserRequest r) {
        var u = get(id);

        String phone = trimOrNull(r.phone);
        String email = r.email == null ? null : normEmail(r.email);

        // нельзя "снять админа" с последнего ADMIN
        if (u.getRole() == Role.ADMIN && r.role != null && r.role != Role.ADMIN) {
            if (repo.countByRole(Role.ADMIN) <= 1) {
                throw new IllegalArgumentException("cannot_change_last_admin");
            }
        }

        // применяем изменения
        if (r.email != null) u.setEmail(email);
        if (r.firstName != null) u.setFirstName(r.firstName.trim());
        if (r.lastName != null) u.setLastName(r.lastName.trim());
        if (r.phone != null) u.setPhone(phone);
        if (r.avatarUrl != null) u.setAvatarUrl(trimOrNull(r.avatarUrl));
        if (r.role != null) u.setRole(r.role);

        // проверка уникальности email/login с исключением текущего пользователя
        if (r.email != null) {
            boolean conflict = repo.findByEmailIgnoreCase(u.getEmail())
                    .filter(other -> !other.getId().equals(u.getId()))
                    .isPresent();
            if (conflict) throw new IllegalArgumentException("email_taken");
        }


        var saved = saveHandlingDup(u);

        events.log(actor(), "UPDATE", "USER", saved.getId(), Map.of(
                "role", saved.getRole() == null ? "" : saved.getRole().name()
        ));

        return saved;
    }

    @Transactional
    public User updateSelf(String id, SelfUpdateRequest r) {
        var u = get(id);
        String who = actor();

        if (!isAdmin() && !u.getLogin().equalsIgnoreCase(who))
            throw new AccessDeniedException("forbidden");

        String phone = trimOrNull(r.phone);
        String email = r.email == null ? null : normEmail(r.email);

        if (r.email != null) u.setEmail(email);
        if (r.firstName != null) u.setFirstName(r.firstName.trim());
        if (r.lastName != null) u.setLastName(r.lastName.trim());
        if (r.phone != null) u.setPhone(phone);
        if (r.avatarUrl != null) u.setAvatarUrl(trimOrNull(r.avatarUrl));

        if (r.email != null) {
            boolean conflict = repo.findByEmailIgnoreCase(u.getEmail())
                    .filter(other -> !other.getId().equals(u.getId()))
                    .isPresent();
            if (conflict) throw new IllegalArgumentException("email_taken");
        }

        var saved = saveHandlingDup(u);

        events.log(who, "UPDATE", "USER", saved.getId(), Map.of(
                "self", true,
                "email", saved.getEmail() == null ? "" : saved.getEmail()
        ));

        return saved;
    }

    /**
     * HARD DELETE пользователя (как ты хочешь):
     * 1) notifications
     * 2) event_participants
     * 3) creator событий -> переназначить на текущего админа
     * 4) users
     */
    @Transactional
    public void delete(String id) {
        var u = get(id);

        if (u.getRole() == Role.ADMIN && repo.countByRole(Role.ADMIN) <= 1)
            throw new IllegalArgumentException("cannot_delete_last_admin");

        // текущий админ (кто удаляет)
        String adminId = repo.findByLoginIgnoreCase(actor())
                .map(User::getId)
                .orElse(null);

        // 1) удалить уведомления
        notificationRepo.deleteByUserId(id);

        // 2) удалить участия в событиях
        eventParticipantRepo.deleteByUserId(id);

        // 3) если был создателем событий — переназначить creator на админа
        if (adminId != null) {
            eventRepo.reassignCreator(id, adminId);
        }

        // 4) удалить пользователя
        repo.deleteById(id);

        events.log(actor(), "DELETE", "USER", id, Map.of(
                "login", u.getLogin(),
                "email", u.getEmail() == null ? "" : u.getEmail(),
                "role",  u.getRole() == null ? "" : u.getRole().name()
        ));
    }

    @Transactional
    public void changePassword(String id, ChangePasswordRequest r) {
        var u = get(id);
        String who = actor();
        boolean admin = isAdmin();

        if (!admin && !u.getLogin().equalsIgnoreCase(who))
            throw new AccessDeniedException("forbidden");

        if (!admin) {
            if (r.oldPassword == null || !enc.matches(r.oldPassword, u.getPasswordHash()))
                throw new IllegalArgumentException("bad_current_password");
        }

        if (r.newPassword == null || r.newPassword.isBlank())
            throw new IllegalArgumentException("bad_new_password");

        if (r.confirmNewPassword != null && !r.newPassword.equals(r.confirmNewPassword))
            throw new IllegalArgumentException("new_password_confirmation_mismatch");

        u.setPasswordHash(enc.encode(r.newPassword));
        u.setPasswordChangedAt(Instant.now());
        repo.save(u);

        events.log(who, "CHANGE_PASSWORD", "USER", id, Map.of(
                "by_admin", admin
        ));
    }
}
