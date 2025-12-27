package remote;

import callback.ClientCallback;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

import model.Assignment;
import model.ClassRoom;
import model.ClassScoreStats;
import model.FileData;
import model.Submission;
import model.User;

public interface RemoteService extends Remote {

   
    User login(String username, String password) throws RemoteException;

  
    User registerStudent(String studentCode, String username, String password) throws RemoteException;

   
    void registerCallback(int userId, ClientCallback callback) throws RemoteException;
    void unregisterCallback(int userId) throws RemoteException;

    
    ClassRoom createClass(int teacherId, String className) throws RemoteException;
    void joinClassByCode(int studentId, String classCode) throws RemoteException;

    List<ClassRoom> getClassesByStudent(int studentId) throws RemoteException;
    List<ClassRoom> getClassesByTeacher(int teacherId) throws RemoteException;

   
    List<User> getStudentsByClass(int classId) throws RemoteException;

    
    ClassScoreStats getClassScoreStats(int classId) throws RemoteException;

   
    int createAssignment(
            int teacherId,
            int classId,
            String title,
            String description,
            LocalDateTime deadline,
            String fileName,
            byte[] fileData
    ) throws RemoteException;

    List<Assignment> getAssignmentsByClassForStudent(int classId, int studentId) throws RemoteException;
    List<Assignment> getAssignmentsByClassForTeacher(int classId) throws RemoteException;

    Assignment getAssignmentDetail(int assignmentId) throws RemoteException;

    FileData downloadAssignmentFile(int assignmentId) throws RemoteException;

    int submitAssignment(
            int assignmentId,
            int studentId,
            String content,
            String fileName,
            byte[] fileData
    ) throws RemoteException;

    List<Submission> getSubmissionsByAssignment(int assignmentId) throws RemoteException;

    FileData downloadSubmissionFile(int submissionId) throws RemoteException;

    void gradeSubmission(int submissionId, double score, String feedback) throws RemoteException;
}
