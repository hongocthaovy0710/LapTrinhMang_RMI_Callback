package main;

import ui.LoginFrame;

public class ClientMain {
    public static void main(String[] args) {
       
       String clientIp ="172.20.10.2";

        System.setProperty("java.rmi.server.hostname", clientIp);

        new LoginFrame().setVisible(true);
    }
}
