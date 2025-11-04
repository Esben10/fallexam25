package app.daos;

import app.entities.Candidate;
import app.entities.Skill;
import app.entities.SkillCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class CandidateDAO {

    private final EntityManager em;

    public CandidateDAO(EntityManager em) {
        this.em = em;
    }

    // Create
    public Candidate create(Candidate candidate) {
        em.getTransaction().begin();
        em.persist(candidate);
        em.getTransaction().commit();
        return candidate;
    }

    // Read by ID
    public Optional<Candidate> findById(Long id) {
        Candidate candidate = em.find(Candidate.class, id);
        return Optional.ofNullable(candidate);
    }

    // Read all
    public List<Candidate> findAll() {
        TypedQuery<Candidate> query = em.createQuery("SELECT c FROM Candidate c", Candidate.class);
        return query.getResultList();
    }

    // Update
    public Candidate update(Candidate candidate) {
        em.getTransaction().begin();
        Candidate updated = em.merge(candidate);
        em.getTransaction().commit();
        return updated;
    }

    // Delete
    public boolean delete(Long id) {
        Optional<Candidate> optional = findById(id);
        if (optional.isPresent()) {
            em.getTransaction().begin();
            em.remove(optional.get());
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    // Link a skill
    public void addSkill(Candidate candidate, Skill skill) {
        em.getTransaction().begin();
        candidate.addSkill(skill);  // Uses helper in Candidate entity
        em.merge(candidate);
        em.getTransaction().commit();
    }

    // Optional: unlink a skill
    public void removeSkill(Candidate candidate, Skill skill) {
        em.getTransaction().begin();
        candidate.removeSkill(skill);
        em.merge(candidate);
        em.getTransaction().commit();
    }

    public List<Candidate> findBySkillCategory(SkillCategory category) {
        TypedQuery<Candidate> query = em.createQuery(
                "SELECT DISTINCT c FROM Candidate c JOIN c.skills s WHERE s.category = :category", Candidate.class);
        query.setParameter("category", category);
        return query.getResultList();
    }
}
