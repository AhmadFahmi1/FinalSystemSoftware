/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.javafxapplication1;

/**
 *
 * @author ntu-user
 */
public class UserID {
    private static UserID instance = null;
    private int loggedInID;

    private UserID() {
        loggedInID = -1;
    }

    public static UserID getInstance() {
        if (instance == null) {
            instance = new UserID();
        }
        return instance;
    }

    public void setLoggedInID(int id) {
        loggedInID = id;
    }

    public int getLoggedInID() {
        return loggedInID;
    }

    public void logOut() {
        loggedInID = -1;
    }
}
