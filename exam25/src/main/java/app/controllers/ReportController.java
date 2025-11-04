package app.controllers;

import app.daos.SkillDAO;
import app.entities.Candidate;
import app.entities.Skill;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.http.Context;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import app.daos.CandidateDAO;

public class ReportController {

    private final CandidateDAO candidateDAO;
    private final SkillDAO skillDAO;

    public ReportController(CandidateDAO candidateDAO, SkillDAO skillDAO) {
        this.candidateDAO = candidateDAO;
        this.skillDAO = skillDAO;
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
