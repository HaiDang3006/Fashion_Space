package org.example.Fashion_Store.Sevice;

import org.springframework.transaction.annotation.Transactional;
import org.example.Fashion_Store.Beans.CategoryBeans;
import org.example.Fashion_Store.Jpas.CategoryJPA;
import org.example.Fashion_Store.Model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    CategoryJPA categoryJPA;

    public Page<Category> getAllCategories(Pageable pageable) {
        return categoryJPA.findAll(pageable);
    }
    public Category getCategoryById(int id) {
        return categoryJPA.findById(id).orElse(null);
    }

    @Transactional //Dùng @Transactional để đảm bảo nếu lỗi xảy ra ở bất kỳ bước nào, tất cả dữ liệu đều rollback
    public String saveCategory(CategoryBeans categoryBeans) {
        try{
            Category category;
            // nếu là cập nhật thì id của categoryBeans sẽ lớn hơn 0
            if(categoryBeans.getId() > 0) {
                // kiểm tra xem có trùng tên danh mục không
                List<Category> categoryList = categoryJPA.findByNameAndId(categoryBeans.getName(), categoryBeans.getId());
                if (categoryList.size() > 0) {
                    return "Tên danh mục đã tồn tại!!!";
                }

                // tìm category từ id để lấy thông tin cũ
                category = categoryJPA.findById(categoryBeans.getId()).orElse(null);
                // nếu null là không tồn tại category
                if (category == null) {
                    throw new RuntimeException("Danh mục không tồn tại!");
                }
            }else {
                // kiểm tra xem có trùng tên danh mục không
                List<Category> categoryList = categoryJPA.findByName(categoryBeans.getName());
                if (categoryList.size() > 0) {
                    return "Tên danh mục đã tồn tại!!!";
                }
                category = new Category();
            }
            // set các dữ liệu mới vào
            category.setName(categoryBeans.getName());
            category.setActived(categoryBeans.isActived());

            categoryJPA.save(category); // JPA sẽ t động kiểm tra nếu category đã có r thì nó sẽ cập nhật, ngược lại là thêm mới
        }catch (Exception e){

            return "Có lỗi khi thức hiện thao tác!";

        }
        return null;
    }
}
