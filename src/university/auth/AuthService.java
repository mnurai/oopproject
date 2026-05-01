package university.auth;

import university.users.User;
import university.data.DataManager;

public class AuthService {
    public static User authenticate(String username, String password) {
        for (User u : DataManager.getInstance().getUsers()) {
            if ((u.getUsername().equals(username) || u.getId().equals(username))
                    && u.authenticate(hashPassword(password))) {
                return u;
            }
        }
        return null;
    }

    public static String hashPassword(String password) {
        return password; 
    }
}
