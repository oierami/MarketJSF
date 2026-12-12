package bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import domain.Sale;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("proba")
@ViewScoped
public class ProbaBean implements Serializable {
    private String testua = "";
    private List<Sale> eskaintzak = new ArrayList<>();

    public void bilatu() {
        eskaintzak = FacadeBean.getBusinessLogic().getDeskribapenakProba(testua);
    }

    public String ikusi(Sale e) {
        FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getFlash()
                    .put("hautatutakoSale", e);
        return "proba2";
    }

    public String getTestua() { return testua; }
    public void setTestua(String testua) { this.testua = testua; }
    public List<Sale> getEskaintzak() { return eskaintzak; }
    public void setEskaintzak(List<Sale> eskaintzak) { this.eskaintzak = eskaintzak; }
}