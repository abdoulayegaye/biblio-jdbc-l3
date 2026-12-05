package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Set;

public class StudentService {

    public static final Set<String> LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public StudentService(StudentDao studentDao, LoanDao loanDao) {
        this.studentDao = studentDao;
        this.loanDao = loanDao;
    }

    public Student create(String studentNumber, String lastName, String firstName, String email,
                          String program, String level) {
        Student s = new Student(
                Validation.required(studentNumber, "matricule").toUpperCase(),
                Validation.required(lastName, "nom"),
                Validation.required(firstName, "prénom"),
                checkEmail(email),
                Validation.optional(program),
                checkLevel(level));
        if (studentDao.findByStudentNumber(s.getStudentNumber()).isPresent()) {
            throw new BusinessRuleException("Le matricule " + s.getStudentNumber() + " existe déjà.");
        }
        return studentDao.save(s);
    }

    public void update(int id, String studentNumber, String lastName, String firstName, String email,
                       String program, String level) {
        Student s = get(id);
        String number = Validation.required(studentNumber, "matricule").toUpperCase();
        studentDao.findByStudentNumber(number)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessRuleException("Le matricule " + number + " est déjà utilisé.");
                });
        s.setStudentNumber(number);
        s.setLastName(Validation.required(lastName, "nom"));
        s.setFirstName(Validation.required(firstName, "prénom"));
        s.setEmail(checkEmail(email));
        s.setProgram(Validation.optional(program));
        s.setLevel(checkLevel(level));
        studentDao.update(s);
    }

    public void delete(int id) {
        get(id);
        if (loanDao.countByStudent(id) > 0) {
            throw new BusinessRuleException("Suppression refusée : cet étudiant a un historique d'emprunts.");
        }
        studentDao.deleteById(id);
    }

    public Student get(int id) {
        return studentDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucun étudiant avec l'id " + id + "."));
    }

    public Student getByStudentNumber(String studentNumber) {
        return studentDao.findByStudentNumber(Validation.required(studentNumber, "matricule"))
                .orElseThrow(() -> new BusinessRuleException("Aucun étudiant avec le matricule " + studentNumber + "."));
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public List<Student> searchByName(String keyword) {
        return studentDao.findByName(Validation.required(keyword, "nom recherché"));
    }

    private String checkEmail(String email) {
        String clean = Validation.required(email, "email").toLowerCase();
        if (!clean.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new BusinessRuleException("Adresse email invalide : " + email);
        }
        return clean;
    }

    private String checkLevel(String level) {
        String clean = Validation.required(level, "niveau").toUpperCase();
        if (!LEVELS.contains(clean)) {
            throw new BusinessRuleException("Niveau invalide : " + level + " (attendu : L1, L2, L3, M1 ou M2).");
        }
        return clean;
    }
}
