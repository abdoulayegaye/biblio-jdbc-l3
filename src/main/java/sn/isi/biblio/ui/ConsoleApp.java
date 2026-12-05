package sn.isi.biblio.ui;

import sn.isi.biblio.dao.StatRow;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;

import java.util.List;

/** Couche présentation : menus console. Aucune requête SQL ici, uniquement des appels aux services. */
public class ConsoleApp {

    private final InputReader in;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final BookService bookService;
    private final StudentService studentService;
    private final LoanService loanService;
    private final StatsService statsService;

    public ConsoleApp(InputReader in, CategoryService categoryService, AuthorService authorService,
                      BookService bookService, StudentService studentService, LoanService loanService,
                      StatsService statsService) {
        this.in = in;
        this.categoryService = categoryService;
        this.authorService = authorService;
        this.bookService = bookService;
        this.studentService = studentService;
        this.loanService = loanService;
        this.statsService = statsService;
    }

    public void run() {
        while (true) {
            title("BiblioJDBCL3 - Menu principal");
            System.out.println("1. Catégories");
            System.out.println("2. Auteurs");
            System.out.println("3. Livres");
            System.out.println("4. Étudiants");
            System.out.println("5. Emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");
            switch (in.readLine("Votre choix : ")) {
                case "1" -> categoriesMenu();
                case "2" -> authorsMenu();
                case "3" -> booksMenu();
                case "4" -> studentsMenu();
                case "5" -> loansMenu();
                case "6" -> statsMenu();
                case "0" -> {
                    System.out.println("Au revoir !");
                    return;
                }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    // =================================================================== Catégories

    private void categoriesMenu() {
        while (true) {
            title("Catégories");
            System.out.println("1. Lister (avec nombre de livres)");
            System.out.println("2. Ajouter");
            System.out.println("3. Renommer");
            System.out.println("4. Supprimer");
            System.out.println("0. Retour");
            String choice = in.readLine("Votre choix : ");
            if (choice.equals("0")) {
                return;
            }
            safely(() -> {
                switch (choice) {
                    case "1" -> printStats(categoryService.findAllWithBookCount(), "livre(s)");
                    case "2" -> {
                        Category c = categoryService.create(in.readRequired("Libellé : "));
                        ok("Catégorie créée : " + c);
                    }
                    case "3" -> {
                        printList(categoryService.findAll());
                        int id = in.readInt("Id de la catégorie : ");
                        Category c = categoryService.get(id);
                        categoryService.rename(id, in.readWithDefault("Nouveau libellé", c.getLabel()));
                        ok("Catégorie renommée.");
                    }
                    case "4" -> {
                        printList(categoryService.findAll());
                        int id = in.readInt("Id de la catégorie à supprimer : ");
                        if (in.confirm("Confirmer la suppression")) {
                            categoryService.delete(id);
                            ok("Catégorie supprimée.");
                        }
                    }
                    default -> System.out.println("Choix invalide.");
                }
            });
        }
    }

    // =================================================================== Auteurs

    private void authorsMenu() {
        while (true) {
            title("Auteurs");
            System.out.println("1. Lister");
            System.out.println("2. Rechercher par nom");
            System.out.println("3. Livres d'un auteur");
            System.out.println("4. Ajouter");
            System.out.println("5. Modifier");
            System.out.println("6. Supprimer");
            System.out.println("0. Retour");
            String choice = in.readLine("Votre choix : ");
            if (choice.equals("0")) {
                return;
            }
            safely(() -> {
                switch (choice) {
                    case "1" -> printList(authorService.findAll());
                    case "2" -> printList(authorService.searchByName(in.readRequired("Nom (ou partie du nom) : ")));
                    case "3" -> printList(authorService.booksOf(in.readInt("Id de l'auteur : ")));
                    case "4" -> {
                        Author a = authorService.create(
                                in.readRequired("Nom : "),
                                in.readLine("Prénom : "),
                                in.readLine("Nationalité : "));
                        ok("Auteur créé : " + a);
                    }
                    case "5" -> {
                        int id = in.readInt("Id de l'auteur : ");
                        Author a = authorService.get(id);
                        authorService.update(id,
                                in.readWithDefault("Nom", a.getLastName()),
                                in.readWithDefault("Prénom", a.getFirstName()),
                                in.readWithDefault("Nationalité", a.getNationality()));
                        ok("Auteur modifié.");
                    }
                    case "6" -> {
                        int id = in.readInt("Id de l'auteur à supprimer : ");
                        if (in.confirm("Confirmer la suppression")) {
                            authorService.delete(id);
                            ok("Auteur supprimé.");
                        }
                    }
                    default -> System.out.println("Choix invalide.");
                }
            });
        }
    }

    // =================================================================== Livres

    private void booksMenu() {
        while (true) {
            title("Livres");
            System.out.println("1. Lister (10 par page)");
            System.out.println("2. Rechercher (titre, ISBN, auteur ou catégorie)");
            System.out.println("3. Livres d'une catégorie");
            System.out.println("4. Détail d'un livre");
            System.out.println("5. Ajouter");
            System.out.println("6. Modifier");
            System.out.println("7. Supprimer");
            System.out.println("0. Retour");
            String choice = in.readLine("Votre choix : ");
            if (choice.equals("0")) {
                return;
            }
            safely(() -> {
                switch (choice) {
                    case "1" -> browseBooks();
                    case "2" -> printList(bookService.search(in.readRequired("Mot-clé : ")));
                    case "3" -> {
                        printList(categoryService.findAll());
                        printList(bookService.byCategory(in.readInt("Id de la catégorie : ")));
                    }
                    case "4" -> printBookDetail(bookService.get(in.readInt("Id du livre : ")));
                    case "5" -> createBook();
                    case "6" -> updateBook();
                    case "7" -> {
                        int id = in.readInt("Id du livre à supprimer : ");
                        if (in.confirm("Confirmer la suppression")) {
                            bookService.delete(id);
                            ok("Livre supprimé.");
                        }
                    }
                    default -> System.out.println("Choix invalide.");
                }
            });
        }
    }

    private void browseBooks() {
        int pages = bookService.pageCount();
        int page = 1;
        while (true) {
            System.out.println("--- Page " + page + "/" + pages + " ---");
            printList(bookService.page(page));
            String nav = in.readLine("[s] suivante, [p] précédente, [Entrée] retour : ");
            if (nav.equalsIgnoreCase("s") && page < pages) {
                page++;
            } else if (nav.equalsIgnoreCase("p") && page > 1) {
                page--;
            } else if (nav.isBlank()) {
                return;
            }
        }
    }

    private void createBook() {
        String isbn = in.readRequired("ISBN : ");
        String title = in.readRequired("Titre : ");
        Integer year = in.readOptionalInt("Année de publication (Entrée si inconnue) : ");
        String publisher = in.readLine("Éditeur : ");
        Integer pages = in.readOptionalInt("Nombre de pages (Entrée si inconnu) : ");
        int copies = in.readInt("Nombre d'exemplaires : ");
        printList(categoryService.findAll());
        int categoryId = in.readInt("Id de la catégorie : ");
        printList(authorService.findAll());
        int authorId = in.readInt("Id de l'auteur : ");
        Book b = bookService.create(isbn, title, year, publisher, pages, copies, categoryId, authorId);
        ok("Livre créé : " + b);
    }

    private void updateBook() {
        int id = in.readInt("Id du livre : ");
        Book b = bookService.get(id);
        bookService.update(id,
                in.readWithDefault("ISBN", b.getIsbn()),
                in.readWithDefault("Titre", b.getTitle()),
                in.readIntWithDefault("Année", b.getPublicationYear()),
                in.readWithDefault("Éditeur", b.getPublisher()),
                in.readIntWithDefault("Pages", b.getPageCount()),
                in.readIntWithDefault("Exemplaires", b.getTotalCopies()),
                in.readIntWithDefault("Id catégorie", b.getCategory().getId()),
                in.readIntWithDefault("Id auteur", b.getAuthor().getId()));
        ok("Livre modifié.");
    }

    private void printBookDetail(Book b) {
        System.out.println("Id           : " + b.getId());
        System.out.println("ISBN         : " + b.getIsbn());
        System.out.println("Titre        : " + b.getTitle());
        System.out.println("Auteur       : " + b.getAuthor().getFullName());
        System.out.println("Catégorie    : " + b.getCategory().getLabel());
        System.out.println("Année        : " + (b.getPublicationYear() != null ? b.getPublicationYear() : "-"));
        System.out.println("Éditeur      : " + (b.getPublisher() != null ? b.getPublisher() : "-"));
        System.out.println("Pages        : " + (b.getPageCount() != null ? b.getPageCount() : "-"));
        System.out.println("Exemplaires  : " + b.getAvailableCopies() + " disponible(s) / " + b.getTotalCopies());
    }

    // =================================================================== Étudiants

    private void studentsMenu() {
        while (true) {
            title("Étudiants");
            System.out.println("1. Lister");
            System.out.println("2. Rechercher par matricule");
            System.out.println("3. Rechercher par nom");
            System.out.println("4. Historique des emprunts");
            System.out.println("5. Ajouter");
            System.out.println("6. Modifier");
            System.out.println("7. Supprimer");
            System.out.println("0. Retour");
            String choice = in.readLine("Votre choix : ");
            if (choice.equals("0")) {
                return;
            }
            safely(() -> {
                switch (choice) {
                    case "1" -> printList(studentService.findAll());
                    case "2" -> System.out.println(studentService.getByStudentNumber(in.readRequired("Matricule : ")));
                    case "3" -> printList(studentService.searchByName(in.readRequired("Nom (ou partie du nom) : ")));
                    case "4" -> printList(loanService.historyOf(in.readInt("Id de l'étudiant : ")));
                    case "5" -> {
                        Student s = studentService.create(
                                in.readRequired("Matricule : "),
                                in.readRequired("Nom : "),
                                in.readRequired("Prénom : "),
                                in.readRequired("Email : "),
                                in.readLine("Filière : "),
                                in.readRequired("Niveau (L1, L2, L3, M1, M2) : "));
                        ok("Étudiant créé : " + s);
                    }
                    case "6" -> {
                        int id = in.readInt("Id de l'étudiant : ");
                        Student s = studentService.get(id);
                        studentService.update(id,
                                in.readWithDefault("Matricule", s.getStudentNumber()),
                                in.readWithDefault("Nom", s.getLastName()),
                                in.readWithDefault("Prénom", s.getFirstName()),
                                in.readWithDefault("Email", s.getEmail()),
                                in.readWithDefault("Filière", s.getProgram()),
                                in.readWithDefault("Niveau", s.getLevel()));
                        ok("Étudiant modifié.");
                    }
                    case "7" -> {
                        int id = in.readInt("Id de l'étudiant à supprimer : ");
                        if (in.confirm("Confirmer la suppression")) {
                            studentService.delete(id);
                            ok("Étudiant supprimé.");
                        }
                    }
                    default -> System.out.println("Choix invalide.");
                }
            });
        }
    }

    // =================================================================== Emprunts

    private void loansMenu() {
        while (true) {
            title("Emprunts (aujourd'hui : " + loanService.today() + ")");
            System.out.println("1. Nouvel emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Emprunts en cours");
            System.out.println("4. Emprunts en retard");
            System.out.println("0. Retour");
            String choice = in.readLine("Votre choix : ");
            if (choice.equals("0")) {
                return;
            }
            safely(() -> {
                switch (choice) {
                    case "1" -> {
                        Student s = studentService.getByStudentNumber(in.readRequired("Matricule de l'étudiant : "));
                        System.out.println("Étudiant : " + s.getFullName());
                        int bookId = in.readInt("Id du livre : ");
                        Loan loan = loanService.borrowBook(s.getId(), bookId);
                        ok("Emprunt enregistré. Retour prévu le " + loan.getDueDate() + ".");
                    }
                    case "2" -> {
                        printList(loanService.activeLoans());
                        Loan loan = loanService.returnBook(in.readInt("Id de l'emprunt : "));
                        ok("Retour enregistré." + (loan.getPenalty() > 0
                                ? " Pénalité de retard : " + loan.getPenalty() + " FCFA."
                                : " Aucun retard."));
                    }
                    case "3" -> printList(loanService.activeLoans());
                    case "4" -> {
                        List<Loan> overdue = loanService.overdueLoans();
                        if (overdue.isEmpty()) {
                            System.out.println("(aucun emprunt en retard)");
                        }
                        for (Loan l : overdue) {
                            System.out.println(l + " | " + l.daysLate(loanService.today()) + " jour(s) de retard");
                        }
                    }
                    default -> System.out.println("Choix invalide.");
                }
            });
        }
    }

    // =================================================================== Statistiques

    private void statsMenu() {
        safely(() -> {
            title("Statistiques");
            System.out.println("Les 5 livres les plus empruntés :");
            printStats(statsService.top5Books(), "emprunt(s)");
            System.out.println("\nNombre d'emprunts par catégorie :");
            printStats(statsService.loansByCategory(), "emprunt(s)");
            System.out.println("\nLes 5 étudiants les plus actifs :");
            printStats(statsService.top5Students(), "emprunt(s)");
            System.out.printf("%nTaux d'occupation du fonds : %.1f %%%n", statsService.occupancyRate());
            in.readLine("\n[Entrée] pour revenir au menu");
        });
    }

    // =================================================================== Outils d'affichage

    /** Exécute une action et affiche un message lisible en cas d'erreur (jamais de pile d'appels). */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            System.out.println("  ✗ " + e.getMessage());
        } catch (DaoException e) {
            System.out.println("  ✗ Erreur base de données : " + e.getMessage()
                    + (e.getCause() != null ? " (" + e.getCause().getMessage() + ")" : ""));
        }
    }

    private void printList(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("(aucun résultat)");
        }
        items.forEach(System.out::println);
    }

    private void printStats(List<StatRow> rows, String unit) {
        if (rows.isEmpty()) {
            System.out.println("(aucune donnée)");
        }
        rows.forEach(r -> System.out.printf("  %-40s %5d %s%n", r.label(), r.value(), unit));
    }

    private void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    private void ok(String message) {
        System.out.println("  ✓ " + message);
    }
}
