// Hàm lấy userId từ cookie
function getUserIdFromCookie() {
    // Lấy toàn bộ cookie trong trình duyệt và tách chúng thành mảng (mỗi cookie được phân tách bởi dấu ;)
    let cookies = document.cookie.split(';');

    // Duyệt qua từng cookie trong danh sách
    for (let i = 0; i < cookies.length; i++) {
        let cookie = cookies[i].trim(); // Xóa khoảng trắng ở đầu và cuối mỗi cookie

        // Kiểm tra nếu cookie bắt đầu bằng "userCookie="
        if (cookie.startsWith("userCookie=")) {
            return cookie.split("=")[1]; // Tách và trả về giá trị của userId từ cookie
        }
    }
    return null; // Trả về null nếu không tìm thấy cookie "userCookie"
}

// Kiểm tra xem hàm có lấy đúng userId từ cookie không
console.log(getUserIdFromCookie());
console.log("hohgdwygfigwfiwgfhqfowebevewkwffbefwbb: " + getUserIdFromCookie());

function getData(productId, userId) {

    userId = getUserIdFromCookie(); // Lấy userId từ cookie

    if (!userId) {
        console.warn("Không tìm thấy userId trong cookie!");
    }
    // Lấy giá trị size
    let sizeSelect = document.getElementById("size");
    let selectedSize = sizeSelect.options[sizeSelect.selectedIndex].value;

    // Lấy giá trị color (button được chọn)
    let selectedColor = null;
    let colorButtons = document.querySelectorAll(".button-color");

    colorButtons.forEach(button => {
        if (button.classList.contains("active")) { // Kiểm tra nút nào đang được chọn
            selectedColor = button.getAttribute("id");
        }
    });

    // Kiểm tra xem đã chọn đủ thông tin chưa
    if (!selectedColor) {
        alert("Vui lòng chọn màu sắc!");
        return ;
    }

    console.log(productId)
    console.log(userId)
    console.log(selectedColor)
    console.log(selectedSize)

    addCart(productId, userId, selectedColor, selectedSize, 1)
}

function addCart(productId, userId, colorId, sizeId, check) {

    const quantity = document.getElementById('quantity_item1').value;

    userId = getUserIdFromCookie();
    if (!userId) {
        Swal.fire({
            title: "Thông báo",
            text: "Chức năng này cần phải đăng nhập",
            icon: "warning",
            showCancelButton: true,
            confirmButtonColor: "#3085d6",
            cancelButtonColor: "#d33",
            confirmButtonText: "Đăng nhập",
            cancelButtonText: "Thoát",
            timer: 3000
        }).then((result) => {
            if (result.isConfirmed) {
                window.location.href = '/login'
            }
        });

    } else {
        fetchAddCart(productId, quantity, colorId, sizeId, check)
    }
}

const fetchAddCart = (productId, quantity, colorId, sizeId, check) => {
    return fetch("/apiCart/addProductCart", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            productId: productId,
            quantity: quantity,
            colorId: colorId,
            sizeId: sizeId,
            check: check
        })
    }).then(resp => {
        Swal.fire({
            title: "Thêm thành công!",
            text: "Sản phẩm đã có trong giỏ hàng!",
            icon: "success",
            timer: 1000
        });
    })
};




