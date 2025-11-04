// Routes.java
package app.routes;

import io.javalin.apibuilder.EndpointGroup;
import app.controllers.CandidateController;
import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;
import app.routes.ReportRoutes;
public class Routes {

    private final CandidateRoutes candidateRoutes;
    private final ReportRoutes reportRoutes;

    public Routes(CandidateRoutes candidateRoutes, ReportRoutes reportRoutes) {
        this.candidateRoutes = candidateRoutes;
        this.reportRoutes = reportRoutes;
    }

    public EndpointGroup getApiRoutes() {
        return () -> {
            path("/reports", reportRoutes.getReportRoutes());
            path("/candidates", candidateRoutes.getCandidateRoutes());

        };
    }
}
