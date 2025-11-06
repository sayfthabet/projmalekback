package com.demo.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioMemberDto {
    private Long idUtilisateur;
    private String nomUtilisateur;
    private String prenom;
    private String nom;
    private String email;
    private String role; // PROPRIETAIRE, ADMIN, MEMBRE, VISUALISEUR
    private LocalDateTime dateAdhesion;
    private Boolean peutTrader;
    private Boolean peutInviter;
    private Float pourcentageContribution;

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDateTime dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public Boolean getPeutTrader() {
        return peutTrader;
    }

    public void setPeutTrader(Boolean peutTrader) {
        this.peutTrader = peutTrader;
    }

    public Boolean getPeutInviter() {
        return peutInviter;
    }

    public void setPeutInviter(Boolean peutInviter) {
        this.peutInviter = peutInviter;
    }

    public Float getPourcentageContribution() {
        return pourcentageContribution;
    }

    public void setPourcentageContribution(Float pourcentageContribution) {
        this.pourcentageContribution = pourcentageContribution;
    }
}
