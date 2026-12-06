package com.example;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@ViewScoped
public class UserBean implements Serializable {
    @Inject
    private UserService userService;

    public String getGreeting() {
        return userService.greet("CDI");
    }
}
