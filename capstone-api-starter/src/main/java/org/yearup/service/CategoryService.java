package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository)
    {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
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
        if( category.getName() == null || category.getName().trim().isEmpty() || category.getName().length() > 100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return categoryRepository.save(category);
    }

    // Returns the existing category with updated information or throws an exception if the category does not exist.
    public Category update(int categoryId, Category newCategory)
    {
        if( newCategory.getName() == null || newCategory.getName().trim().isEmpty() || newCategory.getName().length() > 100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        // update category and return the updated category
        Category oldCategory = categoryRepository.findById(categoryId).orElse(null);
        if (oldCategory == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        oldCategory.setName(newCategory.getName());
        oldCategory.setDescription(newCategory.getDescription());
        Category savedCategory = categoryRepository.save(oldCategory);

        return savedCategory;

    }

    public void delete(int categoryId)
    {

        // Check if the category exists and is not linked to any products.
        if (!categoryRepository.existsById(categoryId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } else if (productRepository.existsByCategoryId(categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        categoryRepository.deleteById(categoryId);

    }
}
