package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.entity.Product;
import com.echo.dotmart.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/products")
@CrossOrigin(origins = "*")
public class AdminProductController {

    @Autowired
    private ProductRepository productRepository; // 跨包调用主商城的 Repository
    
    // 将原本只查列表的方法，改为同时支持“查列表”和“查详情”
    @GetMapping
    public ApiResponse<?> getProducts(@RequestParam(required = false) Long id) {
        // 如果前端传了 ID，说明是点击了“修改”按钮，要查询单条回显
        if (id != null) {
            Product product = productRepository.findById(id).orElse(null);
            if (product != null) {
                return ApiResponse.success("获取成功", product);
            }
            return ApiResponse.error("商品不存在");
        }

        // 否则就是正常获取整个商品列表
        List<Product> products = productRepository.findAll();
        return ApiResponse.success("获取成功", products);
    }

    // 保存和修改商品
    @PostMapping
    public ApiResponse<Boolean> saveProduct(
            @RequestParam("action") String action,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "subTitle", required = false) String subTitle,
            @RequestParam(value = "price", required = false) java.math.BigDecimal price,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {

        try {
            Product product;

            // 判断是新增还是修改
            if ("update".equals(action) && id != null) {
                product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("商品不存在"));
            } else if ("add".equals(action)) {
                product = new Product();
            } else {
                return ApiResponse.error("未知操作");
            }

            // 更新基础字段
            if (categoryId != null) product.setCategoryId(categoryId);
            if (title != null) product.setTitle(title);
            if (subTitle != null) product.setSubTitle(subTitle);
            if (price != null) product.setPrice(price);
            if (stock != null) product.setStockQuantity(stock);
            if (description != null) product.setDescription(description);

            // 处理图片上传
            if (imageFile != null && !imageFile.isEmpty()) {
                // 生成唯一文件名，防止重名覆盖
                String fileName = UUID.randomUUID().toString().replace("-", "") + "_" + imageFile.getOriginalFilename();

                // 拼接你在 WebMvcConfigurer 中配置的 Mac 本地绝对路径
                String savePath = "/dotmart_uploads/product/" + fileName;
                File dest = new File(savePath);

                // 如果目录不存在则自动创建
                if (!dest.getParentFile().exists()) {
                    dest.getParentFile().mkdirs();
                }

                // 保存文件到本地磁盘
                imageFile.transferTo(dest);

                // 数据库中只存相对路径
                product.setMainImageUrl("/uploads/product/" + fileName);
            }

            // 保存到数据库
            productRepository.save(product);
            return ApiResponse.success("商品保存成功", true);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("保存失败: " + e.getMessage());
        }
    }

    @DeleteMapping
    public ApiResponse<Boolean> deleteProduct(@RequestParam("id") Long id) {
        try {
            if (productRepository.existsById(id)) {
                productRepository.deleteById(id);
                return ApiResponse.success("商品已删除", true);
            }
            return ApiResponse.error("删除失败，商品不存在");
        } catch (Exception e) {
            return ApiResponse.error("系统错误: 存在外键关联等原因无法删除");
        }
    }

}