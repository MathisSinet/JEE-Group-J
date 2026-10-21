package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.TestModelDAO;
import fr.cytech.jeegroupj.model.TestModel;

import java.util.List;

/**
 * Interface between the servlet and the DAO
 */
public class TestModelService {
    private final TestModelDAO testModelDAO;

    public TestModelService() {
        this.testModelDAO = new TestModelDAO();
    }

    public TestModel createTestModel(String name, int age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be empty");
        }
        if (age < 0) {
            throw new IllegalArgumentException("age cannot be negative");
        }

        TestModel testModel = new TestModel(name.trim(), age);

        return testModelDAO.create(testModel);
    }

    public List<TestModel> getAllTestModels() {
        return testModelDAO.findAll();
    }
}
