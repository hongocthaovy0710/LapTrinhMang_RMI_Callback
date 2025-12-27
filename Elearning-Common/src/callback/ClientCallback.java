package callback;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientCallback extends Remote {

    void notifyNewAssignment(String className, String title)
            throws RemoteException;

    void notifyNewSubmission(String assignmentTitle, String studentName)
            throws RemoteException;
}

