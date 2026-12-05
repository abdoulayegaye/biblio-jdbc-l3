package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {

    Optional<Student> findByStudentNumber(String studentNumber);

    /** Recherche partielle et insensible à la casse sur le nom ou le prénom. */
    List<Student> findByName(String keyword);

    Optional<Student> findById(Connection cnx, int studentId);
}
