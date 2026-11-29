package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.Coverage;

import java.util.List;

public class CoverageService {
    public static List<Coverage> all() {
        return new CoverageDAO().findAll();
    }
}
