package repository;

import model.Application;

import java.util.ArrayList;
import java.util.List;

/** Keeps applications in memory. */
public class ApplicationRepository {
    private final List<Application> store = new ArrayList<>();
    private int nextId = 1;

    public Application save(Application application) {
        application.setId(nextId++);
        store.add(application);
        return application;
    }

    public List<Application> findAll() {
        return new ArrayList<>(store);
    }

    public List<Application> findByRollNo(String rollNo) {
        List<Application> found = new ArrayList<>();
        for (Application a : store) {
            if (a.getStudent().getRollNo().equalsIgnoreCase(rollNo)) {
                found.add(a);
            }
        }
        return found;
    }

    public boolean existsFor(String rollNo, int scholarshipId) {
        for (Application a : store) {
            if (a.getStudent().getRollNo().equalsIgnoreCase(rollNo)
                    && a.getScholarship().getId() == scholarshipId) {
                return true;
            }
        }
        return false;
    }

    public boolean existsForScholarship(int scholarshipId) {
        for (Application a : store) {
            if (a.getScholarship().getId() == scholarshipId) {
                return true;
            }
        }
        return false;
    }
}
