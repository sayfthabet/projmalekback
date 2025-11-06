package com.demo.demo.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransferDto {
    @NotNull(message = "L'ID du portefeuille source est requis")
    private Integer idPortefeuilleSource;
    
    @NotNull(message = "L'ID du portefeuille destination est requis")
    private Integer idPortefeuilleDestination;
    
    @NotNull(message = "Le montant est requis")
    @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0")
    private Long montant;
    
    private String description;
    private String typeTransfert; // INTERNE, EXTERNE, SIMULATION

    public Integer getIdPortefeuilleSource() {
        return idPortefeuilleSource;
    }

    public void setIdPortefeuilleSource(Integer idPortefeuilleSource) {
        this.idPortefeuilleSource = idPortefeuilleSource;
    }

    public Integer getIdPortefeuilleDestination() {
        return idPortefeuilleDestination;
    }

    public void setIdPortefeuilleDestination(Integer idPortefeuilleDestination) {
        this.idPortefeuilleDestination = idPortefeuilleDestination;
    }

    public Long getMontant() {
        return montant;
    }

    public void setMontant(Long montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTypeTransfert() {
        return typeTransfert;
    }

    public void setTypeTransfert(String typeTransfert) {
        this.typeTransfert = typeTransfert;
    }
}
