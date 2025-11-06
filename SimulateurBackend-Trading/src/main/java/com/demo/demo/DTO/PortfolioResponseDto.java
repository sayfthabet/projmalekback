package com.demo.demo.DTO;

import com.demo.demo.entities.typePortefeuille;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioResponseDto {
    private Integer id;
    private Long solde;
    private Float risque;
    private Float valeurNette;
    private typePortefeuille typePortefeuille;
    private String nomPortefeuille;
    private String description;
    private Float rendementCible;
    private Float drawdownMaximal;
    private Boolean estActif;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;

    // Métriques de performance
    private Float rendementTotal;
    private Float rendementAnnuel;
    private Float volatilite;
    private Float ratioSharpe;
    private Float drawdownMaximalReel;

    // Informations utilisateur
    private Long idProprietaire;
    private String nomProprietaire;
    private List<PortfolioMemberDto> membres;

    // Statistiques
    private Long totalTransactions;
    private Float tailleMoyenneTransaction;
    private String niveauRisque; // Faible, Moyen, Élevé

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getSolde() {
        return solde;
    }

    public void setSolde(Long solde) {
        this.solde = solde;
    }

    public Float getRisque() {
        return risque;
    }

    public void setRisque(Float risque) {
        this.risque = risque;
    }

    public Float getValeurNette() {
        return valeurNette;
    }

    public void setValeurNette(Float valeurNette) {
        this.valeurNette = valeurNette;
    }

    public typePortefeuille getTypePortefeuille() {
        return typePortefeuille;
    }

    public void setTypePortefeuille(typePortefeuille typePortefeuille) {
        this.typePortefeuille = typePortefeuille;
    }

    public String getNomPortefeuille() {
        return nomPortefeuille;
    }

    public void setNomPortefeuille(String nomPortefeuille) {
        this.nomPortefeuille = nomPortefeuille;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Float getRendementCible() {
        return rendementCible;
    }

    public void setRendementCible(Float rendementCible) {
        this.rendementCible = rendementCible;
    }

    public Float getDrawdownMaximal() {
        return drawdownMaximal;
    }

    public void setDrawdownMaximal(Float drawdownMaximal) {
        this.drawdownMaximal = drawdownMaximal;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public Float getRendementTotal() {
        return rendementTotal;
    }

    public void setRendementTotal(Float rendementTotal) {
        this.rendementTotal = rendementTotal;
    }

    public Float getRendementAnnuel() {
        return rendementAnnuel;
    }

    public void setRendementAnnuel(Float rendementAnnuel) {
        this.rendementAnnuel = rendementAnnuel;
    }

    public Float getVolatilite() {
        return volatilite;
    }

    public void setVolatilite(Float volatilite) {
        this.volatilite = volatilite;
    }

    public Float getRatioSharpe() {
        return ratioSharpe;
    }

    public void setRatioSharpe(Float ratioSharpe) {
        this.ratioSharpe = ratioSharpe;
    }

    public Float getDrawdownMaximalReel() {
        return drawdownMaximalReel;
    }

    public void setDrawdownMaximalReel(Float drawdownMaximalReel) {
        this.drawdownMaximalReel = drawdownMaximalReel;
    }

    public Long getIdProprietaire() {
        return idProprietaire;
    }

    public void setIdProprietaire(Long idProprietaire) {
        this.idProprietaire = idProprietaire;
    }

    public String getNomProprietaire() {
        return nomProprietaire;
    }

    public void setNomProprietaire(String nomProprietaire) {
        this.nomProprietaire = nomProprietaire;
    }

    public List<PortfolioMemberDto> getMembres() {
        return membres;
    }

    public void setMembres(List<PortfolioMemberDto> membres) {
        this.membres = membres;
    }

    public Long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(Long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public Float getTailleMoyenneTransaction() {
        return tailleMoyenneTransaction;
    }

    public void setTailleMoyenneTransaction(Float tailleMoyenneTransaction) {
        this.tailleMoyenneTransaction = tailleMoyenneTransaction;
    }

    public String getNiveauRisque() {
        return niveauRisque;
    }

    public void setNiveauRisque(String niveauRisque) {
        this.niveauRisque = niveauRisque;
    }
}
