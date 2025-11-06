package com.demo.demo.DTO;

import com.demo.demo.entities.typePortefeuille;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PortfolioDto {
    private Integer id;

    @NotNull(message = "Le solde est requis")
    @DecimalMin(value = "0.0", message = "Le solde doit être positif")
    private Long solde;

    @Min(value = 0, message = "Le risque doit être entre 0 et 100")
    @Max(value = 100, message = "Le risque doit être entre 0 et 100")
    private Float risque;

    @DecimalMin(value = "0.0", message = "La valeur nette doit être positive")
    private Float valeurNette;

    @NotNull(message = "Le type de portefeuille est requis")
    private typePortefeuille typePortefeuille;

    private Long userId;
    private String nomPortefeuille;
    private String description;
    private Float rendementCible;
    private Float drawdownMaximal;
    private Boolean estActif;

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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
}
