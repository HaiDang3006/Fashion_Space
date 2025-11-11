package org.example.Fashion_Store.Sevice;

import jakarta.servlet.http.HttpServletRequest;
import org.example.Fashion_Store.Beans.*;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    ColorJpa colorJpa;

    @Autowired
    SizeJPA sizeJPA;

    @Autowired
    CategoryJPA categoryJPA;

    @Autowired
    ImageService imageService;

    @Autowired
    UserSevice userSevice;

    @Autowired
    ImageJpa imageJpa;

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    ProductJPA productJPA;

    @Autowired
    ColorJpa colorJPA;

    public Product findById(int id) {
        return productJPA.findById(id);
    }

    public Page<Object[]> findAll(Pageable pageable) {
        return productJPA.listProduct(pageable);
    }

    public Map<String, Object> getHomeData(int page, int size, SeachClientBeans searchClientBean, HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Object[]> products = this.listProductViewClient(pageable, searchClientBean, request);

        List<Object[]> categoryObject = categoryJPA.top4CategoryBySales();

        List<Category> categoryList = categoryObject.stream().map(item -> {
            Category c = new Category();
            c.setId((Integer) item[0]);
            c.setName((String) item[1]);
            c.setImage((String) item[2]);
            c.setActived((Boolean) item[3]);
            return c;
        }).collect(Collectors.toList());

        return Map.of(
                "products", products,
                "categoryList", categoryList,
                "sizes", sizeJPA.findAll(),
                "colors", colorJPA.findAll(),
                "categories", categoryJPA.findAll(),
                "top8BestSellingProducts", productJPA.top8BestSellingProducts()
        );
    }
    @Transactional
    public String saveProduct(ProductBeans productBeans) {
        try{
            List<Product> products = productJPA.findByName(productBeans.getName()); // bắt trungf tên sản phẩm
            if(products.size() > 0){
                return "Tên sản phẩm đã tồn tại !!!";
            }

            List<String> fileNames = imageService.saveImages(productBeans.getImages()); // lưu các hình ảnh và nhận về tên các hình
            if(fileNames == null){
                return "imgae err";
            }

            Category category = categoryJPA.findById(productBeans.getCategory()).orElse(null); // tìm danh mục để thêm vào product
            if (category == null) {
                return "Danh mục không tồn tại !!!";
            }

            Product product = new Product(); // tạo mới product để chuyển dữ liệu từ bean sang entity
            product.setName(productBeans.getName());
            product.setDescription(productBeans.getDescription());
            product.setActived(productBeans.isActived());
            product.setCategory(category);

            Color color = colorJpa.findById(productBeans.getColor()).orElse(null); // tìm màu để thêm vào productVariant
            if (color == null) {
                return "Màu không tồn tại !!!";
            }

            Size size = sizeJPA.findById(productBeans.getSize()).orElse(null); // tìm size để thêm vào productVariant
            if (size == null) {
                return "Size không tồn tại !!!";
            }

            ProductVariants productVariants = new ProductVariants(); // tạo mới productVariant để chuyển dữ liệu từ bean sang entity
            productVariants.setActived(true);
            productVariants.setColor(color);
            productVariants.setSize(size);
            productVariants.setPrice(productBeans.getPrice());
            productVariants.setQuantity(productBeans.getQuantity());
            productVariants.setProduct(product);

            // chuyển hình từ kiểu List<String> sanng kiểu List<image> để có thể lưu vào database
            List<Image> images = new ArrayList<>();
            for (String fileName : fileNames) {
                Image image = new Image();
                image.setImg(fileName);
                image.setProduct(product); // Gán sản phẩm cho ảnh
                images.add(image);
            }

            productJPA.save(product); // lưu sản phẩm trước để có id lưu những thứ khác
            productVariantJPA.save(productVariants); // lưu biến thể, vì khi thêm 1 sản phẩm phải có ít nhất 1 biến thể
            imageJpa.saveAll(images); // lưu các hình ảnh sản phẩm vào db

        } catch (Exception e) {
            e.printStackTrace();
            return "Lưu thông tin thất bại!!!";
        }
        return null;
    }

    @Transactional
    public String updateProduct(ProductBeans productBeans) {
        try{
            // tìm sản phẩm theo id
            Product product = productJPA.findById(productBeans.getId().get()).orElse(null);
            //tìm biến thể theo id
            ProductVariants productVariants = productVariantJPA.findProductVariantsByIdProduct(productBeans.getId().get());

            // bắt trungf tên sản phẩm nhưng trong trường hợp cập nhật
            List<Product> products = productJPA.findByNameAndId(productBeans.getName(), productBeans.getId().get());
            if(products.size() > 0){
                return "Tên sản phẩm đã tồn tại !!!";
            }

            List<String> fileNames = new ArrayList<>();
            if(productBeans.getImages().size() > 0){ // nếu lớn hơn 0 là có thêm ảnh
                fileNames = imageService.saveImages(productBeans.getImages()); // lưu các hình ảnh và nhận về tên các hình
                if(fileNames == null){
                    return "imgae err";
                }
            }

            Category category = categoryJPA.findById(productBeans.getCategory()).orElse(null); // tìm danh mục để thêm vào product
            if (category == null) {
                return "Danh mục không tồn tại !!!";
            }

            // set dữ liệu vào sản phẩm đã được tìm ở trên
            product.setName(productBeans.getName());
            product.setDescription(productBeans.getDescription());
            product.setActived(productBeans.isActived());
            product.setCategory(category);

            Color color = colorJpa.findById(productBeans.getColor()).orElse(null); // tìm màu để thêm vào productVariant
            if (color == null) {
                return "Màu không tồn tại !!!";
            }

            Size size = sizeJPA.findById(productBeans.getSize()).orElse(null); // tìm size để thêm vào productVariant
            if (size == null) {
                return "Size không tồn tại !!!";
            }

            productVariants.setActived(true);
            productVariants.setColor(color);
            productVariants.setSize(size);
            productVariants.setPrice(productBeans.getPrice());
            productVariants.setQuantity(productBeans.getQuantity());
            productVariants.setProduct(product);

            // chuyển hình từ kiểu List<String> sanng kiểu List<image> để có thể lưu vào database
            List<Image> images = new ArrayList<>();
            // kiểm tra xem có thêm hình mới không, nếu có thì thêm vào bảng image
            if(fileNames.size() > 0){
                for (String fileName : fileNames) {
                    Image image = new Image();
                    image.setImg(fileName);
                    image.setProduct(product); // Gán sản phẩm cho ảnh
                    images.add(image);
                }
            }


            productJPA.save(product); // lưu sản phẩm trước để có id lưu những thứ khác
            productVariantJPA.save(productVariants); // lưu biến thể, vì khi thêm 1 sản phẩm phải có ít nhất 1 biến thể
            // nếu có hình mới thì lưu vào bảng
            if(images.size() > 0){
                imageJpa.saveAll(images); // lưu các hình ảnh sản phẩm vào db
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Lưu thông tin thất bại!!!";
        }
        return null;
    }

    public Page<Object[]> listProductViewClient(Pageable pageable, SeachClientBeans searchClientBean, HttpServletRequest request) {
        String name = searchClientBean.getName();
        if (name == null || name.trim().isEmpty()) {
            name = null;
        }

        int categoryId = searchClientBean.getCategoryId();
        int colorId = searchClientBean.getColorId();
        int sizeId = searchClientBean.getSizeId();
        int firstPrice = searchClientBean.getFirstPrice();
        int lastPrice = searchClientBean.getLastPrice();
        if (lastPrice == 0) {
            lastPrice = 1_000_000_000;
        }

        Integer userId = null;
        Optional<User> optionalUser = userSevice.getUserFromCookie(request);
        if (optionalUser.isPresent()) {
            userId = optionalUser.get().getId();
        }

        int pageNumber = pageable.getPageNumber() + 1;
        int pageSize = pageable.getPageSize();

        List<Object[]> resultList = productJPA.listProductViewClient(
                userId,
                name,
                categoryId,
                colorId,
                sizeId,
                firstPrice,
                lastPrice,
                pageNumber,
                pageSize
        );

        long totalElements = 0;
        if (!resultList.isEmpty()) {
            Object[] firstRow = resultList.get(0);
            Object countValue = firstRow[firstRow.length - 1];
            if (countValue instanceof Number) {
                totalElements = ((Number) countValue).longValue();
            }
        }

        return new PageImpl<>(resultList, pageable, totalElements);
    }



}
