package com.nadiabader.user_product_api.service;

import com.nadiabader.user_product_api.dto.ProductRequestDTO;
import com.nadiabader.user_product_api.dto.ProductResponseDTO;
import com.nadiabader.user_product_api.exception.ProductNotFoundException;
import com.nadiabader.user_product_api.exception.UserNotFoundException;
import com.nadiabader.user_product_api.logging.LogCtx;
import com.nadiabader.user_product_api.model.Product;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.ProductRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService( ProductRepository productRepository, UserRepository userRepository){
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<Product> getAll(){

        try {
            List<Product> list = productRepository.findAll();
            return list;
        }catch (Exception e) {

            throw e;
        }
    }

    public Product getById(int id) {
        try {
        Optional<Product> result = productRepository.findById(id);
        if (result.isEmpty())
            throw new ProductNotFoundException("Product Not Found With ID: " + id);
        Product product = result.get();
        return product;
    }catch (ProductNotFoundException ex) {
            throw ex;
        } catch (Exception e){
            throw e;
        }
    }

    @Transactional
    public String createProduct(ProductRequestDTO productRequestDTO){

        try {
            Optional<User> result = userRepository.findById(productRequestDTO.getOwnerId());
            if (result.isEmpty())
                throw new UserNotFoundException("Owner not found: " + productRequestDTO.getOwnerId());
            User owner = result.get();
            Product product = productRequestDTO.toModel(owner);
            productRepository.save(product);
            return "Product Created Successfully.";
        }catch (UserNotFoundException ex) {
            throw ex;
        }catch (Exception e) {
            throw e;
        }
    }

    @Transactional
    public String deleteById(int id){
        try {
            Optional<Product> result = productRepository.findById(id);
            if (result.isEmpty())
                throw new ProductNotFoundException("Product Not Found With ID: " + id);
            Product product = result.get();
            productRepository.delete(product);
            return "Product Deleted Successfully.";
        }catch (ProductNotFoundException ex) {
            throw ex;
        } catch (Exception e){
            throw e;
        }

    }

    public List<Product> getProductsByUserId(int id){

        try {
            List<Product> list = productRepository.findByOwnerId(id);

            return list;
        }catch (Exception e){
            throw e;
        }
    }




}
