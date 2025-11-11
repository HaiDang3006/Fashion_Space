
document.addEventListener("DOMContentLoaded", function () {
    const buttons = document.querySelectorAll(".button-color");

    buttons.forEach(button => {
        button.addEventListener("click", function () {
            // Reset viền của tất cả nút về mặc định
            buttons.forEach(btn => btn.style.border = "1px solid black");

            // Thay đổi viền của button được click
            this.style.border = "2px solid red";
        });
    });
});

const changeData = (optionId, productId) => {
    fetchGetSizeByColor(optionId, productId)
}

const fetchGetSizeByColor= (colorId, productId) => {

    console.log("Gửi yêu cầu với:");
    console.log("ProductID:", productId);
    console.log("OptionID:", colorId);

    fetch("/apiDetail/ProductVariantDetail", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            optionId: colorId,
            productId: productId
        })
    }).then(response => {
        console.log("Trạng thái phản hồi:", response.status);
        return response.json();
    }).then(data => {
        let selectBox = document.getElementById('size');
        selectBox.innerHTML = ''; // Xóa danh sách cũ

        data.forEach(item => {
            let option = document.createElement('option');
            option.value = item[0];  // ID
            option.innerText = item[1]; // Name (Size)
            selectBox.appendChild(option);
        });

    }).catch(error => console.error('Lỗi:', error));

};

document.addEventListener("DOMContentLoaded", function () {
    // Lấy tất cả nút tăng và giảm số lượng
    const decreaseButtons = document.querySelectorAll(".btn-decrease");
    const increaseButtons = document.querySelectorAll(".btn-increase");

    // Xử lý giảm số lượng
    decreaseButtons.forEach(button => {
        button.addEventListener("click", function () {
            let dataId = this.getAttribute("data-id"); // Lấy ID của sản phẩm
            let quantityInput = document.getElementById(`quantity_${dataId}`); // Tìm ô input tương ứng

            let currentValue = parseInt(quantityInput.value); // Chuyển giá trị về số nguyên
            if (currentValue > 1) {
                quantityInput.value = currentValue - 1; // Giảm số lượng
            }
        });
    });

    // Xử lý tăng số lượng
    increaseButtons.forEach(button => {
        button.addEventListener("click", function () {
            let dataId = this.getAttribute("data-id");
            let quantityInput = document.getElementById(`quantity_${dataId}`);

            let currentValue = parseInt(quantityInput.value);
            quantityInput.value = currentValue + 1; // Tăng số lượng
        });
    });
});

