package dat;

import app.config.HibernateConfig;
import app.populator.Populator;
import app.controllers.CandidateController;
import app.controllers.ReportController;
import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static io.javalin.http.HttpStatus.CREATED;
import static io.javalin.http.HttpStatus.OK;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EndpointTest {

    private Javalin app;
    private CandidateController candidateController;
    private ReportController reportController;

    @BeforeAll
    public void setup() {
        // Initialize Hibernate
        var emf = HibernateConfig.getEntityManagerFactory();
        var em = emf.createEntityManager();

        // Populate DB
        Populator.populate(emf);

        // Instantiate DAOs with EntityManager
        CandidateDAO candidateDAO = new CandidateDAO(em);
        SkillDAO skillDAO = new SkillDAO(em); // Make sure your SkillDAO has a constructor with EntityManager

        // Instantiate controllers
        candidateController = new CandidateController(candidateDAO, skillDAO);
        reportController = new ReportController(candidateDAO, skillDAO); // if ReportController needs DAOs

        // Start Javalin
        app = Javalin.create();
        app.get("/candidates", candidateController::getAll);
        app.get("/candidates/{id}", candidateController::getById);
        app.post("/candidates", candidateController::create);
        app.put("/candidates/{id}", candidateController::update);
        app.delete("/candidates/{id}", candidateController::delete);
        app.put("/candidates/{candidateId}/skills/{skillId}", candidateController::addSkill);

        app.get("/reports/candidates/top-by-popularity", candidateController::getTopCandidateByPopularity);

        app.start(7001);

        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 7001;
    }


    @AfterAll
    public void tearDown() {
        app.stop();
    }


    @Test
    @DisplayName("Create new candidate")
    void testCreateCandidate() {
        String json = """
        {
            "name": "Esben",
            "phone": "12345678",
            "educationBackground": "AP Graduate in Computer Science"
        }
        """;

        given()
                .contentType("application/json")
                .body(json)
                .when()
                .post("/candidates")
                .then()
                .statusCode(CREATED.getCode())
                .body("name", equalTo("Esben"))
                .body("phone", equalTo("12345678"));
    }

    @Test
    @DisplayName("Get all candidates")
    void testGetAllCandidates() {
        given()
                .when()
                .get("/candidates")
                .then()
                .statusCode(OK.getCode())
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @DisplayName("Get candidate by ID")
    void testGetCandidateById() {
        given()
                .pathParam("id", 1)
                .when()
                .get("/candidates/{id}")
                .then()
                .statusCode(OK.getCode())
                .body("id", equalTo(1))
                .body("name", notNullValue());
    }

    @Test
    @DisplayName("Update candidate info")
    void testUpdateCandidate() {
        String json = """
        {
            "name": "Esben Updated",
            "phone": "87654321",
            "educationBackground": "Bachelor in Software Engineering"
        }
        """;

        given()
                .pathParam("id", 1)
                .contentType("application/json")
                .body(json)
                .when()
                .put("/candidates/{id}")
                .then()
                .statusCode(OK.getCode())
                .body("name", equalTo("Esben Updated"));
    }

    @Test
    @DisplayName("Delete candidate")
    void testDeleteCandidate() {
        given()
                .pathParam("id", 2)
                .when()
                .delete("/candidates/{id}")
                .then()
                .statusCode(204);
    }




    @Test
    @DisplayName("Candidate includes enriched skill data")
    void testGetCandidateWithEnrichedSkills() {
        given()
                .pathParam("id", 1)
                .when()
                .get("/candidates/{id}")
                .then()
                .statusCode(OK.getCode())
                .body("skills.size()", greaterThan(0))
                .body("skills[0].name", notNullValue());
    }

    @Test
    @DisplayName("Get candidate with highest avg popularity")
    void testTopCandidateByPopularity() {
        given()
                .when()
                .get("/reports/candidates/top-by-popularity")
                .then()
                .statusCode(OK.getCode())
                .body("averagePopularityScore", greaterThan(0.0F));
    }
}
