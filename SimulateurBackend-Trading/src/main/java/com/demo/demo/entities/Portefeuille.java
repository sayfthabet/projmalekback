package com.demo.demo.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name="Portefeuille")
@EntityListeners(AuditingEntityListener.class)
public class Portefeuille {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private Long solde;
    private Float risque;
    private Float valeurNette;

    @Enumerated(EnumType.STRING)
    private typePortefeuille typePortefeuille;


    private String nomPortefeuille;
    private String description;
    private Float rendementCible;
    private Float drawdownMaximal;
    private Boolean estActif = true;

    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Champs de suivi de performance
    private Float rendementTotal = 0.0f;
    private Float rendementAnnuel = 0.0f;
    private Float volatilite = 0.0f;
    private Float ratioSharpe = 0.0f;
    private Float drawdownMaximalReel = 0.0f;

    @OneToOne(mappedBy = "portefeuilleIndividuel", cascade = CascadeType.ALL)
    private UserEntity userIndividuel;

    @ManyToMany(mappedBy = "portefeuillesPartages")
    private Set<UserEntity> usersPartages = new HashSet<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public UserEntity getUserIndividuel() {
        return userIndividuel;
    }

    public void setUserIndividuel(UserEntity userIndividuel) {
        this.userIndividuel = userIndividuel;
    }

    public Set<UserEntity> getUsersPartages() {
        return usersPartages;
    }

    public void setUsersPartages(Set<UserEntity> usersPartages) {
        this.usersPartages = usersPartages;
    }
}
