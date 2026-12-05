package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.StatRow;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public Category create(String label) {
        String clean = Validation.required(label, "libellé");
        if (categoryDao.findByLabel(clean).isPresent()) {
            throw new BusinessRuleException("La catégorie « " + clean + " » existe déjà.");
        }
        return categoryDao.save(new Category(clean));
    }

    public void rename(int id, String newLabel) {
        Category category = get(id);
        String clean = Validation.required(newLabel, "libellé");
        categoryDao.findByLabel(clean)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessRuleException("La catégorie « " + clean + " » existe déjà.");
                });
        category.setLabel(clean);
        categoryDao.update(category);
    }

    public void delete(int id) {
        get(id);
        int books = categoryDao.countBooks(id);
        if (books > 0) {
            throw new BusinessRuleException("Suppression refusée : la catégorie contient encore " + books + " livre(s).");
        }
        categoryDao.deleteById(id);
    }

    public Category get(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucune catégorie avec l'id " + id + "."));
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    public List<StatRow> findAllWithBookCount() {
        return categoryDao.findAllWithBookCount();
    }
}
