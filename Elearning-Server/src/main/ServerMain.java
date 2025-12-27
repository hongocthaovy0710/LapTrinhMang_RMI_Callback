package main;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;
import service.RemoteServiceImpl;

public class ServerMain {

    // 🔥 CHỈ SỬA DÒNG NÀY KHI ĐỔI MÁY
    // IPv4 của máy chạy SERVER (ipconfig)
    private static final String SERVER_IP = "192.168.1.15";

    private static final int PORT = 1099;

    public static void main(String[] args) {

        // ✅ BẮT BUỘC cho chạy LAN (2 máy)
        System.setProperty("java.rmi.server.hostname", SERVER_IP);

        try {
            Registry registry;

            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("✅ Created RMI Registry on port " + PORT);
            } catch (ExportException ex) {
                registry = LocateRegistry.getRegistry(PORT);
                System.out.println("⚠️ Registry already exists, using existing registry");
            }

            registry.rebind("ElearningService", new RemoteServiceImpl());

            System.out.println("🚀 RMI Server is running");
            System.out.println("📡 Host : " + SERVER_IP);
            System.out.println("🔌 Port : " + PORT);
            System.out.println("🧩 Service : ElearningService");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
