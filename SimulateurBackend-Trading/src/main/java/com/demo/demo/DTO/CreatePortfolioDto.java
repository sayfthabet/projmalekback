package com.demo.demo.DTO;

import com.demo.demo.entities.typePortefeuille;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class CreatePortfolioDto {
    @NotNull(message = "Le solde est requis")
    @DecimalMin(value = "0.0", message = "Le solde doit être positif")
    private Long solde;

    @Min(value = 0, message = "Le risque doit être entre 0 et 100")
    @Max(value = 100, message = "Le risque doit être entre 0 et 100")
    private Float risque;

    @NotNull(message = "Le type de portefeuille est requis")
    private typePortefeuille typePortefeuille;

    @Size(max = 100, message = "Le nom du portefeuille ne doit pas dépasser 100 caractères")
    private String nomPortefeuille;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @Min(value = 0, message = "Le rendement cible doit être positif")
    private Float rendementCible;

    @Min(value = 0, message = "Le drawdown maximal doit être positif")
    private Float drawdownMaximal;

    // Pour les portefeuilles partagés
    private List<Long> idsUtilisateursInvites;
    private Boolean autoriserTradingMembres;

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

    public List<Long> getIdsUtilisateursInvites() {
        return idsUtilisateursInvites;
    }
    public void setIdsUtilisateursInvites(List<Long> idsUtilisateursInvites) {
        this.idsUtilisateursInvites = idsUtilisateursInvites;
    }

    public Boolean getAutoriserTradingMembres() {
        return autoriserTradingMembres;
    }
    public void setAutoriserTradingMembres(Boolean autoriserTradingMembres) {
        this.autoriserTradingMembres = autoriserTradingMembres;
    }
}
