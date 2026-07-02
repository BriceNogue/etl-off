package org.sdv.etl;

import org.sdv.etl.etl.EtlManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;

import java.io.File;

/**
 * Point d'entrée de l'application ETL Open Food Facts.
 * <p>
 * Au démarrage, on lance automatiquement l'ingestion du fichier CSV puis expose l'API REST.
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    CommandLineRunner runEtl(EtlManager etlManager) {
        return args -> {
            File resource = new ClassPathResource("open-food-facts.csv").getFile();
            etlManager.executionEtl(resource.getAbsolutePath());
        };
    }
}
