function handleAddressSelection() {
    const radioButtons = document.querySelectorAll("input[name='addressCheck']");
    const view = document.getElementById("address-box");
    const saveButton = document.getElementById("saveAddress");

    let selectedAddress = null;

    // Lắng nghe sự kiện thay đổi của radio button
    radioButtons.forEach(radio => {
        radio.addEventListener("change", (event) => {
            if (event.target.checked) {
                selectedAddress = {
                    name: event.target.dataset.bsName,
                    phone: event.target.dataset.bsPhone,
                    address: event.target.dataset.bsAddress
                };

                console.log("Đã chọn địa chỉ:", selectedAddress);
            }
        });
    });

    // Khi bấm nút "Lưu", cập nhật giao diện
    saveButton.addEventListener("click", () => {
        view.innerHTML = `
            <div class="row align-items-center">
                <div class="col-md-3">
                    <strong id="nameData">${selectedAddress.name}</strong><br>
                    <strong id="phoneData">${selectedAddress.phone}</strong>
                </div>
                <div class="col-md-6">
                    <span id="addressData">${selectedAddress.address}</span>
                </div>
                <div class="col-md-2 d-flex align-items-center justify-content-end">
                    <a href="#" class="change-link" data-bs-toggle="modal" data-bs-target="#addressModal">Thay Đổi</a>
                </div>
            </div>
        `;

        //     gan id adress vao input hiden
        document.getElementById("addressPay").value = selectedAddress.address

        const modal = bootstrap.Modal.getInstance(document.getElementById("addressModal"));
        modal.hide();
    });


}

// Gọi hàm sau khi trang tải xong
document.addEventListener("DOMContentLoaded", () => {
    ListAddress();
});


const addAddress = () => {
    const phone = document.getElementById("phoneAdress").value;
    const name = document.getElementById("nameAdress").value;
    const address = document.getElementById("address").value;

    const params = new URLSearchParams({
        name: name,
        phone: phone,
        address: address,
        default: true
    });

    fetch(`http://localhost:8080/address?${params.toString()}`, {
        method: "POST",
    })
        .then(() => {
            // Ẩn modal sau khi thêm địa chỉ
            const modal = bootstrap.Modal.getInstance(document.getElementById("exampleModalToggle2"));
            modal.hide();

            const view = document.getElementById("address-box")

            view.innerHTML =`
                <div class="row align-items-center"">
                <div class="col-md-3">
                    <strong id="nameData" >${name}</strong><br>
                    <strong id="phoneData" >${phone}</strong>
                </div>
                <div class="col-md-6">
                    <span id="addressData" >${address}</span>
                </div>
        
                <div class="col-md-2 d-flex align-items-center justify-content-end">
                    <a href="#" class="change-link" data-bs-toggle="modal" data-bs-target="#addressModal">Thay Đổi</a>
                    </div>
                </div>
               `
            ListAddress();
        })
        .catch(error => console.error("Lỗi khi thêm địa chỉ:", error));
};

/**
 * Hàm lấy danh sách địa chỉ từ API
 */
function ListAddress() {
    fetch("http://localhost:8080/apiCart/findAddressByUser", {
        method: "POST",
        credentials: "same-origin"
    })
        .then(resp => resp.json())
        .then(data => {
            console.log("Dữ liệu API trả về:", data);

            const view = document.getElementById("listAddressModal");
            view.innerHTML = "";

            if (!Array.isArray(data) || data.length === 0) {
                view.innerHTML = `<p class="text-muted">Không có địa chỉ nào.</p>`;
                return;
            }

            let htmlContent = "";
            let defaultAddress = null;

            data.forEach((address, index) => {
                console.log(`📝 Đối tượng ${index + 1}:`, address);

                // Nếu địa chỉ là mặc định, lưu lại để sử dụng sau
                if (address.default) {
                    defaultAddress = {
                        id: address.id,
                        name: address.name,
                        phone: address.phone,
                        address: address.address
                    };
                }

                htmlContent += `
                <label class="list-group-item d-flex justify-content-between align-items-center">
                    <div>
                        <input class="form-check-input me-2" data-bs-name="${address.name}" data-bs-phone="${address.phone}" data-bs-address="${address.address}"
                        data-bs-idAddress="${address.id}"
                         type="radio" name="addressCheck" value="${address.id}" id="addressId_${address.id}" ${address.default ? "checked" : ""}>
                        <strong>${address.name}</strong> - ${address.phone}
                        <br>
                        <small>${address.address}</small>
                        <br>
                        ${address.default ? '<span class="badge bg-danger">Mặc định</span>' : ''}
                    </div>
                </label>
            `;
            });

            view.innerHTML = htmlContent;

            // Gán lại sự kiện chọn radio sau khi danh sách địa chỉ được cập nhật
            handleAddressSelection();

            // Nếu có địa chỉ mặc định, hiển thị nó trên giao diện
            if (defaultAddress) {
                document.getElementById("address-box").innerHTML = `
                <div class="row align-items-center">
                    <div class="col-md-3">
                        <strong id="nameData">${defaultAddress.name}</strong><br>
                        <strong id="phoneData">${defaultAddress.phone}</strong>
                    </div>
                    <div class="col-md-6">
                        <span id="addressData">${defaultAddress.address}</span>
                    </div>
                    <div class="col-md-2 d-flex align-items-center justify-content-end">
                        <a href="#" class="change-link" data-bs-toggle="modal" data-bs-target="#addressModal">Thay Đổi</a>
                    </div>
                </div>
            `;
            }
        })
}
