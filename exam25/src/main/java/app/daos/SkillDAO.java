package app.daos;

import app.entities.Skill;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class SkillDAO {

    private final EntityManager em;

    public SkillDAO(EntityManager em) {
        this.em = em;
    }

    // Create
    public Skill create(Skill skill) {
        em.getTransaction().begin();
        em.persist(skill);
        em.getTransaction().commit();
        return skill;
    }

    // Read by ID
    public Optional<Skill> findById(Long id) {
        return Optional.ofNullable(em.find(Skill.class, id));
    }

    // Read all
    public List<Skill> findAll() {
        TypedQuery<Skill> query = em.createQuery("SELECT s FROM Skill s", Skill.class);
        return query.getResultList();
    }

    // Update
    public Skill update(Skill skill) {
        em.getTransaction().begin();
        Skill updated = em.merge(skill);
        em.getTransaction().commit();
        return updated;
    }

    // Delete
    public boolean delete(Long id) {
        Optional<Skill> optional = findById(id);
        if (optional.isPresent()) {
            em.getTransaction().begin();
            em.remove(optional.get());
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public Optional<Skill> findByName(String name) {
        TypedQuery<Skill> query = em.createQuery("SELECT s FROM Skill s WHERE s.name = :name", Skill.class);
        query.setParameter("name", name);
        return query.getResultList().stream().findFirst();
    }
}
