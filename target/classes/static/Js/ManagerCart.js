document.addEventListener("DOMContentLoaded", function () {
    updateAllTotalPrices(); // Gọi hàm cập nhật tổng giá khi trang tải lên

    document.querySelectorAll(".item-checkbox").forEach(checkbox => {
        checkbox.addEventListener("change", updateCartTotal);
    });


});


// Cái này của taooo
function updateQuantity(cartId, change, productVariantId) {

    console.log("CardID:" + cartId);
    console.log("prodcutVariantId:" + productVariantId);

    const quantityInput = document.getElementById("quantity_" + cartId);

    let quantity = parseInt(quantityInput.value);

    if (isNaN(quantity) || quantity < 1) {
        quantity = 1;
    }

    quantity = Math.max(1, quantity + change);
    quantityInput.value = quantity;

    updateQuantityCart(cartId, productVariantId, quantity, change)

    updateTotalPrice(cartId)

    updateCartTotal()
}

// này là fetch IPA của thằng đăng
function updateQuantityCart(cartId, productVariantId, quantity, change) {
    fetch("/apiCart/updateQuantity", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            cartId: cartId,
            productVariantId: productVariantId,
            quantity: quantity,
            check: change
        })
    })
}

//Cái này xóa nè của taoo
function deleteCartItem(cartId, itemTr) {
    Swal.fire({
        title: "Thông báo!",
        text: "Bạn có muốn xóa sản phẩm này ra khỏi giỏ hàng không",
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#3085d6",
        cancelButtonColor: "#d33",
        confirmButtonText: "Xóa",
        cancelButtonText: "Không"
    }).then((result) => {
        if (result.isConfirmed) {
            fetch("/apiCart/deleteProductCart", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    cartId: cartId
                })
            }).then(response => {

                if (response.ok) {
                    let row = itemTr.closest("tr");
                    row.remove();
                }
            });
            Swal.fire({
                title: "Thông báo!",
                text: "Bạn đã xóa sản phẩm ra khỏi giỏ hàng",
                icon: "success"
            });
        }
    });
    return true;
}




// còn lại dưới này của tao
const updateTotalPrice = (index) => {
    const priceItem = document.getElementById("priceItem_" + index);
    const quantityItem = document.getElementById("quantity_" + index);
    const totalItem = document.getElementById("toltalItem_" + index);

    if (priceItem && quantityItem && totalItem) {
        const price = parseFloat(priceItem.textContent.replace(/,/g, '')) || 0;
        const quantity = parseInt(quantityItem.value) || 0;

        const totalPrice = price * quantity;
        totalItem.textContent = totalPrice.toLocaleString() + " VND";
    }
}

const updateAllTotalPrices = () => {
    document.querySelectorAll("[id^=priceItem_]").forEach(priceElement => {
        const index = priceElement.id.split("_")[1];
        updateTotalPrice(index);
    });
};

const updateCartTotal = () => {
    let totalAmount = 0;
    document.querySelectorAll(".item-checkbox:checked").forEach(checkbox => {
        const index = checkbox.value;
        const totalItem = document.getElementById("toltalItem_" + index);

        if (totalItem) {
            totalAmount += parseFloat(totalItem.textContent.replace(/,/g, '')) || 0;
        }
    });

    document.getElementById("totalAmount").textContent = totalAmount.toLocaleString() + " VND";
};