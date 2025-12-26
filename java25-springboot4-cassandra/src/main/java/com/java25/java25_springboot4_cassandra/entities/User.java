package com.java25.java25_springboot4_cassandra.entities;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


@Table("users")
public class User implements UserDetails {

	
	private static final long serialVersionUID = 7885667066714985330L;


	private Set<String> roleIds = new HashSet<>(); 	
	
	
	@PrimaryKey
	private UUID id;	
	private String firstname;
	private String lastname;
	private String email;
	private String mobile;
	private String username;
	private String password;
	private Integer isactivated;
	private Integer isblocked;
	private Integer mailtoken;
	private String userpic;
	private String secret;
	private String qrcodeurl;

    @CreatedDate
    @Column("created_at")
    private Instant createdAt;    
    
    @CreatedDate
    @Column("updated_at")
    private Instant updatedAt;    
    
	
	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getFirstname() {
		return firstname;
	}
	
	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}
	
	public String getLastname() {
		return lastname;
	}
	
	public void setLastname(String lastname) {
		this.lastname = lastname;
	}
	
	public String getEmail() {
		return email;
	}
	
	public void setEmail(String email) {
		this.email = email;
	}
	
	public String getMobile() {
		return mobile;
	}
	
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	
	public String getUsername() {
		return username;
	}
	
	public void setUsername(String username) {
		this.username = username;
	}
	
	public String getPassword() {
		return password;
	}
	
	public void setPassword(String password) {
		this.password = password;
	}
	
	public Integer getIsactivated() {
		return isactivated;
	}
	
	public void setIsactivated(Integer isactivated) {
		this.isactivated = isactivated;
	}
	
	public Integer getIsblocked() {
		return isblocked;
	}
	
	public void setIsblocked(Integer isblocked) {
		this.isblocked = isblocked;
	}
	
	public Integer getMailtoken() {
		return mailtoken;
	}
	
	public void setMailtoken(Integer mailtoken) {
		this.mailtoken = mailtoken;
	}
	
	public String getUserpic() {
		return userpic;
	}
	
	public void setUserpic(String userpic) {
		this.userpic = userpic;
	}
	
	public String getSecret() {
		return secret;
	}
	
	public void setSecret(String secret) {
		this.secret = secret;
	}
	
	public String getQrcodeurl() {
		return qrcodeurl;
	}
	
	public void setQrcodeurl(String qrcodeurl) {
		this.qrcodeurl = qrcodeurl;
	}
	
	
	 public void setRoleIds(Set<String> roleIds) {
	        this.roleIds = roleIds;
	    }
	    
	    
	    public Set<String> getRoleIds() {
			return roleIds;
		}

		public void addRoleId(String roleId) {
	        if (this.roleIds == null) {
	            this.roleIds = new HashSet<>();
	        }
	        this.roleIds.add(roleId);
	    }		
	
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
	    if (this.roleIds == null) {
	        return Collections.emptyList();
	    }
	    return this.roleIds.stream()
	            .map(SimpleGrantedAuthority::new) // Assumes roleIds contains strings like "ROLE_USER"
	            .collect(Collectors.toSet());
	}	

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return isblocked == 0; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return isactivated == 1; }	
}
