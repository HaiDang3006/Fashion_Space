document.addEventListener("DOMContentLoaded", () => {

    const btnPay = document.querySelector(".btn-pay")
    const form = document.getElementById("cartForm")

    btnPay.addEventListener("click", () => {

        // Lấy phương thức thanh toán được chọn
        const selectedPayment = document.querySelector('input[name="paymentMethod"]:checked').id;

        if (selectedPayment == "paymentCod") {
            form.action = "/payCOD"
            form.submit()
        }

        if (selectedPayment == "paymentVnpay") {
            form.action = "/submitOder"
            form.submit()
        }

        if (selectedPayment == "paymentQr") {
            const modalQr = new  bootstrap.Modal(document.getElementById("paymentModal"));
            modalQr.show()
            paymentQr()
        }
    })
});

const My_Bank = {
    BANK_ID: "MB",
    ACCOUNT_NO: "19731981200520",
    TEMPLATE: "compact"
};



function paymentQr() {
    let amount = parseInt(document.getElementById("toltall").value);

    console.log(amount)

    let check = false;
    let AMOUNTSHIP = 0;
    let TOTALAMOUNT = amount + AMOUNTSHIP;
    const orderId = document.getElementById("orderId").value;

    let DESCRIPTION = "Thanh toan don hang MAGD8386" + orderId;

    const QR = `https://img.vietqr.io/image/${My_Bank.BANK_ID}-${My_Bank.ACCOUNT_NO}-${My_Bank.TEMPLATE}.png?amount=${amount}&addInfo=${DESCRIPTION}`;

    document.querySelector(".totalAmountPay").innerText = TOTALAMOUNT + " VNĐ";
    document.querySelector(".AmountPay").innerText = amount + " VNĐ";
    document.querySelector(".amountShipPay").innerText = AMOUNTSHIP + " VNĐ";
    document.querySelector(".image-QR").src = QR;

    checkPayLoop(amount, DESCRIPTION, orderId);
}

function checkPayLoop(amount, DESCRIPTION, orderId) {
    setTimeout(async () => {
        const isPaid = await checkPay(amount, DESCRIPTION, orderId);
        if (!isPaid) {
            checkPayLoop(amount, DESCRIPTION, orderId); // Gọi lại nếu chưa thanh toán
        }
    }, 3000);
}

async function checkPay(TOTALAMOUNT, DESCRIPTION, orderId) {
    if (check) return true; // Nếu đã thanh toán, không kiểm tra nữa

        const scriptCheckPay = "https://script.google.com/macros/s/AKfycbz6-B0cF-u7mDK91IuhH_OHMBb4rRC88mNPLKlaojZ8_wWZ89XDgaAh3YTlR2TMD9bk/exec";
        const response = await fetch(scriptCheckPay);
        const dataPay = await response.json();

        const payEnd = dataPay.data[dataPay.data.length - 1];

        if (payEnd["Giá trị"] === TOTALAMOUNT && payEnd["Mô tả"].includes(DESCRIPTION)) {
            check = true;
            await fetchPay(payEnd["Mã GD"], payEnd["Mô tả"], payEnd["Giá trị"], payEnd["Ngày diễn ra"], orderId);
            return true; // Dừng kiểm tra
        }
    return false; // Tiếp tục kiểm tra nếu chưa thanh toán
}


function fetchPay(MaGD, MoTa, Gia, Ngay, orderId) {
    const cartIdDelete = document.getElementById("idCartDelete").value;

    console.log("hhhhhhh" + cartIdDelete);

    fetch("/apiPay/vietQr", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            transactionCode: MaGD,
            price: Gia,
            payDate: Ngay,
            bankCode: MoTa,
            reponseCode: "00",
            orderId: orderId,
            cartIdDelete: cartIdDelete
        })
    })

        .then(check => {
            if (check == "true") {
                Swal.fire({
                    position: "center-center",
                    icon: "success",
                    title: "Đã thanh toán thành công !",
                    showConfirmButton: false,
                    timer: 1800
                });
                setTimeout(() => {

                    const params = new URLSearchParams({
                        vnp_Amount: Gia,
                        vnp_TxnRef: MaGD,
                        vnp_BankCode: MoTa,
                        vnp_ResponseCode: "00",
                    });

                    const url = `http://localhost:8080/paySuccess?${params.oString()}`;

                    window.location.href = url

                }, 2300);

            } else {
                Swal.fire({
                    title: "Lỗi trong ajax hay service gì đó",
                    text: "Lỗi chỗ POST AJAX boolean check",
                    icon: "error"
                });
            }
        });
}



