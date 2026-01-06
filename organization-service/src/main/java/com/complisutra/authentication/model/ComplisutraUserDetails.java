package com.complisutra.authentication.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ComplisutraUserDetails implements UserDetails {
    private static final long serialVersionUID = 1L;

    private int id;

    private String username;

    private String email;

    @JsonIgnore
    private String password;

    private Collection<? extends GrantedAuthority> authorities;

    private boolean isPasswordReset;


    private int organisationID;

    public ComplisutraUserDetails(int id, String username, String email, String password,
                                  Collection<? extends GrantedAuthority> authorities, boolean isPasswordReset, int organisationID) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.isPasswordReset = isPasswordReset;
        this.organisationID = organisationID;

    }

    public static ComplisutraUserDetails build(UserModel userModel) {
        List<GrantedAuthority> authorities = userModel.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role))
                .collect(Collectors.toList());

        return new ComplisutraUserDetails(
                userModel.getUserID(),
                userModel.getUserName(),
                userModel.getEmail(),
                userModel.getPassword(),
                authorities,
                userModel.isPasswordReset(), userModel.getOrganisationID()
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public int getOrganisationID() {
        return organisationID;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ComplisutraUserDetails user = (ComplisutraUserDetails) o;
        return Objects.equals(id, user.id);
    }

    public boolean isPasswordReset() {
        return isPasswordReset;
    }

}
