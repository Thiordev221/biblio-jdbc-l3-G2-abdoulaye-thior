package sn.isi.biblio.service;

import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    Category createCategory(Category category);

    Optional<Category> getCategoryById(int id);

    Optional<Category> getCategoryByLabel(String label);

    List<Category> getAllCategories();

    boolean updateCategory(Category category);

    boolean deleteCategory(int id);
}
