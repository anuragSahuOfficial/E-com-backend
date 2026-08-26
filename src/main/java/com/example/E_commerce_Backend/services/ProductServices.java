package com.example.E_commerce_Backend.services;

import com.example.E_commerce_Backend.entities.Category;
import com.example.E_commerce_Backend.entities.Product;
import com.example.E_commerce_Backend.entities.ProductImage;
import com.example.E_commerce_Backend.repository.CategoryRepository;
import com.example.E_commerce_Backend.repository.ProductImageRepository;
import com.example.E_commerce_Backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;


/*
@Service: Tells Spring this class contains business logic.
Spring automatically detects it and creates a bean (a managed object).
ProductServices — this class name indicates it handles operations related to products.
*/
@Service
public class ProductServices {

    /*
    @Autowired tells Spring to inject these repository instances automatically.
    This allows you to call database methods (like findAll(), findById(), etc.) without manually creating objects.
    These repositories are used to access data for:

    Products 🛒
    Product Images 🖼️
    Categories 🏷️
    */

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private CategoryRepository categoryRepository;


    //Get Products by Category
    public List<Product> getProductsByCategory(String categoryName) {
        /*
        This method returns a list of products.
        Takes one argument: the category name (String categoryName).
        */
        if (categoryName != null && !categoryName.isEmpty()) {
            //Checks if the category name is not null and not empty.
            Optional<Category> categoryOpt =
                    categoryRepository.findByCategoryName(categoryName);
            /*
            Calls the CategoryRepository method findByCategoryName() to find a category by its name.
            Returns an Optional<Category> — it may or may not contain a value.
            */


            //Checks whether a category with the given name exists.
            if (categoryOpt.isPresent()) {


                //Extracts the actual Category object from the Optional.
                Category category = categoryOpt.get();


                // Assumes relationship mapping allows searching by the foreign key (Category_CategoryId)
                return productRepository.findByCategory_CategoryId(category.getCategoryId());

                /*
                Calls the ProductRepository method findByCategory_CategoryId().
                This method finds all products where the foreign key (categoryId) matches this category.
                Returns a list of products belonging to that category.
                */


            } else {
                throw new RuntimeException("Category not found");
                //If the category doesn’t exist, it throws a RuntimeException with the message “Category not found”.
            }
        } else {
            return productRepository.findAll();
            //If the category name was null or empty, the method returns all products in the database.
        }
    }

    public List<String> getProductImages (Integer productId) {
        //Returns a list of image URLs (Strings).
        //Takes a productId as input.

        List<ProductImage> productImages =
                productImageRepository.findByProduct_ProductId(productId);
        /*
        Calls the ProductImageRepository to find all image records linked to a specific product.
        Uses a JPA method naming convention (findByProduct_ProductId) to search by foreign key.
        */

        List<String> imageUrls = new ArrayList<>();
        //Creates an empty list to store only the image URLs (not the entire ProductImage objects)
        for (ProductImage image : productImages) {
            imageUrls.add(image.getImageUrl());
            //Loops through each ProductImage object.
            //Extracts the image URL from it using getImageUrl() and adds it to the imageUrls list.
        }

        return imageUrls;
        //Finally, returns the list of image URLs.
    }
}

