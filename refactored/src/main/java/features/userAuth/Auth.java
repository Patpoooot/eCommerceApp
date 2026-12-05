package features.userAuth;

import java.util.Optional;

import features.utilityClasses.Collection;

public class Auth {
    public enum LoginStatus {
        SUCCESS,
        UNKNOWN_USERNAME,
        INCORRECT_PASSWORD
    }

    public record LoginResult(LoginStatus status, User user) {
    }

    public static LoginResult findUser(Collection<User> users, String username, String password) {
        User user = users.findFirst(candidate -> candidate.getUserName().equals(username))
                .orElse(null);

        if (user == null) {
            return new LoginResult(LoginStatus.UNKNOWN_USERNAME, null);
        }
        if (!user.getUserPassword().equals(password)) {
            return new LoginResult(LoginStatus.INCORRECT_PASSWORD, null);
        }
        return new LoginResult(LoginStatus.SUCCESS, user);
    }

    public static boolean isUsernameUnique(Collection<User> users, String username) {
        return users.findFirst(user -> user.getUserName().equals(username)).isEmpty();
    }

    public static Optional<User> createUser(
            Collection<User> users, boolean admin, String username, String password) {
        if (!isUsernameUnique(users, username)) {
            return Optional.empty();
        }

        User user = admin
                ? new Admin(username, password, 1)
                : new Customer(username, password, 0);
        users.addCollectable(user);
        return Optional.of(user);
    }

    public static boolean changeUsername(Collection<User> users, User user, String newUsername) {
        if (!isUsernameUnique(users, newUsername)) {
            return false;
        }
        user.setUserName(newUsername);
        return true;
    }
}
