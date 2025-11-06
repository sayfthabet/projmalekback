package com.demo.demo.serviceimplement;

import com.demo.demo.DTO.ChatbotRequest;
import com.demo.demo.DTO.ChatbotResponse;
import com.demo.demo.entities.Portefeuille;
import com.demo.demo.repository.PortefeuilleRepository;
import com.theokanning.openai.completion.CompletionRequest;
import com.theokanning.openai.service.OpenAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChatbotService {
    
    @Autowired
    private PortefeuilleRepository portfolioRepository;
    
    @Value("${openai.api.key:}")
    private String openaiApiKey;
    
    private OpenAiService openAiService;
    
    private void initOpenAIService() {
        // Utiliser UNIQUEMENT la clé depuis application.properties (ignorer les variables d'environnement)
        String apiKey = openaiApiKey;
        
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("❌ ERREUR: La clé API OpenAI n'est pas configurée dans application.properties!");
            throw new RuntimeException("Clé API OpenAI manquante");
        } else {
            System.out.println("✅ Clé API OpenAI chargée depuis application.properties: " + apiKey.substring(0, Math.min(20, apiKey.length())) + "...");
        }
        
        this.openAiService = new OpenAiService(apiKey);
    }
    
    public ChatbotResponse getInvestmentAdvice(ChatbotRequest request) {
        // Initialiser le service OpenAI si nécessaire
        if (openAiService == null) {
            initOpenAIService();
        }
        
        System.out.println("🤖 Utilisation de OpenAI API pour générer des conseils d'investissement");
        
        String message = request.getMessage();
        Integer portfolioId = request.getPortfolioId();
        
        // Récupérer les données du portefeuille si fourni
        String portfolioContext = "";
        if (portfolioId != null) {
            Optional<Portefeuille> portfolioOpt = portfolioRepository.findById(portfolioId);
            if (portfolioOpt.isPresent()) {
                Portefeuille portfolio = portfolioOpt.get();
                portfolioContext = String.format(
                    "Portefeuille: %s, Solde: %d, Risque: %.2f%%, Rendement: %.2f%%",
                    portfolio.getNomPortefeuille(),
                    portfolio.getSolde(),
                    portfolio.getRisque(),
                    portfolio.getRendementTotal()
                );
            }
        }
        
        // Construire le prompt complet
        String systemPrompt = "Tu es un conseiller financier IA expert en investissement. " +
                "Réponds en français de manière professionnelle et détaillée. " +
                "Fournis des conseils personnalisés basés sur les informations fournies. " +
                "Sois précis, encourageant et responsable.";
        
        String fullPrompt = systemPrompt + "\n\nQuestion de l'utilisateur: " + message;
        if (portfolioContext != null && !portfolioContext.isEmpty()) {
            fullPrompt += "\n\nContexte du portefeuille:\n" + portfolioContext;
        }
        
        // Appeler OpenAI API
        String advice;
        String riskLevel;
        String recommendation;
        Double confidence;
        
        try {
            advice = callOpenAIAPI(fullPrompt);
            
            // Analyse des métadonnées basées sur la réponse d'OpenAI
            riskLevel = extractRiskLevelFromResponse(advice);
            recommendation = extractRecommendationFromResponse(advice);
            confidence = 0.85; // Confiance élevée avec OpenAI
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'appel à OpenAI API: " + e.getMessage());
            e.printStackTrace();
            
            // En cas d'erreur, retourner un message d'erreur
            advice = "Désolé, je rencontre un problème technique. Veuillez réessayer dans quelques instants.";
            riskLevel = "INCONNU";
            recommendation = "CONSERVER";
            confidence = 0.0;
        }
        
        return ChatbotResponse.builder()
            .message(advice)
            .advice(advice)
            .riskLevel(riskLevel)
            .recommendation(recommendation)
            .confidence(confidence)
            .build();
    }
    
    // Méthodes helper pour extraire les métadonnées de la réponse OpenAI
    private String extractRiskLevelFromResponse(String response) {
        String lowerResponse = response.toLowerCase();
        if (lowerResponse.contains("faible") || lowerResponse.contains("conservateur") || lowerResponse.contains("défensif")) {
            return "FAIBLE";
        }
        if (lowerResponse.contains("élevé") || lowerResponse.contains("agressif") || lowerResponse.contains("risqué")) {
            return "ELEVE";
        }
        return "MOYEN";
    }
    
    private String extractRecommendationFromResponse(String response) {
        String lowerResponse = response.toLowerCase();
        if (lowerResponse.contains("acheter") || lowerResponse.contains("investir") || lowerResponse.contains("considérer l'achat")) {
            return "ACHETER";
        }
        if (lowerResponse.contains("vendre") || lowerResponse.contains("liquider") || lowerResponse.contains("considérer la vente")) {
            return "VENDRE";
        }
        return "CONSERVER";
    }
    
    // Méthode pour appeler OpenAI API
    private String callOpenAIAPI(String prompt) {
        try {
            CompletionRequest completionRequest = CompletionRequest.builder()
                    .model("gpt-3.5-turbo-instruct")
                    .prompt(prompt)
                    .maxTokens(1024)
                    .temperature(0.7)
                    .build();

            return openAiService.createCompletion(completionRequest)
                    .getChoices()
                    .get(0)
                    .getText();
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'appel à OpenAI API: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'appel à OpenAI API", e);
        }
    }
}

