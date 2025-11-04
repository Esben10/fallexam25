package app;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.populator.Populator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class Main {

    public static void main(String[] args) {
        int port = 7777;
        ApplicationConfig.startServer(port);

        System.out.println("Server started on port " + port);
    }
}


