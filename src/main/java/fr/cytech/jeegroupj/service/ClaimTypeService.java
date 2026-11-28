package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.ClaimTypeDAO;
import fr.cytech.jeegroupj.model.ClaimType;

import java.util.List;

public class ClaimTypeService {
    public static List<ClaimType> all() {
        return new ClaimTypeDAO().findAll();
    }
}
