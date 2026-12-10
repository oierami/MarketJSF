package bean;

import domain.Seller;
import exceptions.ParamNullException;
import exceptions.UserAlreadyExistException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("erregistratu")
@RequestScoped
public class ErregistratuBean {
	private String email;
	private String izena;
	private String pasahitza;
	private String pasahitza2;

	@Inject
	private SaioaBean saioa;

	public String erregistratu() {
		if (pasahitza == null || !pasahitza.equals(pasahitza2)) {
			errorea("Pasahitzak ez datoz bat");
			return null;
		}
		try {
			Seller s = FacadeBean.getBusinessLogic().registerSeller(email, izena, pasahitza);
			saioa.hasi(s.getEmail(), s.getName()); // erregistratu eta saioa hasi
			return "index?faces-redirect=true";
		} catch (UserAlreadyExistException | ParamNullException e) {
			errorea(e.getMessage());
			return null;
		}
	}

	private void errorea(String mezua) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_ERROR, mezua, null));
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getIzena() { return izena; }
	public void setIzena(String izena) { this.izena = izena; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
	public String getPasahitza2() { return pasahitza2; }
	public void setPasahitza2(String pasahitza2) { this.pasahitza2 = pasahitza2; }
}