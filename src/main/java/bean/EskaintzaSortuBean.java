package bean;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import businessLogic.BLFacade;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;

@Named("eskaintzaSortu")
@RequestScoped
public class EskaintzaSortuBean implements Serializable {
    private String izenburua;
    private String deskribapena;
    private float prezioa;
    private int egoera;
    private String kategoria;
    private Date argitaratzeData;
    private transient Part fitxategia;

    @Inject
    private SaioaBean saioa;

    public String sortu() {
        File argazkia = null;
        try {
            
            if (fitxategia != null && fitxategia.getSize() > 0) {
                String izena = Paths.get(fitxategia.getSubmittedFileName()).getFileName().toString();
                argazkia = new File(System.getProperty("java.io.tmpdir"), izena);
                try (InputStream is = fitxategia.getInputStream()) {
                    Files.copy(is, argazkia.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }

            BLFacade fatxada = FacadeBean.getBusinessLogic();
            fatxada.createSale(izenburua, deskribapena, egoera, prezioa,
                    argitaratzeData, saioa.getEmail(), argazkia);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza sortuta", null));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: " + e.getMessage(), null));
        } finally {
            if (argazkia != null) argazkia.delete();
        }
        return null;
    }

    public String getIzenburua() { return izenburua; }
    public void setIzenburua(String izenburua) { this.izenburua = izenburua; }
    public String getDeskribapena() { return deskribapena; }
    public void setDeskribapena(String deskribapena) { this.deskribapena = deskribapena; }
    public float getPrezioa() { return prezioa; }
    public void setPrezioa(float prezioa) { this.prezioa = prezioa; }
    public int getEgoera() { return egoera; }
    public void setEgoera(int egoera) { this.egoera = egoera; }
    public Date getArgitaratzeData() { return argitaratzeData; }
    public void setArgitaratzeData(Date argitaratzeData) { this.argitaratzeData = argitaratzeData; }
    public Part getFitxategia() { return fitxategia; }
    public void setFitxategia(Part fitxategia) { this.fitxategia = fitxategia; }
}