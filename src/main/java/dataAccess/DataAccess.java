package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;


import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;



/**
 * Datuen atzipena Hibernate + MariaDB erabiliz (lehen ObjectDB).
 * BLFacadeImplementation-ek erabiltzen dituen metodo publiko berdinak mantentzen dira.
 */
public class DataAccess {
	private EntityManager db;
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";



	public DataAccess() {
		open();
		try {
			Long n = db.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (n == 0)
				initializeDB(); // datu-basea hutsik badago bakarrik
		} finally {
			close();
		}
	}

	public DataAccess(EntityManager db) {
		this.db = db;
	}

	/** Taulak hustu eta lagin-datuak sartu. */
	public void initializeDB() {
		EntityTransaction tx = db.getTransaction();
		tx.begin();
		try {
			db.createQuery("DELETE FROM Sale").executeUpdate();
			db.createQuery("DELETE FROM Seller").executeUpdate();

			// Lagin-erabiltzaile guztien pasahitza: 1234
			String pasahitza = PasswordUtil.hash("1234");
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", pasahitza);
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", pasahitza);
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", pasahitza);

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			// Sale-ak ondoz-ondoko moduan gordetzen dira (cascade=PERSIST Seller.sales atributuan)
			db.persist(seller1);
			db.persist(seller2);
			db.persist(seller3);

			tx.commit();
			System.out.println("Db initialized");
		} catch (RuntimeException e) {
			if (tx.isActive())
				tx.rollback();
			e.printStackTrace();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		System.out.println(">> DataAccess: createSale=> title= " + title + " seller=" + sellerEmail);

		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));

		if (pubDate.before(UtilDate.trim(new Date())))
			throw new MustBeLaterThanTodayException(
					ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));

		EntityTransaction tx = db.getTransaction();
		tx.begin();
		try {
			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller == null) {
				tx.rollback();
				return null;
			}
			if (seller.doesSaleExists(title)) {
				tx.rollback();
				throw new SaleAlreadyExistException(
						ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}
			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			db.persist(sale); // saleNumber (IDENTITY) hemen esleitzen da
			tx.commit();
			System.out.println("sale stored " + sale + " " + seller);
			return sale;
		} catch (RuntimeException e) {
			if (tx.isActive())
				tx.rollback();
			throw e;
		}
	}
	
	/** Saltzaile berria erregistratu (pasahitza hash eginda gordetzen da). */
	public Seller registerSeller(String email, String name, String password)
			throws ParamNullException, UserAlreadyExistException {
		if (email == null || name == null || password == null)
			throw new ParamNullException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));

		EntityTransaction tx = db.getTransaction();
		tx.begin();
		try {
			if (db.find(Seller.class, email) != null) {
				tx.rollback();
				throw new UserAlreadyExistException("Email hori dagoeneko erregistratuta dago");
			}
			Seller seller = new Seller(email, name, PasswordUtil.hash(password));
			db.persist(seller);
			tx.commit();
			return seller;
		} catch (RuntimeException e) {
			if (tx.isActive())
				tx.rollback();
			throw e;
		}
	}

	/** Kredentzialak zuzenak badira saltzailea itzultzen du, bestela null. */
	public Seller login(String email, String password) {
		if (email == null || password == null)
			return null;
		Seller seller = db.find(Seller.class, email);
		if (seller != null && PasswordUtil.matches(password, seller.getPassword()))
			return seller;
		return null;
	}

	public List<Sale> getSales(String from) {
		System.out.println(">> DataAccess: getProducts=> from= " + from);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1", Sale.class);
		query.setParameter(1, "%" + from + "%");
		return new ArrayList<Sale>(query.getResultList());
	}

	public List<Sale> getPublishedSales(String from, Date date) {
		System.out.println(">> DataAccess: getProducts=> from= " + from);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <= ?2",
				Sale.class);
		query.setParameter(1, "%" + from + "%");
		query.setParameter(2, date);
		return new ArrayList<Sale>(query.getResultList());
	}

	public void open() {
		db = JPAUtil.getEntityManager();
		System.out.println("DataAccess opened");
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImage = null;
		try {
			targetImage = rescale(ImageIO.read(file));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return targetImage;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale" + originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}

	public void close() {
		if (db != null && db.isOpen())
			db.close();
		System.out.println("DataAcess closed");
	}
	
	public List<Sale> getDeskribapenakProba(String from) {
		System.out.println(">> DataAccess: getDeskribapenakProba=> from= " + from);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.description LIKE ?1", Sale.class);
		query.setParameter(1, "%" + from + "%");
		return new ArrayList<Sale>(query.getResultList());
	}
}