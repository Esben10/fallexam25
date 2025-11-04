package app.routes;

import app.controllers.CandidateController;
import static io.javalin.apibuilder.ApiBuilder.*;
import io.javalin.apibuilder.EndpointGroup;


public class CandidateRoutes {
    private final CandidateController controller;

    public CandidateRoutes(CandidateController controller) {
        this.controller = controller;
    }

    public EndpointGroup getCandidateRoutes() {
        return () -> {
            get("/", controller::getAll);
            get("/{id}", controller::getById);
            post("/", controller::create);
            put("/{id}", controller::update);
            delete("/{id}", controller::delete);
            put("/{candidateId}/skills/{skillId}", controller::addSkill);
        };
    }
}
