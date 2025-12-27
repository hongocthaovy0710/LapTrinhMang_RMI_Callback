package rmi;

import config.AppConfig;
import remote.RemoteService;

import java.rmi.Naming;

public class RmiClient {

    private static RemoteService service;

   
    public static RemoteService getService() throws Exception {
        if (service == null) {
            service = (RemoteService) Naming.lookup(AppConfig.rmiUrl());
        }
        return service;
    }

    public static void reset() {
        service = null;
    }
}
