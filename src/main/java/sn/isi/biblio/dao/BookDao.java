package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    List<Book> findByTitle(String keyword);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthor(int authorId);

    List<Book> findByCategory(int categoryId);

    boolean updateAvailableCopies(
            Connection connection,
            int bookId,
            int quantity
    );

    Optional<Book> findByIdForUpdate(Connection connection, Integer id);

    boolean update(Connection connection, Book book);
}
