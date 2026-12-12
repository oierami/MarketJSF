package bean;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.Base64;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import domain.Sale;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("proba2")
@ViewScoped
public class Proba2Bean implements Serializable {
    private Sale hautatutakoa;
    private String argazkia;

    @PostConstruct
    public void init() {
        Object obj = FacesContext.getCurrentInstance()
                                 .getExternalContext()
                                 .getFlash()
                                 .get("hautatutakoSale");
        if (obj instanceof Sale) {
            this.hautatutakoa = (Sale) obj;
            this.argazkia = kargatuArgazkia(this.hautatutakoa);
        }
    }

    private String kargatuArgazkia(Sale e) {
        if (e == null || e.getFile() == null) return null;
        try {
            Image img = FacadeBean.getBusinessLogic().downloadImage(e.getFile());
            if (img == null) return null;

            Image loadedImg = new ImageIcon(img).getImage();
            int width = loadedImg.getWidth(null);
            int height = loadedImg.getHeight(null);
            if (width <= 0 || height <= 0) return null;

            BufferedImage bi;
            if (loadedImg instanceof BufferedImage) {
                bi = (BufferedImage) loadedImg;
            } else {
                bi = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = bi.createGraphics();
                g.drawImage(loadedImg, 0, 0, null);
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

    public Sale getHautatutakoa() { return hautatutakoa; }
    public void setHautatutakoa(Sale hautatutakoa) { this.hautatutakoa = hautatutakoa; }
    public String getArgazkia() { return argazkia; }
}