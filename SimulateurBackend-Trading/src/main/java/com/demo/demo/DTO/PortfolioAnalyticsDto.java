package com.demo.demo.DTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PortfolioAnalyticsDto {
    private Integer idPortefeuille;
    private String nomPortefeuille;

    // Métriques de Performance
    private Float rendementTotal;
    private Float rendementAnnuel;
    private Float volatilite;
    private Float ratioSharpe;
    private Float drawdownMaximal;
    private Float drawdownActuel;

    // Métriques de Risque
    private String niveauRisque;
    private Float beta;
    private Float alpha;
    private Float valeurARisque;
    private Float perteAttendue;

    // Composition du Portefeuille
    private Map<String, Float> allocationActifs;
    private Map<String, Float> allocationSecteurs;
    private Integer nombreActifs;
    private Float risqueConcentration;

    // Données de Série Temporelle
    private List<PointValeurPortefeuille> historiqueValeurs;
    private List<PointRendementPortefeuille> historiqueRendements;

    // Données de Comparaison
    private Float rendementReference;
    private Float erreurSuivi;
    private Float ratioInformation;

    // Statistiques
    private Long totalTransactions;
    private Float tailleMoyenneTransaction;
    private Float tauxReussite;
    private Float gainMoyen;
    private Float perteMoyenne;

    // Horodatages
    private LocalDateTime derniereMiseAJour;
    private LocalDateTime dateAnalyse;

    // ===== Getters & Setters =====

    public Integer getIdPortefeuille() { return idPortefeuille; }
    public void setIdPortefeuille(Integer idPortefeuille) { this.idPortefeuille = idPortefeuille; }

    public String getNomPortefeuille() { return nomPortefeuille; }
    public void setNomPortefeuille(String nomPortefeuille) { this.nomPortefeuille = nomPortefeuille; }

    public Float getRendementTotal() { return rendementTotal; }
    public void setRendementTotal(Float rendementTotal) { this.rendementTotal = rendementTotal; }

    public Float getRendementAnnuel() { return rendementAnnuel; }
    public void setRendementAnnuel(Float rendementAnnuel) { this.rendementAnnuel = rendementAnnuel; }

    public Float getVolatilite() { return volatilite; }
    public void setVolatilite(Float volatilite) { this.volatilite = volatilite; }

    public Float getRatioSharpe() { return ratioSharpe; }
    public void setRatioSharpe(Float ratioSharpe) { this.ratioSharpe = ratioSharpe; }

    public Float getDrawdownMaximal() { return drawdownMaximal; }
    public void setDrawdownMaximal(Float drawdownMaximal) { this.drawdownMaximal = drawdownMaximal; }

    public Float getDrawdownActuel() { return drawdownActuel; }
    public void setDrawdownActuel(Float drawdownActuel) { this.drawdownActuel = drawdownActuel; }

    public String getNiveauRisque() { return niveauRisque; }
    public void setNiveauRisque(String niveauRisque) { this.niveauRisque = niveauRisque; }

    public Float getBeta() { return beta; }
    public void setBeta(Float beta) { this.beta = beta; }

    public Float getAlpha() { return alpha; }
    public void setAlpha(Float alpha) { this.alpha = alpha; }

    public Float getValeurARisque() { return valeurARisque; }
    public void setValeurARisque(Float valeurARisque) { this.valeurARisque = valeurARisque; }

    public Float getPerteAttendue() { return perteAttendue; }
    public void setPerteAttendue(Float perteAttendue) { this.perteAttendue = perteAttendue; }

    public Map<String, Float> getAllocationActifs() { return allocationActifs; }
    public void setAllocationActifs(Map<String, Float> allocationActifs) { this.allocationActifs = allocationActifs; }

    public Map<String, Float> getAllocationSecteurs() { return allocationSecteurs; }
    public void setAllocationSecteurs(Map<String, Float> allocationSecteurs) { this.allocationSecteurs = allocationSecteurs; }

    public Integer getNombreActifs() { return nombreActifs; }
    public void setNombreActifs(Integer nombreActifs) { this.nombreActifs = nombreActifs; }

    public Float getRisqueConcentration() { return risqueConcentration; }
    public void setRisqueConcentration(Float risqueConcentration) { this.risqueConcentration = risqueConcentration; }

    public List<PointValeurPortefeuille> getHistoriqueValeurs() { return historiqueValeurs; }
    public void setHistoriqueValeurs(List<PointValeurPortefeuille> historiqueValeurs) { this.historiqueValeurs = historiqueValeurs; }

    public List<PointRendementPortefeuille> getHistoriqueRendements() { return historiqueRendements; }
    public void setHistoriqueRendements(List<PointRendementPortefeuille> historiqueRendements) { this.historiqueRendements = historiqueRendements; }

    public Float getRendementReference() { return rendementReference; }
    public void setRendementReference(Float rendementReference) { this.rendementReference = rendementReference; }

    public Float getErreurSuivi() { return erreurSuivi; }
    public void setErreurSuivi(Float erreurSuivi) { this.erreurSuivi = erreurSuivi; }

    public Float getRatioInformation() { return ratioInformation; }
    public void setRatioInformation(Float ratioInformation) { this.ratioInformation = ratioInformation; }

    public Long getTotalTransactions() { return totalTransactions; }
    public void setTotalTransactions(Long totalTransactions) { this.totalTransactions = totalTransactions; }

    public Float getTailleMoyenneTransaction() { return tailleMoyenneTransaction; }
    public void setTailleMoyenneTransaction(Float tailleMoyenneTransaction) { this.tailleMoyenneTransaction = tailleMoyenneTransaction; }

    public Float getTauxReussite() { return tauxReussite; }
    public void setTauxReussite(Float tauxReussite) { this.tauxReussite = tauxReussite; }

    public Float getGainMoyen() { return gainMoyen; }
    public void setGainMoyen(Float gainMoyen) { this.gainMoyen = gainMoyen; }

    public Float getPerteMoyenne() { return perteMoyenne; }
    public void setPerteMoyenne(Float perteMoyenne) { this.perteMoyenne = perteMoyenne; }

    public LocalDateTime getDerniereMiseAJour() { return derniereMiseAJour; }
    public void setDerniereMiseAJour(LocalDateTime derniereMiseAJour) { this.derniereMiseAJour = derniereMiseAJour; }

    public LocalDateTime getDateAnalyse() { return dateAnalyse; }
    public void setDateAnalyse(LocalDateTime dateAnalyse) { this.dateAnalyse = dateAnalyse; }
}

// ===== Classes secondaires =====

class PointValeurPortefeuille {
    private LocalDateTime date;
    private Float valeur;

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public Float getValeur() { return valeur; }
    public void setValeur(Float valeur) { this.valeur = valeur; }
}

class PointRendementPortefeuille {
    private LocalDateTime date;
    private Float valeurRendement;

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public Float getValeurRendement() { return valeurRendement; }
    public void setValeurRendement(Float valeurRendement) { this.valeurRendement = valeurRendement; }
}
