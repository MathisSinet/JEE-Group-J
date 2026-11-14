package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.security.PasswordHasher;

import java.util.Map;

public class UserService {
    /**
     * Registers a new user
     * @param params User creation parameters
     * @return the newly-created user
     * @throws FormException if the parameters are invalid
     */
    public static User registerUser(Map<String, String> params)
        throws FormException {
        UserDAO dao = new UserDAO();

        // firstName
        String firstName = FormService.parseParam(params, "firstName", 50);
        if (!FormService.validateName(firstName)) {
            throw new FormException("firstName", "Ce champ ne doit contenir que des lettres ou '-'");
        }

        // lastName
        String lastName = FormService.parseParam(params, "lastName", 50);
        if (!FormService.validateName(lastName)) {
            throw new FormException("lastName", "Ce champ ne doit contenir que des lettres ou '-'");
        }

        // email
        String email = FormService.parseParam(params, "email", 200);
        if (!FormService.validateEmail(email)) {
            throw new FormException("email", "Format d'email invalide");
        }

        // phone
        String phone = FormService.parseParam(params, "phone", 50);
        if (!FormService.validatePhone(phone)) {
            throw new FormException("phone", "Format de numéro téléphone invalide");
        }

        // address
        String address = FormService.parseParam(params, "address", 255);
        if (!FormService.validateAddress(address)) {
            throw new FormException("address", "Format d'adresse invalide");
        }

        // password
        String password = FormService.parseParam(params, "password", 72);
        String passwordConfirm = FormService.parseParam(params, "passwordConfirm", 72);
        if (!password.equals(passwordConfirm)) {
            throw new FormException("passwordConfirm", "Les mots de passe ne correspondent pas");
        }
        if (!FormService.validatePassword(password)) {
            throw new FormException("password", "Le mot de passe doit faire au moins 8 caractères" +
                "et inclure au moins une minuscule, une majuscule, un chiffre et un caractère spécial");
        }

        if (dao.emailExists(email)) {
            throw new FormException("email", "Cette adresse mail est déjà utilisée");
        }

        // Parameters OK, ready to create user

        String passwordHash = PasswordHasher.hash(password);

        User user = new User(
            firstName,
            lastName,
            email,
            phone,
            address,
            passwordHash,
            UserType.CLIENT
        );

        return dao.save(user);
    }

    /**
     * Authenticates a user from the given login form params
     * @param params login form params map
     * @return the user
     * @throws FormException if the credentials are invalid
     */
    public static User authenticateUser(Map<String, String> params)
        throws FormException
    {
        UserDAO dao = new UserDAO();

        String email = FormService.parseParam(params, "email");
        String password = FormService.parseParam(params, "password");

        User user = dao.findByEmail(email);

        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new FormException("Adresse mail ou mot de passe invalides.");
        }

        return user;
    }
}
