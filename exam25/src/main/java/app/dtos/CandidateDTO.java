package app.dtos;

import app.entities.Candidate;
import app.entities.Skill;
import app.entities.SkillCategory;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class CandidateDTO {
    private Long id;
    private String name;
    private String phone;
    private String educationBackground;
    private List<SkillDTO> skills;

    // Constructor for manual field mapping
    public CandidateDTO(Long id, String name, String phone, String educationBackground, List<SkillDTO> skills) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.educationBackground = educationBackground;
        this.skills = skills;
    }

    // Constructor from entity
    public CandidateDTO(Candidate candidate) {
        this.id = candidate.getId();
        this.name = candidate.getName();
        this.phone = candidate.getPhone();
        this.educationBackground = candidate.getEducationBackground();
        if (candidate.getSkills() != null) {
            this.skills = candidate.getSkills().stream()
                    .map(SkillDTO::new)
                    .collect(Collectors.toList());
        }
    }
}

