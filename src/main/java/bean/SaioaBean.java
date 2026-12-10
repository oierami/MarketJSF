package bean;

import java.io.Serializable;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/** Saioan logeatuta dagoen saltzailearen datuak gordetzen ditu. */
@Named("saioa")
@SessionScoped
public class SaioaBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String izena;

	public boolean isLogeatuta() {
		return email != null;
	}

	public void hasi(String email, String izena) {
		this.email = email;
		this.izena = izena;
	}

	public String itxi() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "index?faces-redirect=true";
	}

	/** <f:viewAction> bidez erabiltzen da: logeatu gabe badago, saioa hasteko orrira. */
	public String requireLogin() {
		return isLogeatuta() ? null : "saioaHasi?faces-redirect=true";
	}

	public String getEmail() { return email; }
	public String getIzena() { return izena; }
}