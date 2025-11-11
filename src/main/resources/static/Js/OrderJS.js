const statusOrder = (idOrder, status, btn) => {
    const actions = {
        huy: "Bạn có muốn hủy đơn hàng không?",
        daNhan: "Bạn đã nhận được hàng?",
        traHang: "Bạn có chắc muốn xóa đơn hàng này?"
    };

    const text = actions[btn] || "Bạn có muốn thực hiện thao tác này không?";

    Swal.fire({
        title: "Thông báo!",
        text: text,
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#3085d6",
        cancelButtonColor: "#d33",
        confirmButtonText: "Xác nhận",
        cancelButtonText: "Thoát"
    }) .then((result) => {
        if (result.isConfirmed) {

            const url = `http://localhost:8080/cancelOrder?id=${idOrder}&status=${status}`;

            const urlCheck = `http://localhost:8080/apiCart/check?id=${idOrder}`;

            fetch(urlCheck, {
                method: "POST",
            }).then(response => response.text())
                .then(statusOrder => {

                    if (status == "Success") { // sai cho nut da nhan hang
                        window.location.href = url
                        return;
                    }

                    if (statusOrder == "Confirm") { // sai cho nut huy de check don hang da duoc admin xac nhan  chuaw
                        Swal.fire({
                            icon: "error",
                            title: "Đơn hàng đã được xác nhận",
                            text: "hãy đợi shipper giao hàng nhé!",
                        });

                    } else { // neu chua dc xac nhan thi xoa
                        window.location.href = url
                        return;
                    }
                })
        }
    });
}



