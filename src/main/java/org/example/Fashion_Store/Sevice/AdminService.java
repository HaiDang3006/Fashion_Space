package org.example.Fashion_Store.Sevice;

import org.example.Fashion_Store.Jpas.OderJpa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {
    @Autowired
    OderJpa orderJPA;

    public List<Object[]> lineChart(String firstDate, String lastDate){
        // biểu đồ đường
        List<Object[]> lineChart = new ArrayList<>(); // Danh sách để chứa dữ liệu từng tháng/năm
        if(firstDate.equals("") && lastDate.equals("")) { // nếu cả 2 đều rỗng thì lấy dữ liệu của năm hiện tại
            lineChart = orderJPA.lineChart();
        } else if (firstDate.equals("") && !lastDate.equals("")) { // nếu chỉ chọn ngày kết thúc thì lấy ngày từ hóa đơn có ngày nhỏ nhất
            String first = orderJPA.firstYear();
            lineChart = orderJPA.lineChartByTime(first, lastDate);
        } else if (!firstDate.equals("") && lastDate.equals("")) { // nếu chỉ chọn ngày bắt đầu thì lấy ngày hiện tại
            String last = LocalDate.now().toString();
            lineChart = orderJPA.lineChartByTime(firstDate, last);
        }else {
            lineChart = orderJPA.lineChartByTime(firstDate, lastDate); // nếu nhập đầy đủ thì truyền nó vào
        }
        return lineChart;
    }

    public List<Object[]> bestSaler(){
        // sản phẩm bán chạy nhất
        List<Object[]> countProduct = orderJPA.countProduct(); // tìm 2 sản phẩm variant có lượt mua nhiều nhất
        List<Object[]> bestSaler = new ArrayList<>(); // danh sách chứa thông tin đầy đủ
        // chạy vòng lặp để tìm thông tin của sản phẩm
        for (Object[] row : countProduct) {
            // tìm thông tin sản phẩm từ id của variant
            List<Object[]> findColorAndSizeByProductVariant = orderJPA.findColorAndSizeByProductVariant((Integer) row[1]);
            // Thêm số lượng bán vào từng sản phẩm trong
            for (Object[] row1 : findColorAndSizeByProductVariant) {
                Object[] objects = new Object[row1.length + 1]; // Tạo mảng mới lớn hơn 1 phần tử
                System.arraycopy(row1, 0, objects, 0, row1.length); // Copy dữ liệu cũ
                objects[objects.length - 1] = row[2];  // Thêm số lượng bán vào cuối
                bestSaler.add(objects);
            }
        }
        return bestSaler;
    }
}
