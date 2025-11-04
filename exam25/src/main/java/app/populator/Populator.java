package app.populator;

import app.entities.Candidate;
import app.entities.Skill;
import app.entities.SkillCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class Populator {

    public static void populate(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        // Skills
        Skill java = new Skill(SkillCategory.PROG_LANG, "Java programming", "Java");
        Skill sql = new Skill(SkillCategory.DB, "PostgreSQL database", "Postgres");
        Skill react = new Skill(SkillCategory.FRONTEND, "React.js framework", "React");
        Skill docker = new Skill(SkillCategory.DEVOPS, "Containerization tool", "Docker");
        Skill pytest = new Skill(SkillCategory.TESTING, "Python testing framework", "Pytest");
        Skill spring = new Skill(SkillCategory.FRAMEWORK, "Spring Boot framework", "Spring");

        em.persist(java);
        em.persist(sql);
        em.persist(react);
        em.persist(docker);
        em.persist(pytest);
        em.persist(spring);

        // Candidates
        Candidate alice = new Candidate("Alice", "12345678", "CS");
        alice.addSkill(java);
        alice.addSkill(sql);
        alice.addSkill(react);

        Candidate bob = new Candidate("Bob", "87654321", "IT");
        bob.addSkill(docker);
        bob.addSkill(java);

        Candidate carol = new Candidate("Carol", "55555555", "SE");
        carol.addSkill(pytest);
        carol.addSkill(react);
        carol.addSkill(spring);

        // Persist candidates
        em.persist(alice);
        em.persist(bob);
        em.persist(carol);

        em.getTransaction().commit();
        em.close();
    }
}
