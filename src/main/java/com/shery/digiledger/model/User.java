package com.shery.digiledger.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "app_user")
@Data @NoArgsConstructor @AllArgsConstructor
@Builder
@ToString(exclude = {"ownerProfile", "tenantProfile"})
@EqualsAndHashCode(exclude = {"ownerProfile", "tenantProfile"})
public class User implements UserDetails {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
	 @Column(nullable = false)
	 private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @CreationTimestamp @Default
    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

 // LINK TO OWNER PROFILE: Use mappedBy to point to the field in the Owner entity
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true,
    		fetch = FetchType.LAZY)
    @JsonIgnore
    private Owner ownerProfile;
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true,
    		fetch = FetchType.LAZY)
    @JsonIgnore
    private Tenant tenantProfile;

//    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
//    private Admin adminProfile;

    // Helper methods to check profile existence easily
    public boolean isOwner() { return ownerProfile != null; }
    public boolean isTenant() { return tenantProfile != null; }
//    public boolean isAdmin() { return adminProfile != null; }
    
    public enum Role {
        OWNER,
        TENANT,
        ADMIN
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        
//         Dynamic Role Assignment
        if (this.ownerProfile != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_OWNER"));
        }
        if (this.tenantProfile != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_TENANT"));
        }
//        if (this.adminProfile != null) {
//            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
//        }
        
        return authorities;
    }

	@Override
	public @Nullable String getPassword() {
		return this.passwordHash;
	}

	@Override
	public String getUsername() {
		return this.email;
	}
}

