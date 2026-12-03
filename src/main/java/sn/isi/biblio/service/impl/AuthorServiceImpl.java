package sn.isi.biblio.service.impl;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.service.AuthorService;

import java.util.List;
import java.util.Optional;

public class AuthorServiceImpl implements AuthorService {

    private final AuthorDao authorDao;

    public AuthorServiceImpl(AuthorDao authorDao) {
        this.authorDao = authorDao;
    }

    @Override
    public Author createAuthor(Author author) {

        validateAuthor(author);

        return authorDao.save(author);
    }

    @Override
    public Optional<Author> getAuthorById(int id) {
        return authorDao.findById(id);
    }

    @Override
    public List<Author> getAuthorsByName(String name) {

        if (name == null || name.isBlank()) {
            throw new BusinessRuleException(
                    "Le nom de recherche est obligatoire."
            );
        }

        return authorDao.findByName(name.trim());
    }

    @Override
    public List<Author> getAuthorsByNationality(String nationality) {

        if (nationality == null || nationality.isBlank()) {
            throw new BusinessRuleException(
                    "La nationalité est obligatoire pour cette recherche."
            );
        }

        return authorDao.findByNationality(nationality.trim());
    }

    @Override
    public List<Author> getAllAuthors() {
        return authorDao.findAll();
    }

    @Override
    public boolean updateAuthor(Author author) {

        validateAuthor(author);

        if (authorDao.findById(author.getId()).isEmpty()) {
            throw new BusinessRuleException(
                    "Auteur introuvable."
            );
        }

        return authorDao.update(author);
    }

    @Override
    public boolean deleteAuthor(int id) {

        if (authorDao.findById(id).isEmpty()) {
            throw new BusinessRuleException(
                    "Auteur introuvable."
            );
        }

        try {
            return authorDao.deleteById(id);

        } catch (DaoException e) {

            if (DatabaseErrorHandler.hasSqlState(e, "23503")) {
                throw new BusinessRuleException(
                        "Impossible de supprimer cet auteur : il est associé à un ou plusieurs livres."
                );
            }

            throw e;
        }
    }

    private void validateAuthor(Author author) {

        if (author == null) {
            throw new BusinessRuleException(
                    "L'auteur ne peut pas être nul."
            );
        }

        if (author.getLastName() == null
                || author.getLastName().isBlank()) {
            throw new BusinessRuleException(
                    "Le nom de l'auteur est obligatoire."
            );
        }

        if (author.getFirstName() == null
                || author.getFirstName().isBlank()) {
            throw new BusinessRuleException(
                    "Le prénom de l'auteur est obligatoire."
            );
        }

        author.setLastName(author.getLastName().trim());
        author.setFirstName(author.getFirstName().trim());

        if (author.getNationality() != null) {
            author.setNationality(author.getNationality().trim());

            if (author.getNationality().isBlank()) {
                author.setNationality(null);
            }
        }
    }
}
