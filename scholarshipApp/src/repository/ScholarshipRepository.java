package repository;

import model.Scholarship;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Keeps scholarships in memory. Its only job is storing and finding them. */
public class ScholarshipRepository {
    private final Map<Integer, Scholarship> store = new LinkedHashMap<>();
    private int nextId = 1;

    public Scholarship save(Scholarship scholarship) {
        if (scholarship.getId() == 0) {
            scholarship.setId(nextId++);
        }
        store.put(scholarship.getId(), scholarship);
        return scholarship;
    }

    public Scholarship findById(int id) {
        return store.get(id);
    }

    public List<Scholarship> findAll() {
        return new ArrayList<>(store.values());
    }

    public void delete(int id) {
        store.remove(id);
    }
}
