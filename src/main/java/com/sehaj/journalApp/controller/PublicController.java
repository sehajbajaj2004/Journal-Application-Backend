package com.sehaj.journalApp.controller;

import com.sehaj.journalApp.entity.User;
import com.sehaj.journalApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired
    private UserService userService;

    @GetMapping("/health-check")
    public String healthCheck(){
        return "OK";
    }

    @PostMapping("/create-user")
    void createUser(@RequestBody User user){
        userService.saveNewUser(user);
    }


}
