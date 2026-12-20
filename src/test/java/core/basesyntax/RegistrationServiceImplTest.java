package core.basesyntax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.basesyntax.db.Storage;
import core.basesyntax.exception.RegistrationException;
import core.basesyntax.model.User;
import core.basesyntax.service.RegistrationService;
import core.basesyntax.service.RegistrationServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RegistrationServiceImplTest {
    private static final String VALID_LOGIN = "validLogin";
    private static final String VALID_PASSWORD = "validPassword";
    private static final String INVALID_CASE = "abcde";
    private static final int VALID_AGE = 18;

    private static RegistrationService registrationService;
    private User user;

    @BeforeAll
    static void beforeAll() {
        registrationService = new RegistrationServiceImpl();
    }

    @BeforeEach
    void setUp() {
        user = new User();
        user.setLogin(VALID_LOGIN);
        user.setPassword(VALID_PASSWORD);
        user.setAge(VALID_AGE);
    }

    @AfterEach
    void tearDown() {
        Storage.people.clear();
    }

    @Test
    void register_nullLogin_notOk() {
        user.setLogin(null);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_nullPassword_notOk() {
        user.setPassword(null);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_nullAge_notOk() {
        user.setAge(null);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_nullUser_notOk() {
        assertThrows(RegistrationException.class,
                () -> registrationService.register(null));
    }

    @Test
    void register_validLogin_ok() {
        user.setLogin("abcdef");
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser("abcdefgh", VALID_PASSWORD, VALID_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
    }

    @Test
    void register_validPassword_ok() {
        user.setPassword("abcdef");
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser("anotherLogin", "abcdefgh", VALID_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
    }

    @Test
    void register_validAge_ok() {
        user.setAge(VALID_AGE);
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser("anotherLogin", VALID_PASSWORD, VALID_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
    }

    @Test
    void register_invalidLogin_notOk() {
        user.setLogin("");
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setLogin("abc");
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setLogin(INVALID_CASE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_invalidPassword_notOk() {
        user.setPassword("");
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setPassword("abc");
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setPassword(INVALID_CASE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_invalidAge_notOk() {
        user.setAge(0);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setAge(17);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setAge(-1);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_validUser_ok() {
        User actual = registrationService.register(user);
        assertEquals(user, actual);
        assertTrue(Storage.people.contains(actual));
    }

    @Test
    void register_existingLogin_notOk() {
        User existingUser = createUser(VALID_LOGIN, "aafdafdfa", VALID_AGE);
        Storage.people.add(existingUser);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    private User createUser(String login, String password, Integer age) {
        User newUser = new User();
        newUser.setLogin(login);
        newUser.setPassword(password);
        newUser.setAge(age);
        return newUser;
    }
}
