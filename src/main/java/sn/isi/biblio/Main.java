package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.impl.AuthorDaoImpl;
import sn.isi.biblio.dao.impl.BookDaoImpl;
import sn.isi.biblio.dao.impl.CategoryDaoImpl;
import sn.isi.biblio.dao.impl.LoanDaoImpl;
import sn.isi.biblio.dao.impl.StatsDaoImpl;
import sn.isi.biblio.dao.impl.StudentDaoImpl;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;
import sn.isi.biblio.ui.ConsoleApp;
import sn.isi.biblio.ui.InputReader;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // 1. Vérifier la connexion avant d'afficher le menu
        try (Connection cnx = DatabaseConnection.getConnection()) {
            System.out.println("Connecté à " + cnx.getMetaData().getDatabaseProductName()
                    + " " + cnx.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Connexion impossible à " + DatabaseConnection.getUrl());
            System.err.println("Cause : " + e.getMessage());
            System.err.println("Vérifiez que la base est démarrée et que db.properties est correct.");
            return;
        }

        // 2. Assembler les couches : DAO -> services -> interface console
        CategoryDao categoryDao = new CategoryDaoImpl();
        AuthorDao authorDao = new AuthorDaoImpl();
        BookDao bookDao = new BookDaoImpl();
        StudentDao studentDao = new StudentDaoImpl();
        LoanDao loanDao = new LoanDaoImpl();

        ConsoleApp app = new ConsoleApp(
                new InputReader(new Scanner(System.in)),
                new CategoryService(categoryDao),
                new AuthorService(authorDao, bookDao),
                new BookService(bookDao, categoryDao, authorDao, loanDao),
                new StudentService(studentDao, loanDao),
                new LoanService(loanDao, bookDao, studentDao),
                new StatsService(new StatsDaoImpl()));

        app.run();
    }
}
