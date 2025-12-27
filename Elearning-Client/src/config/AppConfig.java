package config;


public class AppConfig {
    public static final String SERVER_HOST = "172.20.10.8"; // đổi IP server
    public static final int RMI_PORT = 1099;
    public static final String SERVICE_NAME = "ElearningService";

    public static String rmiUrl() {
        return "rmi://" + SERVER_HOST + ":" + RMI_PORT + "/" + SERVICE_NAME;
    }
}
