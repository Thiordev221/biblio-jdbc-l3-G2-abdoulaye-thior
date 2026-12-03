package sn.isi.biblio.service;

import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {

    Book createBook(Book book);

    Optional<Book> getBookById(int id);

    Optional<Book> getBookByIsbn(String isbn);

    List<Book> getBooksByTitle(String keyword);

    List<Book> getBooksByAuthor(int authorId);

    List<Book> getBooksByCategory(int categoryId);

    List<Book> getAllBooks();

    boolean updateBook(Book book);

    boolean deleteBook(int id);
}
