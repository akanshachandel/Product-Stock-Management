package org.Product.Management.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import lombok.Data;

@Entity
public class Product{
	
	 @Id
	 @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
	 @SequenceGenerator(name = "product_seq", sequenceName = "product_seq", allocationSize = 1)
	 public Long id;
	 public String name;
	 public String description;
	 public double price;
	 public Integer quantity;
	 
	 public Integer getQuantity() {
		return quantity;
	}
	 public void setQuantity(Integer quantity) {
		 this.quantity = quantity;
	 }
	
	 @Override
	public String toString() {
		return "Product [id=" + id + ", name=" + name + ", description=" + description + ", price=" + price
				+ ", quantity=" + quantity + "]";
	}
	 public Long getId() {
		 return id;
	 }
	 public void setId(Long id) {
		 this.id = id;
	 }
	 public String getName() {
		 return name;
	 }
	 public void setName(String name) {
		 this.name = name;
	 }
	 public String getDescription() {
		 return description;
	 }
	 public void setDescription(String description) {
		 this.description = description;
	 }
	 public double getPrice() {
		 return price;
	 }
	 public void setPrice(double price) {
		 this.price = price;
	 }
}
