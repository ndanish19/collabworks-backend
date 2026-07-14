package com.collabworks.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name="roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String roleName;

    public Role() {

    }

    public Role(String roleName){
        this.roleName=roleName;
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public void setRoleName(String roleName){
        this.roleName=roleName;
    }
    public String getRoleName(){
        return roleName;
    }
}
