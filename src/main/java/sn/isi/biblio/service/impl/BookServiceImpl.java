package sn.isi.biblio.service.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.BookService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BookServiceImpl implements BookService {

    private final BookDao bookDao;
    private final AuthorDao authorDao;
    private final CategoryDao categoryDao;
    private final LoanDao loanDao;

    public BookServiceImpl(
            BookDao bookDao,
            AuthorDao authorDao,
            CategoryDao categoryDao,
            LoanDao loanDao
    ) {
        this.bookDao = bookDao;
        this.authorDao = authorDao;
        this.categoryDao = categoryDao;
        this.loanDao = loanDao;
    }

    @Override
    public Book createBook(Book book) {

        validateBook(book);
        validateRelations(book);

        if (bookDao.findByIsbn(book.getIsbn()).isPresent()) {
            throw new BusinessRuleException(
                    "Un livre avec cet ISBN existe déjà."
            );
        }

        return bookDao.save(book);
    }

    @Override
    public Optional<Book> getBookById(int id) {
        return bookDao.findById(id);
    }

    @Override
    public Optional<Book> getBookByIsbn(String isbn) {

        if (isbn == null || isbn.isBlank()) {
            throw new BusinessRuleException(
                    "L'ISBN est obligatoire."
            );
        }

        return bookDao.findByIsbn(isbn.trim());
    }

    @Override
    public List<Book> getBooksByTitle(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new BusinessRuleException(
                    "Le titre de recherche est obligatoire."
            );
        }

        return bookDao.findByTitle(keyword.trim());
    }

    @Override
    public List<Book> getBooksByAuthor(int authorId) {

        if (authorDao.findById(authorId).isEmpty()) {
            throw new BusinessRuleException(
                    "Auteur introuvable."
            );
        }

        return bookDao.findByAuthor(authorId);
    }

    @Override
    public List<Book> getBooksByCategory(int categoryId) {

        if (categoryDao.findById(categoryId).isEmpty()) {
            throw new BusinessRuleException(
                    "Catégorie introuvable."
            );
        }

        return bookDao.findByCategory(categoryId);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookDao.findAll();
    }

    @Override
    public boolean updateBook(Book book) {
        validateBookForUpdate(book);

        try (Connection connection = DataBaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // 1. Verrouiller le livre
                Book existingBook = bookDao
                        .findByIdForUpdate(connection, book.getId())
                        .orElseThrow(() ->
                                new BusinessRuleException("Livre introuvable.")
                        );

                // 2. Vérifier les relations
                validateRelations(book);

                // 3. Vérifier que l'ISBN n'appartient pas à un autre livre
                Optional<Book> existingIsbn = bookDao.findByIsbn(book.getIsbn());

                if (existingIsbn.isPresent()
                        && existingIsbn.get().getId() != book.getId()) {
                    throw new BusinessRuleException(
                            "Un livre possède déjà cet ISBN."
                    );
                }

                // 4. Compter les emprunts actifs
                int activeLoans = loanDao.countActiveLoansByBook(
                        connection,
                        book.getId()
                );

                // 5. Vérifier la cohérence du stock
                if (book.getTotalCopies() < activeLoans) {
                    throw new BusinessRuleException(
                            "Le nombre total d'exemplaires ne peut pas être "
                                    + "inférieur au nombre d'exemplaires empruntés."
                    );
                }

                // 6. Calculer les exemplaires disponibles
                book.setAvailableCopies(
                        book.getTotalCopies() - activeLoans
                );

                // 7. Modifier le livre
                boolean updated = bookDao.update(connection, book);

                connection.commit();

                return updated;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof SQLException) {
                    throw new DaoException(
                            "Erreur lors de la modification du livre.", e
                    );
                }

                throw (RuntimeException) e;
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la connexion à la base de données.", e
            );
        }
    }

    private void validateBookForUpdate(Book book) {
        if (book == null) {
            throw new BusinessRuleException("Le livre est obligatoire.");
        }

        if (book.getId() <= 0) {
            throw new BusinessRuleException("Identifiant du livre invalide.");
        }

        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new BusinessRuleException("L'ISBN est obligatoire.");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new BusinessRuleException("Le titre est obligatoire.");
        }

        if (book.getPageCount() <= 0) {
            throw new BusinessRuleException(
                    "Le nombre de pages doit être supérieur à zéro."
            );
        }

        if (book.getTotalCopies() < 0) {
            throw new BusinessRuleException(
                    "Le nombre total d'exemplaires ne peut pas être négatif."
            );
        }

        if (book.getAuthorId() <= 0 || book.getCategoryId() <= 0) {
            throw new BusinessRuleException(
                    "L'auteur et la catégorie sont obligatoires."
            );
        }

        book.setIsbn(book.getIsbn().trim());
        book.setTitle(book.getTitle().trim());

        if (book.getPublisher() != null) {
            book.setPublisher(book.getPublisher().trim());

            if (book.getPublisher().isBlank()) {
                book.setPublisher(null);
            }
        }
    }

    @Override
    public boolean deleteBook(int id) {

        if (bookDao.findById(id).isEmpty()) {
            throw new BusinessRuleException(
                    "Livre introuvable."
            );
        }

        try {
            return bookDao.deleteById(id);

        } catch (DaoException e) {

            if (DatabaseErrorHandler.hasSqlState(e, "23503")) {
                throw new BusinessRuleException(
                        "Impossible de supprimer ce livre : il possède des emprunts associés."
                );
            }

            throw e;
        }
    }

    private void validateBook(Book book) {

        if (book == null) {
            throw new BusinessRuleException(
                    "Le livre ne peut pas être nul."
            );
        }

        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new BusinessRuleException(
                    "L'ISBN est obligatoire."
            );
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new BusinessRuleException(
                    "Le titre du livre est obligatoire."
            );
        }

        if (book.getPageCount() <= 0) {
            throw new BusinessRuleException(
                    "Le nombre de pages doit être supérieur à zéro."
            );
        }

        if (book.getTotalCopies() < 0) {
            throw new BusinessRuleException(
                    "Le nombre total d'exemplaires ne peut pas être négatif."
            );
        }

        if (book.getAvailableCopies() < 0
                || book.getAvailableCopies() > book.getTotalCopies()) {

            throw new BusinessRuleException(
                    "Le nombre d'exemplaires disponibles doit être compris entre zéro et le nombre total d'exemplaires."
            );
        }

        if (book.getAuthorId() <= 0) {
            throw new BusinessRuleException(
                    "Un auteur valide doit être associé au livre."
            );
        }

        if (book.getCategoryId() <= 0) {
            throw new BusinessRuleException(
                    "Une catégorie valide doit être associée au livre."
            );
        }

        book.setIsbn(book.getIsbn().trim());
        book.setTitle(book.getTitle().trim());

        if (book.getPublisher() != null) {
            book.setPublisher(book.getPublisher().trim());

            if (book.getPublisher().isBlank()) {
                book.setPublisher(null);
            }
        }
    }

    private void validateRelations(Book book) {

        if (authorDao.findById(book.getAuthorId()).isEmpty()) {
            throw new BusinessRuleException(
                    "L'auteur associé au livre n'existe pas."
            );
        }

        if (categoryDao.findById(book.getCategoryId()).isEmpty()) {
            throw new BusinessRuleException(
                    "La catégorie associée au livre n'existe pas."
            );
        }
    }
}
