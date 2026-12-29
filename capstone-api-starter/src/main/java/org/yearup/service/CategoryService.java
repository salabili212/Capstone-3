package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories()
    {
        List<Category> categories= new ArrayList<>();
        categories = categoryRepository.findAll();
        return categories;
    }

    //Return category by its id
    public Category getById(int categoryId)
    {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return category;
    }

    //create Method it does add a new Category to the categories table
    public Category create(Category category)
    {
        return categoryRepository.save(category);
    }

    // Returns the existing category with updated information or throws an exception if the category does not exist.
    public Category update(int categoryId, Category newCategory)
    {
        // update category and return the updated category
        Category oldCategory = categoryRepository.findById(categoryId).orElse(null);
        if (oldCategory == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        oldCategory.setName(newCategory.getName());
        oldCategory.setDescription(newCategory.getDescription());
        categoryRepository.save(oldCategory);

        return categoryRepository.save(oldCategory);

    }

    public void delete(int categoryId)
    {
        // delete category

        Category deletedCategory = categoryRepository.findById(categoryId).orElse(null);
        if (deletedCategory == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        categoryRepository.delete(deletedCategory);
    }
}
