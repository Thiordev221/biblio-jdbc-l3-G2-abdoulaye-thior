package sn.isi.biblio.service;

import sn.isi.biblio.model.Author;

import java.util.List;
import java.util.Optional;

public interface AuthorService {

    Author createAuthor(Author author);

    Optional<Author> getAuthorById(int id);

    List<Author> getAuthorsByName(String name);

    List<Author> getAuthorsByNationality(String nationality);

    List<Author> getAllAuthors();

    boolean updateAuthor(Author author);

    boolean deleteAuthor(int id);
}
