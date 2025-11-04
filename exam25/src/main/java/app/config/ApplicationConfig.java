package app.config;

import app.populator.Populator;
import app.routes.ReportRoutes;
import app.routes.Routes;
import app.routes.CandidateRoutes;
import app.controllers.ExceptionController;
import app.security.controllers.AccessController;
import app.security.controllers.SecurityController;
import app.security.enums.Role;
import app.exceptions.ApiException;
import app.security.routes.SecurityRoutes;
import app.utils.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static io.javalin.apibuilder.ApiBuilder.path;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class ApplicationConfig {

    private static Routes routes;
    private static ObjectMapper jsonMapper = new Utils().getObjectMapper();
    private static SecurityController securityController = SecurityController.getInstance();
    private static AccessController accessController = new AccessController();
    private static Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);
    private static ExceptionController exceptionController = new ExceptionController();

    public static void configuration(JavalinConfig config, EntityManager em) {
        config.showJavalinBanner = false;
        config.bundledPlugins.enableRouteOverview("/routes", Role.ANYONE);
        config.router.contextPath = "/api"; // base path for all endpoints

        // Initialize CandidateRoutes with controller
        CandidateRoutes candidateRoutes = new CandidateRoutes(
                new app.controllers.CandidateController(
                        new app.daos.CandidateDAO(em),
                        new app.daos.SkillDAO(em)
                )
        );

        ReportRoutes reportRoutes = new ReportRoutes(
                new app.controllers.ReportController(
                        new app.daos.CandidateDAO(em),
                        new app.daos.SkillDAO(em)
                )
        );

        // Register API routes
        config.router.apiBuilder(() -> {
            path("candidates", candidateRoutes.getCandidateRoutes());
            path("reports", reportRoutes.getReportRoutes());
        });

        // Register security routes
        config.router.apiBuilder(SecurityRoutes.getSecuredRoutes());
        config.router.apiBuilder(SecurityRoutes.getSecurityRoutes());
    }

    // Start Javalin server
    public static Javalin startServer(int port) {

        // Get Hibernate EMF and EntityManager
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        EntityManager em = emf.createEntityManager();

        // Populate database if needed
        Populator.populate(emf);

        // Create Javalin server with routes configuration
        Javalin app = Javalin.create(cfg -> configuration(cfg, em));

        // Security and exception handlers
        app.beforeMatched(accessController::accessHandler);
        app.exception(ApiException.class, exceptionController::apiExceptionHandler);
        app.exception(Exception.class, exceptionController::generalExceptionHandler);
        app.exception(Exception.class, ApplicationConfig::generalExceptionHandler);
        app.exception(ApiException.class, ApplicationConfig::apiExceptionHandler);

        app.start(port);
        return app;
    }

    public static void stopServer(Javalin app) {
        app.stop();
    }

    private static void generalExceptionHandler(Exception e, Context ctx) {
        logger.error("An unhandled exception occurred", e);
        ctx.json(Utils.convertToJsonMessage(ctx, "error", e.getMessage()));
    }

    public static void apiExceptionHandler(ApiException e, Context ctx) {
        ctx.status(e.getStatusCode());
        logger.warn("An API exception occurred: Code: {}, Message: {}", e.getStatusCode(), e.getMessage());
        ctx.json(Utils.convertToJsonMessage(ctx, "warning", e.getMessage()));
    }
}
