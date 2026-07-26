package com.springboot4.microservice.cassandra.entities;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.SASI;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("products")
public class Product {

	@PrimaryKey
	private UUID id;	
	private Integer category_id;
	
	@SASI(indexMode = SASI.IndexMode.CONTAINS)	
    @Column("descriptions")	
	private String descriptions;
	private Integer qty;
	private String unit;
	private BigDecimal costprice;
	private BigDecimal sellprice;
	private BigDecimal saleprice;
	private String productpicture;
	private Integer alertstocks;
	private Integer criticalstocks;	
	
	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public void setCategory_id(Integer category_id) {
		this.category_id = category_id;
	}

	public Integer getCategory_id() {
		return category_id;
	}
	
	
	public String getDescriptions() {
		return descriptions;
	}
	
	public void setDescriptions(String descriptions) {
		this.descriptions = descriptions;
	}
	
	public Integer getQty() {
		return qty;
	}
	
	public void setQty(Integer qty) {
		this.qty = qty;
	}
	
	public String getUnit() {
		return unit;
	}
	
	public void setUnit(String unit) {
		this.unit = unit;
	}
	
	public BigDecimal getCostprice() {
		return costprice;
	}
	
	public void setCostprice(BigDecimal costprice) {
		this.costprice = costprice;
	}
	
	public BigDecimal getSellprice() {
		return sellprice;
	}
	
	public void setSellprice(BigDecimal sellprice) {
		this.sellprice = sellprice;
	}
	public BigDecimal getSaleprice() {
		return saleprice;
	}
	public void setSaleprice(BigDecimal saleprice) {
		this.saleprice = saleprice;
	}
	public String getProductpicture() {
		return productpicture;
	}
	public void setProductpicture(String productpicture) {
		this.productpicture = productpicture;
	}
	public Integer getAlertstocks() {
		return alertstocks;
	}
	public void setAlertstocks(Integer alertstocks) {
		this.alertstocks = alertstocks;
	}
	public Integer getCriticalstocks() {
		return criticalstocks;
	}
	public void setCriticalstocks(Integer criticalstocks) {
		this.criticalstocks = criticalstocks;
	}
	
	
}
