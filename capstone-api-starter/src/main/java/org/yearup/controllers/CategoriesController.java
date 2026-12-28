package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.ArrayList;
import java.util.List;



//The annotations make this a REST controller
@RestController
//The annotation make this controller the endpoint for the following url
@RequestMapping("/categories")
//Allow cross site origin requestsI finsh
@CrossOrigin
public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;


    // create an Autowired constructor to inject the categoryService and productService
    @Autowired
    public CategoriesController(CategoryService categoryService, ProductService productService){
        this.categoryService = categoryService;
        this.productService = productService;
    }

    //getAll method return all the categories
    @GetMapping("")
    public ResponseEntity<List<Category>> getAll()
    {
        List<Category> categories = new ArrayList<>();
        categories = categoryService.getAllCategories();
        return ResponseEntity.status(200).body(categories);
    }

    // getById method return the category by its ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable int id)
    {
        Category category = categoryService.getById(id);
        return ResponseEntity.status(200).body(category);
    }

    //The method Retrieve all products using the CategoryId
    @GetMapping("{categoryId}/products")
    public ResponseEntity<List<Product>> getProductsById(@PathVariable int categoryId)
    {
        List<Product> products = new ArrayList<>();
        products = productService.listByCategoryId(categoryId);
        return ResponseEntity.status(200).body(products);
    }



    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        Category save = categoryService.create(category);
        return ResponseEntity.status(201).body(save);
    }

    // add annotation to call this method for a PUT (update) action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function

    @PutMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // update the category by id and return the updated category (200 OK)
        Category updatedCategory = categoryService.update(id,category);
        return ResponseEntity.status(200).body(updatedCategory);
    }


    // add annotation to call this method for a DELETE action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    @DeleteMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // delete the category by id and return status 204 No Content
        categoryService.delete(id);
        return ResponseEntity.status(204).build();
    }
}
