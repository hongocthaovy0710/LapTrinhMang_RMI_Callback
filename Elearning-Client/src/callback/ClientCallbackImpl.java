package callback;

import javax.swing.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallback {

    public ClientCallbackImpl() throws RemoteException { super(); }

    @Override
    public void notifyNewAssignment(String className, String title) throws RemoteException {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(null, "Lớp " + className + " có bài mới: " + title)
        );
    }

    @Override
    public void notifyNewSubmission(String assignmentTitle, String studentName) throws RemoteException {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(null, studentName + " / " + assignmentTitle)
        );
    }
}
