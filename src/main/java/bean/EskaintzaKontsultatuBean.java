package bean;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
import domain.Sale;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("eskaintzaKontsultatu")
@ViewScoped
public class EskaintzaKontsultatuBean implements Serializable {
    private String testua = "";
    private List<Sale> eskaintzak = new ArrayList<>();
    private Sale hautatutakoa;
    private String argazkia;

    public void bilatu() {
        eskaintzak = FacadeBean.getBusinessLogic().getSales(testua);
        hautatutakoa = null;
        argazkia = null;
    }

    public void ikusi(Sale e) {
        this.hautatutakoa = e;
        this.argazkia = kargatuArgazkia(e);
    }

    /*Claude erabiliz*/
    private String kargatuArgazkia(Sale e) {
        if (e == null || e.getFile() == null) return null;
        try {
            Image img = FacadeBean.getBusinessLogic().downloadImage(e.getFile());
            if (img == null) return null;

            BufferedImage bi;
            if (img instanceof BufferedImage) {
                bi = (BufferedImage) img;
            } else {
                bi = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = bi.createGraphics();
                g.drawImage(img, 0, 0, null);
                g.dispose();
            }

            ByteArrayOutputStream os = new ByteArrayOutputStream();
            ImageIO.write(bi, "png", os);
            return Base64.getEncoder().encodeToString(os.toByteArray());
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public String getTestua() { return testua; }
    public void setTestua(String testua) { this.testua = testua; }
    public List<Sale> getEskaintzak() { return eskaintzak; }
    public void setEskaintzak(List<Sale> eskaintzak) { this.eskaintzak = eskaintzak; }
    public Sale getHautatutakoa() { return hautatutakoa; }
    public void setHautatutakoa(Sale hautatutakoa) { this.hautatutakoa = hautatutakoa; }
    public String getArgazkia() { return argazkia; }
}