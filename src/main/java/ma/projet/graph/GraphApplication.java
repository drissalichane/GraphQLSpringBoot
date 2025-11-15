package ma.projet.graph;

import ma.projet.graph.entities.Compte;
import ma.projet.graph.entities.Transaction;
import ma.projet.graph.entities.TypeCompte;
import ma.projet.graph.entities.TypeTransaction;
import ma.projet.graph.repositories.CompteRepository;
import ma.projet.graph.repositories.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;

@SpringBootApplication
public class GraphApplication {

    public static void main(String[] args) {
        SpringApplication.run(GraphApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CompteRepository compteRepository, TransactionRepository transactionRepository) {
        return args -> {
            Compte c1 = compteRepository.save(new Compte(null, 9000.0, new Date(), TypeCompte.COURANT, null));
            Compte c2 = compteRepository.save(new Compte(null, 6000.0, new Date(), TypeCompte.EPARGNE, null));
            Compte c3 = compteRepository.save(new Compte(null, 2300.0, new Date(), TypeCompte.COURANT, null));
            Compte c4 = compteRepository.save(new Compte(null, 4500.0, new Date(), TypeCompte.EPARGNE, null));

            transactionRepository.save(new Transaction(null, 1500.0, new Date(), TypeTransaction.DEPOT, c1));
            transactionRepository.save(new Transaction(null, 500.0, new Date(), TypeTransaction.RETRAIT, c1));
            transactionRepository.save(new Transaction(null, 2000.0, new Date(), TypeTransaction.DEPOT, c2));
            transactionRepository.save(new Transaction(null, 800.0, new Date(), TypeTransaction.RETRAIT, c3));

            System.out.println("Data loaded: " + compteRepository.count() + " comptes, " + transactionRepository.count() + " transactions");
        };
    }

}
