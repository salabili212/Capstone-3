package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Product;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService
{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository)
    {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Apply only the search filters provided by the user.
    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory , Boolean isFeatured)
    {

        // Ensure the minimum price does not exceed the maximum price.
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        return products.stream()
                       .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                       .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                       .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                       .filter(p -> isFeatured == null || p.isFeatured() == isFeatured)
                       .toList();
    }

    public List<Product> listByCategoryId(int categoryId)
    {
        if(!categoryRepository.existsById(categoryId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getById(int productId)
    {
        if(!productRepository.existsById(productId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return productRepository.findById(productId).orElse(null);
    }

    public Product create(Product product)
    {
        // Validate product information and category existence before saving.
        if (!categoryRepository.existsById(product.getCategoryId()) ||
                product.getName() == null || product.getName().isBlank() ||
                product.getName().length() > 100 ||
                product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) < 0 ||
                product.getStock() < 0 ||
                (product.getSubCategory() != null && product.getSubCategory().length() > 20) ||
                (product.getImageUrl() != null && product.getImageUrl().length() > 200)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return productRepository.save(product);
    }

    public Product update(int productId, Product product)
    {

        if (!productRepository.existsById(productId) || !categoryRepository.existsById(product.getCategoryId())){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        if (!categoryRepository.existsById(product.getCategoryId()) ||
                product.getName() == null || product.getName().isBlank() ||
                product.getName().length() > 100 ||
                product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) < 0 ||
                product.getStock() < 0 ||
                (product.getSubCategory() != null && product.getSubCategory().length() > 20) ||
                (product.getImageUrl() != null && product.getImageUrl().length() > 200)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        // Update the existing product while preserving its original ID.
        Product existing = productRepository.findById(productId).orElseThrow();
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());
        existing.setStock(product.getStock());
        existing.setCategoryId(product.getCategoryId());

        return productRepository.save(existing);
    }

    public void delete(int productId)
    {
        if(!productRepository.existsById(productId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        productRepository.deleteById(productId);
    }
}
