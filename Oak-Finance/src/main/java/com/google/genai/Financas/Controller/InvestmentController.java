package com.google.genai.Financas.Controller;

import com.google.genai.Financas.Modelos.Investment;
import com.google.genai.Financas.TestandoAPIInvestimentos.BrapiClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/investimentos")
public class InvestmentController {

    private final BrapiClient brapiClient = new BrapiClient();

    @GetMapping("/nacional/{perfil}")
    public ResponseEntity<List<Investment>> getInvestimentosNacional(@PathVariable String perfil) {
        List<Investment> investments = brapiClient.getNationalStocks();
        
        // Filtra os investimentos com base no perfil
        List<Investment> filtered = filterByProfile(investments, perfil);
        
        return ResponseEntity.ok(filtered);
    }

    @GetMapping("/internacional/{perfil}")
    public ResponseEntity<List<Investment>> getInvestimentosInternacional(@PathVariable String perfil) {
        List<Investment> investments = brapiClient.getInternationalStocks();
        
        // Filtra os investimentos com base no perfil
        List<Investment> filtered = filterByProfile(investments, perfil);
        
        return ResponseEntity.ok(filtered);
    }

    private List<Investment> filterByProfile(List<Investment> investments, String perfil) {
        double maxRisk;
        double minRisk;

        if ("conservador".equalsIgnoreCase(perfil)) {
            minRisk = 0.0;
            maxRisk = 0.49;
        } else if ("intermediario".equalsIgnoreCase(perfil) || "intermediários".equalsIgnoreCase(perfil)) {
            minRisk = 0.50;
            maxRisk = 0.99;
        } else if ("experiente".equalsIgnoreCase(perfil)) {
            minRisk = 1.00;
            maxRisk = Double.MAX_VALUE;
        } else {
            maxRisk = Double.MAX_VALUE;
            minRisk = 0.0;
        }

        return investments.stream()
                .filter(investment ->
                    investment.risk() >= minRisk &&
                    investment.risk() <= maxRisk &&
                    investment.price() >= 1.00)
                .sorted(java.util.Comparator.comparingDouble(Investment::risk))
                .limit(3)
                .collect(java.util.stream.Collectors.toList());
    }
}