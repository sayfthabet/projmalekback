package com.demo.demo.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InviteUserDto {
    @NotNull(message = "L'ID du portefeuille est requis")
    private Integer idPortefeuille;
    
    @Email(message = "Un email valide est requis")
    @NotNull(message = "L'email est requis")
    private String email;
    
    private String role; // ADMIN, MEMBRE, VISUALISEUR
    private Boolean peutTrader;
    private Boolean peutInviter;
    private String message;

    public Integer getIdPortefeuille() {
        return idPortefeuille;
    }

    public void setIdPortefeuille(Integer idPortefeuille) {
        this.idPortefeuille = idPortefeuille;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
