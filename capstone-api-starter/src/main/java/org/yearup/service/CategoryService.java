package org.yearup.service;

import org.springframework.stereotype.Service;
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
        //todo: If the list empty throw an exception and return 404 not found
        return categories;
    }

    //Return category by its id
    public Category getById(int categoryId)
    {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        //todo: If the list empty throw an exception and return 404 not found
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
            //todo:throw an exception to show let the admin know there is no category with the same id to update
        }
        oldCategory.setName(newCategory.getName());
        oldCategory.setDescription(newCategory.getDescription());

        return oldCategory;
    }

    public void delete(int categoryId)
    {
        // delete category

        Category deletedCategory = categoryRepository.findById(categoryId).orElse(null);
        if (deletedCategory == null){
            //todo:throw an exception to show that category does not exist
        }
        categoryRepository.delete(deletedCategory);
    }
}
