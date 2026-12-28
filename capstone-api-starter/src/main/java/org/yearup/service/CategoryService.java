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

    public Category create(Category category)
    {
        // create a new category
        return null;
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        return null;
    }

    public void delete(int categoryId)
    {
        // delete category
    }
}
