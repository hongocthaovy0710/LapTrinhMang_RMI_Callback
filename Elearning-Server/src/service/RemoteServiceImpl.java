package service;

import callback.ClientCallback;
import db.*;
import model.*;
import remote.RemoteService;
import util.FileStorage;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class RemoteServiceImpl extends UnicastRemoteObject implements RemoteService {

    private final ConcurrentMap<Integer, ClientCallback> callbackMap = new ConcurrentHashMap<>();

    public RemoteServiceImpl() throws RemoteException {
        super();
    }

    private RemoteException re(String msg) {
        return new RemoteException(msg);
    }

    private RemoteException re(String msg, Exception e) {
        return new RemoteException(msg, e);
    }

   
    @Override
    public User login(String username, String password) throws RemoteException {
        try {
            return UserDAO.login(username, password);
        } catch (Exception e) {
            throw re("Login thất bại: " + e.getMessage(), e);
        }
    }

   
    @Override
    public User registerStudent(String studentCode, String username, String password) throws RemoteException {
        try {
            return UserDAO.registerStudent(studentCode, username, password);
        } catch (Exception e) {
            throw re("Đăng ký thất bại: " + e.getMessage(), e);
        }
    }

   
    @Override
    public void registerCallback(int userId, ClientCallback callback) throws RemoteException {
        if (callback == null) throw re("Callback không hợp lệ");
        callbackMap.put(userId, callback);
        System.out.println("✅ Registered callback userId=" + userId);
    }

    @Override
    public void unregisterCallback(int userId) throws RemoteException {
        callbackMap.remove(userId);
        System.out.println("✅ Unregistered callback userId=" + userId);
    }

    
    @Override
    public ClassRoom createClass(int teacherId, String className) throws RemoteException {
        try {
            if (teacherId <= 0) throw re("Teacher ID không hợp lệ");
            if (className == null || className.trim().isEmpty()) throw re("Tên lớp không được rỗng");

            String cleanName = className.trim();
            String code = generateClassCode(cleanName);

            return ClassDAO.createClass(teacherId, cleanName, code);

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Tạo lớp thất bại: " + e.getMessage(), e);
        }
    }

    @Override
    public void joinClassByCode(int studentId, String classCode) throws RemoteException {
        try {
            if (studentId <= 0) throw re("Student ID không hợp lệ");
            if (classCode == null || classCode.trim().isEmpty()) throw re("Mã lớp không được rỗng");

            ClassDAO.joinByCode(studentId, classCode.trim());

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Join lớp thất bại: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ClassRoom> getClassesByStudent(int studentId) throws RemoteException {
        try {
            if (studentId <= 0) throw re("Student ID không hợp lệ");
            return ClassDAO.getByStudent(studentId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải lớp (student): " + e.getMessage(), e);
        }
    }

    @Override
    public List<ClassRoom> getClassesByTeacher(int teacherId) throws RemoteException {
        try {
            if (teacherId <= 0) throw re("Teacher ID không hợp lệ");
            return ClassDAO.getByTeacher(teacherId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải lớp (teacher): " + e.getMessage(), e);
        }
    }

    // ✅ Teacher xem danh sách sinh viên trong lớp
    @Override
    public List<User> getStudentsByClass(int classId) throws RemoteException {
        try {
            if (classId <= 0) throw re("Class ID không hợp lệ");
            return ClassDAO.getStudentsByClass(classId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải danh sách sinh viên: " + e.getMessage(), e);
        }
    }

    // ✅ NEW: thống kê điểm lớp
    @Override
    public ClassScoreStats getClassScoreStats(int classId) throws RemoteException {
        try {
            if (classId <= 0) throw re("Class ID không hợp lệ");
            return StatsDAO.getClassScoreStats(classId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi thống kê điểm lớp: " + e.getMessage(), e);
        }
    }

    // ================= ASSIGNMENT =================
    @Override
    public int createAssignment(int teacherId, int classId, String title, String description,
                                LocalDateTime deadline, String fileName, byte[] fileData)
            throws RemoteException {
        try {
            if (teacherId <= 0) throw re("Teacher ID không hợp lệ");
            if (classId <= 0) throw re("Class ID không hợp lệ");

            String t = title == null ? "" : title.trim();
            String desc = description == null ? "" : description.trim();

            boolean hasText = !desc.isEmpty();
            boolean hasFile = fileData != null && fileData.length > 0
                    && fileName != null && !fileName.isBlank();

            if (t.isEmpty()) throw re("Tên bài không được rỗng");
            if (!hasText && !hasFile) throw re("Phải nhập mô tả hoặc đính kèm file");
            if (deadline == null || !deadline.isAfter(LocalDateTime.now()))
                throw re("Deadline phải lớn hơn thời gian hiện tại");

            int assignmentId = AssignmentDAO.create(classId, t, desc, deadline, null, null);

            if (hasFile) {
                String savedPath = FileStorage.saveAssignmentFile(classId, assignmentId, fileName, fileData);
                updateAssignmentFile(assignmentId, fileName, savedPath);
            }

            // callback students
            List<Integer> studentIds = ClassDAO.getStudentIdsByClass(classId);
            String className = ClassDAO.getClassName(classId);

            for (int sid : studentIds) {
                ClientCallback cb = callbackMap.get(sid);
                if (cb != null) {
                    try {
                        cb.notifyNewAssignment(className, t);
                    } catch (Exception ignore) {
                        callbackMap.remove(sid);
                    }
                }
            }

            return assignmentId;

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Giao bài thất bại: " + e.getMessage(), e);
        }
    }

    private void updateAssignmentFile(int assignmentId, String fileName, String filePath) throws Exception {
        String sql = "UPDATE assignment SET file_name = ?, file_path = ? WHERE id = ?";
        try (var c = DBConnection.getConnection();
             var ps = c.prepareStatement(sql)) {

            ps.setString(1, fileName);
            ps.setString(2, filePath);
            ps.setInt(3, assignmentId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Assignment> getAssignmentsByClassForStudent(int classId, int studentId) throws RemoteException {
        try {
            if (classId <= 0) throw re("Class ID không hợp lệ");
            if (studentId <= 0) throw re("Student ID không hợp lệ");
            return AssignmentDAO.getByClassForStudent(classId, studentId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải bài (student): " + e.getMessage(), e);
        }
    }

    @Override
    public List<Assignment> getAssignmentsByClassForTeacher(int classId) throws RemoteException {
        try {
            if (classId <= 0) throw re("Class ID không hợp lệ");
            return AssignmentDAO.getByClassForTeacher(classId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải bài (teacher): " + e.getMessage(), e);
        }
    }

    @Override
    public Assignment getAssignmentDetail(int assignmentId) throws RemoteException {
        try {
            if (assignmentId <= 0) throw re("Assignment ID không hợp lệ");
            return AssignmentDAO.getDetail(assignmentId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw new RemoteException("Lỗi lấy chi tiết bài: " + e.getMessage(), e);
        }
    }

    @Override
    public FileData downloadAssignmentFile(int assignmentId) throws RemoteException {
        try {
            if (assignmentId <= 0) throw re("Assignment ID không hợp lệ");

            String path = AssignmentDAO.getAssignmentFilePath(assignmentId);
            String name = AssignmentDAO.getAssignmentFileName(assignmentId);

            if (path == null) throw re("Bài này không có file đính kèm");
            return new FileData(name, FileStorage.readFile(path));

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Tải file đề thất bại: " + e.getMessage(), e);
        }
    }

    // ================= SUBMISSION =================
    @Override
    public int submitAssignment(int assignmentId, int studentId, String content, String fileName, byte[] fileData)
            throws RemoteException {
        try {
            if (assignmentId <= 0) throw re("Assignment ID không hợp lệ");
            if (studentId <= 0) throw re("Student ID không hợp lệ");

            String txt = content == null ? "" : content.trim();
            boolean hasText = !txt.isEmpty();
            boolean hasFile = fileData != null && fileData.length > 0
                    && fileName != null && !fileName.isBlank();

            if (!hasText && !hasFile) throw re("Phải nhập nội dung hoặc đính kèm file");

            int classId = AssignmentDAO.getClassIdByAssignment(assignmentId);

            String savedPath = null;
            if (hasFile) {
                savedPath = FileStorage.saveSubmissionFile(classId, assignmentId, studentId, fileName, fileData);
            }

            int submissionId = SubmissionDAO.submit(
                    assignmentId,
                    studentId,
                    txt,
                    hasFile ? fileName : null,
                    savedPath
            );

            int teacherId = AssignmentDAO.getTeacherIdByAssignment(assignmentId);
            ClientCallback tcb = callbackMap.get(teacherId);
            if (tcb != null) {
                try {
                    tcb.notifyNewSubmission("Assignment ID " + assignmentId, "Student ID " + studentId);
                } catch (Exception ignore) {
                    callbackMap.remove(teacherId);
                }
            }

            return submissionId;

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Nộp bài thất bại: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Submission> getSubmissionsByAssignment(int assignmentId) throws RemoteException {
        try {
            if (assignmentId <= 0) throw re("Assignment ID không hợp lệ");
            return SubmissionDAO.getByAssignment(assignmentId);
        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Lỗi tải submissions: " + e.getMessage(), e);
        }
    }

    @Override
    public FileData downloadSubmissionFile(int submissionId) throws RemoteException {
        try {
            if (submissionId <= 0) throw re("Submission ID không hợp lệ");

            String path = SubmissionDAO.getSubmissionFilePath(submissionId);
            String name = SubmissionDAO.getSubmissionFileName(submissionId);

            if (path == null) throw re("Submission này không có file");
            return new FileData(name, FileStorage.readFile(path));

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Tải file nộp thất bại: " + e.getMessage(), e);
        }
    }

    @Override
    public void gradeSubmission(int submissionId, double score, String feedback) throws RemoteException {
        try {
            if (submissionId <= 0) throw re("Submission ID không hợp lệ");
            if (score < 0 || score > 10) throw re("Điểm phải từ 0 đến 10");

            SubmissionDAO.grade(submissionId, score, feedback == null ? "" : feedback);

            int studentId = SubmissionDAO.getStudentIdBySubmission(submissionId);
            ClientCallback scb = callbackMap.get(studentId);
            if (scb != null) {
                try {
                    scb.notifyNewSubmission("Đã chấm bài", "Submission ID " + submissionId);
                } catch (Exception ignore) {
                    callbackMap.remove(studentId);
                }
            }

        } catch (RemoteException ex) {
            throw ex;
        } catch (Exception e) {
            throw re("Chấm điểm thất bại: " + e.getMessage(), e);
        }
    }

    // ================= HELPERS =================
    private String generateClassCode(String className) {
        String base = className.replaceAll("\\s+", "").toUpperCase();
        if (base.length() > 6) base = base.substring(0, 6);
        String rand = String.valueOf((int) (Math.random() * 900000 + 100000));
        return base + "-" + rand;
    }
}
