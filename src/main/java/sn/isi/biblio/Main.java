package sn.isi.biblio;

import sn.isi.biblio.dao.*;
import sn.isi.biblio.dao.impl.*;
import sn.isi.biblio.service.*;
import sn.isi.biblio.service.impl.*;
import sn.isi.biblio.ui.InputHelper;
import sn.isi.biblio.ui.MainMenu;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Initialisation des DAO
        BookDao bookDao = new BookDaoImpl();
        AuthorDao authorDao = new AuthorDaoImpl();
        CategoryDao categoryDao = new CategoryDaoImpl();
        StudentDao studentDao = new StudentDaoImpl();
        LoanDao loanDao = new LoanDaoImpl();
        StatsDao statsDao = new StatsDaoImpl();

        // Initialisation des services
        BookService bookService =
                new BookServiceImpl(bookDao, authorDao, categoryDao, loanDao);

        AuthorService authorService =
                new AuthorServiceImpl(authorDao);

        CategoryService categoryService =
                new CategoryServiceImpl(categoryDao);

        StudentService studentService =
                new StudentServiceImpl(studentDao);

        LoanService loanService =
                new LoanServiceImpl(loanDao, bookDao, studentDao);

        StatsService statsService =
                new StatsServiceImpl(statsDao);

        // Initialisation de l'interface
        InputHelper input = new InputHelper(scanner);

        MainMenu mainMenu = new MainMenu(
                input,
                bookService,
                authorService,
                categoryService,
                studentService,
                loanService,
                statsService
        );

        mainMenu.show();
    }
}
