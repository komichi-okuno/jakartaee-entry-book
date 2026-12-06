package com.example;

import java.io.Serializable;
import java.time.LocalDate;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Named
@ViewScoped
public class UserBean implements Serializable {

    @NotNull
    @Size(max = 20)
    private String name;

    private LocalDate birthDate;

    private String result = "";

    public void register() {
        this.result = "登録しました: " + name + " (" + birthDate + ")";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getResult() {
        return result;
    }
}
