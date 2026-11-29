package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.security.PasswordHasher;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Map;

public class UserService {
    private static String parseFirstname(Map<String, String> params)
        throws FormException {
        String firstname = FormService.parseParam(params, "firstname", 50);
        if (!FormService.validateName(firstname)) {
            throw new FormException("firstname", "Ce champ ne doit contenir que des lettres ou '-'");
        }
        return firstname;
    }

    private static String parseLastname(Map<String, String> params)
        throws FormException {
        String lastname = FormService.parseParam(params, "lastname", 50);
        if (!FormService.validateName(lastname)) {
            throw new FormException("lastname", "Ce champ ne doit contenir que des lettres ou '-'");
        }
        return lastname;
    }

    private static String parseEmail(Map<String, String> params)
        throws FormException {
        String email = FormService.parseParam(params, "email", 200);
        if (!FormService.validateEmail(email)) {
            throw new FormException("email", "Format d'email invalide");
        }
        return email;
    }

    private static String parsePhone(Map<String, String> params)
        throws FormException {
        String phone = FormService.parseParam(params, "phone", 50);
        if (!FormService.validatePhone(phone)) {
            throw new FormException("phone", "Format de numéro téléphone invalide");
        }
        return phone;
    }

    private static String parseAddress(Map<String, String> params)
        throws FormException {
        String address = FormService.parseParam(params, "address", 255);
        if (!FormService.validateAddress(address)) {
            throw new FormException("address", "Format d'adresse invalide");
        }
        return address;
    }

    /**
     * Registers a new user
     * @param params User creation parameters
     * @return the newly-created user
     * @throws FormException if the parameters are invalid
     */
    public static User registerUser(Map<String, String> params)
        throws FormException {
        UserDAO dao = new UserDAO();

        String firstname = parseFirstname(params);
        String lastname = parseLastname(params);
        String email = parseEmail(params);
        String phone = parsePhone(params);
        String address = parseAddress(params);

        // password
        String password = FormService.parseParam(params, "password", 72);
        String passwordConfirm = FormService.parseParam(params, "passwordConfirm", 72);
        if (!password.equals(passwordConfirm)) {
            throw new FormException("passwordConfirm", "Les mots de passe ne correspondent pas");
        }
        if (!FormService.validatePassword(password)) {
            throw new FormException("password", "Le mot de passe doit faire au moins 8 caractères" +
                " et inclure au moins une minuscule, une majuscule, un chiffre et un caractère spécial");
        }

        if (dao.emailExists(email)) {
            throw new FormException("email", "Cette adresse mail est déjà utilisée");
        }

        // Parameters OK, ready to create user

        String passwordHash = PasswordHasher.hash(password);

        User user = new User(
            firstname,
            lastname,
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

    /**
     * Fetches and returns the connected user associated with this request
     * @param request request
     * @return the associated user, or null
     */
    public static User getCurrentUser(HttpServletRequest request) {
        Long userId = SessionService.getUserId(request);
        if (userId == null) {
            return null;
        }
        return new UserDAO().findById(userId);
    }

    /**
     * Updates user information
     * @param user user to update
     * @param params new values: firstname, lastname, email, phone, address
     * @return the updated user
     * @throws FormException if the parameters are invalid
     */
    public static User updateUserInfo(User user, Map<String, String> params)
        throws FormException {
        UserDAO dao = new UserDAO();

        String firstname = parseFirstname(params);
        String lastname = parseLastname(params);
        String email = parseEmail(params);
        String phone = parsePhone(params);
        String address = parseAddress(params);

        if (!email.equals(user.getEmail()) && dao.emailExists(email)) {
            throw new FormException("email", "Cette adresse mail est déjà utilisée");
        }

        user.setFirstname(firstname);
        user.setLastname(lastname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);

        return dao.update(user);
    }

    /**
     * Updates a user's password
     * @param user user to update
     * @param params request parameters: oldPassword, newPassword, passwordConfirm
     * @return the updated user
     * @throws FormException if the parameters are invalid
     */
    public static User updateUserPassword(User user, Map<String, String> params)
        throws FormException {
        String oldPassword = FormService.parseParam(params, "oldPassword", 72);
        String password = FormService.parseParam(params, "newPassword", 72);
        String passwordConfirm = FormService.parseParam(params, "passwordConfirm", 72);

        if (!PasswordHasher.verify(oldPassword, user.getPasswordHash())) {
            throw new FormException("oldPassword", "Mot de passe incorrect");
        }
        if (!password.equals(passwordConfirm)) {
            throw new FormException("passwordConfirm", "Les mots de passe ne correspondent pas");
        }
        if (!FormService.validatePassword(password)) {
            throw new FormException("newPassword", "Le mot de passe doit faire au moins 8 caractères" +
                " et inclure au moins une minuscule, une majuscule, un chiffre et un caractère spécial");
        }

        String passwordHash = PasswordHasher.hash(password);
        user.setPasswordHash(passwordHash);
        return new UserDAO().update(user);
    }

    public static List<User> allUsers() {
        return new UserDAO().findAll();
    }

    public static List<User> allOfRole(UserType role) {
        return new UserDAO().findByType(role);
    }

    public static void deleteUser(HttpServletRequest req)
        throws FormException {
        UserDAO userDAO = new UserDAO();
        ContractService contractService = new ContractService();

        long id = FormService.parseInteger(FormService.convertParameterMap(req.getParameterMap()), "userId");
        User user = userDAO.findById(id);
        if (user == null) throw new FormException("Utilisateur introuvable.");

        Long currentId = SessionService.getUserId(req);
        if (currentId == null || currentId == id) {
            throw new FormException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        if (contractService.countContractsFromClient(id) > 0) {
            throw new FormException("Cet utilisateur possède des contrats et ne peut pas être supprimé.");
        }

        try {
            userDAO.delete(user);
        } catch (PersistenceException e) {
            throw new FormException("Suppression impossible : cet utilisateur est référencé par d'autres données.");
        }
        req.getSession().setAttribute("adminMessage", "Utilisateur supprimé.");
    }

    public static void updateUserRole(HttpServletRequest req)
        throws FormException {
        UserDAO userDAO = new UserDAO();

        Map<String, String> parameters = FormService.convertParameterMap(req.getParameterMap());
        long id = FormService.parseInteger(parameters, "userId");

        UserType type = FormService.parseEnum(parameters, "userType", UserType.class);

        User user = userDAO.findById(id);
        if (user == null) throw new FormException("Utilisateur introuvable.");

        Long currentId = SessionService.getUserId(req);
        if (currentId == null || currentId == id) {
            throw new FormException("Vous ne pouvez pas modifier votre propre rôle.");
        }

        user.setUserType(type);
        userDAO.update(user);
        req.getSession().setAttribute("adminMessage", "Rôle mis à jour.");
    }

}
