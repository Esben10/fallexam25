package app.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @JsonProperty
    private int popularityScore;

    @JsonProperty
    private int averageSalary;

    @Enumerated(EnumType.STRING)
    private SkillCategory category;

    @ManyToMany(mappedBy = "skills")
    private Set<Candidate> candidates = new HashSet<>();

    public Skill(SkillCategory category, String description, String name) {
        this.category = category;
        this.description = description;
        this.name = name;
    }
}
