package bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("testBean")
@RequestScoped
public class TestBean {
    public void probar() {
        boolean ok = FacadeBean.getBusinessLogic() != null;
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(ok ? "Lógica de negocio OK" : "Lógica de negocio NULL"));
    }
}