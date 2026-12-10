package bean;

import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("saioaHasi")
@RequestScoped
public class SaioaHasiBean {
	private String email;
	private String pasahitza;

	@Inject
	private SaioaBean saioa;

	public String hasi() {
		Seller s = FacadeBean.getBusinessLogic().login(email, pasahitza);
		if (s == null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email edo pasahitz okerra", null));
			return null;
		}
		saioa.hasi(s.getEmail(), s.getName());
		return "index?faces-redirect=true";
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
}