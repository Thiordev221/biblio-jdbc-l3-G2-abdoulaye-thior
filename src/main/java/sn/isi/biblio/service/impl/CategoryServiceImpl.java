package sn.isi.biblio.service.impl;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;

public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public Category createCategory(Category category) {

        validateCategory(category);

        if (categoryDao.findByLabel(category.getLabel()).isPresent()) {
            throw new BusinessRuleException(
                    "Une catégorie avec ce libellé existe déjà."
            );
        }

        try {
            return categoryDao.save(category);

        } catch (DaoException e) {

            if (DatabaseErrorHandler.hasSqlState(e, "23505")) {
                throw new BusinessRuleException(
                        "Une catégorie avec ce libellé existe déjà."
                );
            }

            throw e;
        }
    }

    @Override
    public Optional<Category> getCategoryById(int id) {
        return categoryDao.findById(id);
    }

    @Override
    public Optional<Category> getCategoryByLabel(String label) {
        return categoryDao.findByLabel(label);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryDao.findAll();
    }

    @Override
    public boolean updateCategory(Category category) {

        validateCategory(category);

        if (categoryDao.findById(category.getId()).isEmpty()) {
            throw new BusinessRuleException(
                    "Catégorie introuvable."
            );
        }

        Optional<Category> existingCategory =
                categoryDao.findByLabel(category.getLabel());

        if (existingCategory.isPresent()
                && existingCategory.get().getId() != category.getId()) {

            throw new BusinessRuleException(
                    "Une autre catégorie utilise déjà ce libellé."
            );
        }

        return categoryDao.update(category);
    }

    @Override
    public boolean deleteCategory(int id) {

        if (categoryDao.findById(id).isEmpty()) {
            throw new BusinessRuleException(
                    "Catégorie introuvable."
            );
        }

        try {
            return categoryDao.deleteById(id);

        } catch (DaoException e) {

            if (DatabaseErrorHandler.hasSqlState(e, "23503")) {
                throw new BusinessRuleException(
                        "Impossible de supprimer cette catégorie : elle est associée à un ou plusieurs livres."
                );
            }

            throw e;
        }
    }

    private void validateCategory(Category category) {

        if (category == null) {
            throw new BusinessRuleException(
                    "La catégorie ne peut pas être nulle."
            );
        }

        if (category.getLabel() == null
                || category.getLabel().isBlank()) {

            throw new BusinessRuleException(
                    "Le libellé de la catégorie est obligatoire."
            );
        }

        category.setLabel(category.getLabel().trim());
    }
}
