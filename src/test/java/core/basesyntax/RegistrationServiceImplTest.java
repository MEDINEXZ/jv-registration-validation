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
    private static final String ANOTHER_VALID_LOGIN = "anotherLogin";
    private static final String VALID_PASSWORD = "validPassword";
    private static final String ANOTHER_PASSWORD = "anotherPassword";
    private static final String MIN_LENGTH_VALUE = "abcdef";
    private static final String LONGER_THAN_MIN_VALUE = "abcdefgh";
    private static final String EMPTY_VALUE = "";
    private static final String SHORT_VALUE = "abc";
    private static final String ONE_CHAR_SHORT_VALUE = "abcde";
    private static final int VALID_AGE = 18;
    private static final int OVER_MIN_AGE = 20;
    private static final int ZERO_AGE = 0;
    private static final int UNDERAGE = 17;
    private static final int NEGATIVE_AGE = -1;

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
        user.setLogin(MIN_LENGTH_VALUE);
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser(LONGER_THAN_MIN_VALUE, VALID_PASSWORD, VALID_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
    }

    @Test
    void register_validPassword_ok() {
        user.setPassword(MIN_LENGTH_VALUE);
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser(ANOTHER_VALID_LOGIN, LONGER_THAN_MIN_VALUE, VALID_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
    }

    @Test
    void register_validAge_ok() {
        user.setAge(VALID_AGE);
        assertEquals(user, registrationService.register(user));

        User anotherUser = createUser(ANOTHER_VALID_LOGIN, VALID_PASSWORD, OVER_MIN_AGE);
        assertEquals(anotherUser, registrationService.register(anotherUser));
        assertTrue(Storage.people.contains(anotherUser));
    }

    @Test
    void register_invalidLogin_notOk() {
        user.setLogin(EMPTY_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setLogin(SHORT_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setLogin(ONE_CHAR_SHORT_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_invalidPassword_notOk() {
        user.setPassword(EMPTY_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setPassword(SHORT_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setPassword(ONE_CHAR_SHORT_VALUE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    @Test
    void register_invalidAge_notOk() {
        user.setAge(ZERO_AGE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setAge(UNDERAGE);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
        user.setAge(NEGATIVE_AGE);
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
        User existingUser = createUser(VALID_LOGIN, ANOTHER_PASSWORD, VALID_AGE);
        Storage.people.add(existingUser);
        assertThrows(RegistrationException.class,
                () -> registrationService.register(user));
    }

    private User createUser(String login, String password, int age) {
        User newUser = new User();
        newUser.setLogin(login);
        newUser.setPassword(password);
        newUser.setAge(age);
        return newUser;
    }
}
