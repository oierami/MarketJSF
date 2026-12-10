package domain;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Seller implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private String email;
	private String name;
	private String password;

	// Noranzko bikoa: "seller" Sale klaseko atributuaren alderantzizkoa.
	// mappedBy gabe Hibernatek taula bat gehiago sortuko luke (Seller_Sale).
	@OneToMany(mappedBy = "seller", cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private List<Sale> sales = new ArrayList<Sale>();

	public Seller() {
		super();
	}

	public Seller(String email, String name) {
		this.email = email;
		this.name = name;
	}
	
	public Seller(String email, String name, String password) {
		this.email = email;
		this.name = name;
		this.password = password;
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String toString() {
		return email + ";" + name + sales;
	}

	public Sale addSale(String title, String description, int status, float price, Date pubDate, File file) {
		Sale sale = new Sale(title, description, status, price, pubDate, file, this);
		sales.add(sale);
		return sale;
	}

	public boolean doesSaleExists(String title) {
		for (Sale s : sales)
			if (s.getTitle().compareTo(title) == 0)
				return true;
		return false;
	}

	public Sale removeSale(String title, String description) {
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null || getClass() != obj.getClass()) return false;
		return Objects.equals(email, ((Seller) obj).email);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(email);
	}
}