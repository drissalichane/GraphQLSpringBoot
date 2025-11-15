package ma.projet.graph.controllers;

import lombok.AllArgsConstructor;
import ma.projet.graph.entities.Compte;
import ma.projet.graph.entities.Transaction;
import ma.projet.graph.entities.TypeTransaction;
import ma.projet.graph.repositories.CompteRepository;
import ma.projet.graph.repositories.TransactionRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private CompteRepository compteRepository;
    private TransactionRepository transactionRepository;

    @QueryMapping
    public List<Compte> allComptes(){
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id){
        Compte compte = compteRepository.findById(id).orElse(null);
        if(compte == null) throw new RuntimeException(String.format("Compte %s not found", id));
        else return compte;
    }

    @MutationMapping
    public Compte saveCompte(@Argument Compte compte){
        return compteRepository.save(compte);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;

        return Map.of(
            "count", count,
            "sum", sum,
            "average", average
        );
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public List<Transaction> transactionsByCompte(@Argument Long compteId) {
        return transactionRepository.findByCompteId(compteId);
    }

    @MutationMapping
    public Transaction addTransaction(@Argument TransactionInput transaction) {
        Compte compte = compteRepository.findById(transaction.compteId())
            .orElseThrow(() -> new RuntimeException("Compte not found"));
        
        Transaction newTransaction = new Transaction();
        newTransaction.setMontant(transaction.montant());
        newTransaction.setDate(transaction.date());
        newTransaction.setType(transaction.type());
        newTransaction.setCompte(compte);
        
        return transactionRepository.save(newTransaction);
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of("count", count, "sumDepots", sumDepots, "sumRetraits", sumRetraits);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        return transactionRepository.findByCompteId(id);
    }

    record TransactionInput(double montant, java.util.Date date, TypeTransaction type, Long compteId) {}
}
