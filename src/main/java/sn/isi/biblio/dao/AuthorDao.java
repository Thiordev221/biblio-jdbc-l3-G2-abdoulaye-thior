package sn.isi.biblio.dao;

import sn.isi.biblio.model.Author;

import java.util.List;
import java.util.Optional;

public interface AuthorDao extends GenericDao<Author, Integer> {

    List<Author> findByName(String name);

    List<Author> findByNationality(String nationality);
}
