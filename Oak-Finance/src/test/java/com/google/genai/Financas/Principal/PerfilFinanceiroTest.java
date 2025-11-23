package com.google.genai.Financas.Principal;

import com.google.genai.Financas.Modelos.Investment;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PerfilFinanceiroTest {

    @Test
    public void testFiltrarInvestimentosConservador() {
        PerfilFinanceiro perfil = new PerfilFinanceiro();
        
        // Create test investments
        List<Investment> investments = new ArrayList<>();
        investments.add(new Investment("A", "Stock A", 10.0, 0.25, 9.8, 10.5)); // Should be included (risk 0.25)
        investments.add(new Investment("B", "Stock B", 15.0, 0.75, 14.5, 15.2)); // Should be excluded (risk 0.75)
        investments.add(new Investment("C", "Stock C", 20.0, 0.45, 19.8, 20.5)); // Should be included (risk 0.45)
        investments.add(new Investment("D", "Stock D", 0.5, 0.30, 0.4, 0.6)); // Should be excluded (price < 1.00)
        
        List<Investment> result = perfil.filtrarInvestimentos(investments, "Conservador");
        
        assertEquals(2, result.size());
        
        // Check if they are sorted by risk
        assertTrue(result.get(0).risk() <= result.get(1).risk());
        
        // Check if they match expected risks
        assertEquals(0.25, result.get(0).risk(), 0.01);
        assertEquals(0.45, result.get(1).risk(), 0.01);
    }

    @Test
    public void testFiltrarInvestimentosIntermediario() {
        PerfilFinanceiro perfil = new PerfilFinanceiro();
        
        // Create test investments
        List<Investment> investments = new ArrayList<>();
        investments.add(new Investment("A", "Stock A", 10.0, 0.25, 9.8, 10.5)); // Should be excluded (risk 0.25)
        investments.add(new Investment("B", "Stock B", 15.0, 0.75, 14.5, 15.2)); // Should be included (risk 0.75)
        investments.add(new Investment("C", "Stock C", 20.0, 0.45, 19.8, 20.5)); // Should be excluded (risk 0.45)
        investments.add(new Investment("D", "Stock D", 25.0, 0.95, 24.8, 25.5)); // Should be included (risk 0.95)
        investments.add(new Investment("E", "Stock E", 30.0, 1.20, 29.8, 30.5)); // Should be excluded (risk 1.20)
        
        List<Investment> result = perfil.filtrarInvestimentos(investments, "Intermediário");
        
        assertEquals(2, result.size());
        
        // Check if they are sorted by risk
        assertTrue(result.get(0).risk() <= result.get(1).risk());
        
        // Check if they match expected risks
        assertEquals(0.75, result.get(0).risk(), 0.01);
        assertEquals(0.95, result.get(1).risk(), 0.01);
    }
}