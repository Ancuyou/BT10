$(document).ready(function () {
    $("#loginForm").submit(function (event) {
        event.preventDefault();

        // clear lỗi cũ
        $(".error").text("");

        $.ajax({
            url: "/auth/login",
            type: "POST",
            data: $(this).serialize(),
            success: function (response) {
                // nếu thành công → redirect
                if (response.redirectUrl) {
                    window.location.href = response.redirectUrl;
                }
            },
            error: function (xhr) {
                if (xhr.status === 400) {
                    let res = xhr.responseJSON;
                    if (res && res.errors) {
                        res.errors.forEach(e => {
                            $("#" + e.field + "Error").text(e.message);
                        });
                    }
                } else {
                    alert("Có lỗi xảy ra, vui lòng thử lại");
                }
            }
        });
    });
});
