package app.controllers;

import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import app.entities.SkillCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.http.Context;

import java.util.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Collectors;

public class CandidateController {

    private final CandidateDAO candidateDAO;
    private final SkillDAO skillDAO;

    public CandidateController(CandidateDAO candidateDAO, SkillDAO skillDAO) {
        this.candidateDAO = candidateDAO;
        this.skillDAO = skillDAO;
    }

    // GET /candidates
    public void getAll(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        List<Candidate> candidates;

        if (categoryParam != null) {
            try {
                SkillCategory category = SkillCategory.valueOf(categoryParam.toUpperCase());
                candidates = candidateDAO.findBySkillCategory(category);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid skill category");
                return;
            }
        } else {
            candidates = candidateDAO.findAll();
        }

        List<CandidateDTO> dtos = candidates.stream()
                .map(CandidateDTO::new)
                .collect(Collectors.toList());
        ctx.json(dtos);
    }



    public void getById(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));

        candidateDAO.findById(id)
                .ifPresentOrElse(candidate -> {
                    try {
                        Set<Skill> candidateSkills = candidate.getSkills();

                        // Candidate has no skills
                        if (candidateSkills.isEmpty()) {
                            ctx.json(candidate);
                            return;
                        }

                        // Build comma-separated slugs for API request
                        String slugs = candidateSkills.stream()
                                .map(skill -> skill.getName().toLowerCase())
                                .collect(Collectors.joining(","));

                        String urlString = "https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats?slugs=" + slugs;

                        // Make HTTP request
                        HttpClient client = HttpClient.newHttpClient();
                        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(urlString))
                                .GET()
                                .build();

                        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                        // Parse JSON into Map
                        ObjectMapper mapper = new ObjectMapper();
                        Map<String, Object> apiResponse = mapper.readValue(response.body(), Map.class);
                        List<Map<String, Object>> apiData = (List<Map<String, Object>>) apiResponse.get("data");

                        // Build enriched skills inline
                        List<Map<String, Object>> enrichedSkills = candidateSkills.stream()
                                .map(skill -> {
                                    Map<String, Object> skillMap = new HashMap<>();
                                    skillMap.put("name", skill.getName());
                                    skillMap.put("description", skill.getDescription());
                                    skillMap.put("category", skill.getCategory() != null ? skill.getCategory().name() : null);

                                    // Match API data by slug
                                    apiData.stream()
                                            .filter(d -> d.get("slug").toString().equalsIgnoreCase(skill.getName()))
                                            .findFirst()
                                            .ifPresent(m -> {
                                                skillMap.put("popularityScore", m.get("popularityScore"));
                                                skillMap.put("averageSalary", m.get("averageSalary"));
                                            });

                                    return skillMap;
                                })
                                .collect(Collectors.toList());

                        // Build final output map
                        Map<String, Object> candidateOutput = new HashMap<>();
                        candidateOutput.put("id", candidate.getId());
                        candidateOutput.put("name",candidate.getName());
                        candidateOutput.put("phone", candidate.getPhone());
                        candidateOutput.put("educationBackground", candidate.getEducationBackground());
                        candidateOutput.put("skills", enrichedSkills);

                        ctx.json(candidateOutput);

                    } catch (Exception e) {
                        e.printStackTrace();
                        ctx.status(500).result("Error fetching skill stats");
                    }
                }, () -> ctx.status(404).result("Candidate not found"));
    }


    // POST /candidates
    public void create(Context ctx) {
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);
        Candidate candidate = new Candidate(dto.getName(), dto.getPhone(), dto.getEducationBackground());
        candidateDAO.create(candidate);
        ctx.status(201).json(new CandidateDTO(candidate));
    }



    // PUT /candidates/{id}
    public void update(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);

        candidateDAO.findById(id).ifPresentOrElse(candidate -> {
            candidate.setName(dto.getName());
            candidate.setPhone(dto.getPhone());
            candidate.setEducationBackground(dto.getEducationBackground());
            candidateDAO.update(candidate);
            ctx.json(new CandidateDTO(candidate));
        }, () -> ctx.status(404).result("Candidate not found"));
    }



    // DELETE /candidates/{id}
    public void delete(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        boolean deleted = candidateDAO.delete(id);
        if (deleted) ctx.status(204);
        else ctx.status(404).result("Candidate not found");
    }



    // PUT /candidates/{candidateId}/skills/{skillId}
    public void addSkill(Context ctx) {
        Long candidateId = Long.parseLong(ctx.pathParam("candidateId"));
        Long skillId = Long.parseLong(ctx.pathParam("skillId"));

        var candidateOpt = candidateDAO.findById(candidateId);
        var skillOpt = skillDAO.findById(skillId);

        if (candidateOpt.isPresent() && skillOpt.isPresent()) {
            candidateDAO.addSkill(candidateOpt.get(), skillOpt.get());
            ctx.status(200).json(new CandidateDTO(candidateOpt.get()));
        } else {
            ctx.status(404).result("Candidate or Skill not found");
        }
    }

    public void getTopCandidateByPopularity(Context ctx) {
        try {
            List<Candidate> candidates = candidateDAO.findAll(); // get all candidates

            if (candidates.isEmpty()) {
                ctx.json(Map.of("message", "No candidates found"));
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            HttpClient client = HttpClient.newHttpClient();

            Candidate topCandidate = null;
            double highestAvg = -1;

            for (Candidate candidate : candidates) {
                Set<Skill> skills = candidate.getSkills();

                if (skills.isEmpty()) continue; // skip candidates with no skills

                // Build slugs for API
                String slugs = skills.stream()
                        .map(skill -> skill.getName().toLowerCase())
                        .collect(Collectors.joining(","));

                String urlString = "https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats?slugs=" + slugs;

                // HTTP GET
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(urlString))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                Map<String, Object> apiResponse = mapper.readValue(response.body(), Map.class);
                List<Map<String, Object>> apiData = (List<Map<String, Object>>) apiResponse.get("data");

                // Compute average popularity for this candidate
                double avgPopularity = skills.stream()
                        .mapToDouble(skill -> {
                            Optional<Map<String, Object>> match = apiData.stream()
                                    .filter(d -> d.get("slug").toString().equalsIgnoreCase(skill.getName()))
                                    .findFirst();

                            if (match.isPresent()) {
                                Object pop = match.get().get("popularityScore");
                                if (pop instanceof Number) return ((Number) pop).doubleValue();
                            }
                            return 0.0; // unknown skill treated as 0
                        })
                        .average()
                        .orElse(0.0);

                if (avgPopularity > highestAvg) {
                    highestAvg = avgPopularity;
                    topCandidate = candidate;
                }
            }

            if (topCandidate == null) {
                ctx.json(Map.of("message", "No candidates with skill data found"));
            } else {
                ctx.json(Map.of(
                        "candidateId", topCandidate.getId(),
                        "averagePopularityScore", highestAvg
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).result("Error computing top candidate");
        }
    }



}
