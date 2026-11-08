package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.model.User;

public class UserDAO extends GenericDAO<User> {
    public UserDAO() {
        super(User.class);
    }
}
