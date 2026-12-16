package com.bank_project.custumer;

import com.bank_project.account.domain.Account;
import com.bank_project.user.AppUser;
import jakarta.persistence.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;


@Entity
public class Custumer {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Please, enter the full name")
    private String name;

    @Email
    @Column(unique = true)
    private String email;;

    @Column(unique=true)
    @NotBlank
    private String cpf;

    @OneToOne(mappedBy = "customer")
    private AppUser appUser;

    public AppUser getAppUser() {
        return appUser;
    }

    public void setAppUser(AppUser appUser) {
        this.appUser = appUser;
    }
    
    @OneToMany(mappedBy = "customer")
    private List<Account> accounts;

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }


    public Custumer (Long id, String name, String cpf, String email) {
        this.id = id;
        this.name = name;
        this.cpf=cpf;
        this.email=email;
    }
    public Custumer () {}



    public void setId(Long id) {
        this.id = id;
    }


    public Long getId() {
        return id;
    }

    public void  setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setCpf (String cpf) {
        this.cpf = cpf;
    }

    public String getCpf() {
        return cpf;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail()
    {
        return email;
    }

}

