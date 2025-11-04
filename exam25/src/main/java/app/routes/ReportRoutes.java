package app.routes;

import app.controllers.ReportController;
import static io.javalin.apibuilder.ApiBuilder.*;
import io.javalin.apibuilder.EndpointGroup;

public class ReportRoutes {

    ReportController controller;
    public ReportRoutes(ReportController controller) {
        this.controller = controller;

    }

    public EndpointGroup getReportRoutes() {
        return () -> {
            get("/candidates/top-by-popularity",  controller::getTopCandidateByPopularity);
        };
    }
}
