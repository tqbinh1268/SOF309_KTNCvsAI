<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Poly Coffee - Đăng Ký</title>
    <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background-color: #f8fafc; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; }
        .card { background: white; padding: 32px; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1); width: 100%; max-width: 440px; box-sizing: border-box; }
        h2 { margin-top: 0; color: #1e293b; text-align: center; }
        .form-group { margin-bottom: 14px; }
        label { display: block; margin-bottom: 5px; font-weight: 500; color: #475569; font-size: 14px; }
        input { width: 100%; padding: 9px 12px; border: 1px solid #cbd5e1; border-radius: 6px; box-sizing: border-box; font-size: 14px; }
        button { width: 100%; padding: 12px; background-color: #ea580c; color: white; border: none; border-radius: 6px; font-weight: 600; font-size: 16px; cursor: pointer; }
        button:hover { background-color: #c2410c; }
        .alert { padding: 12px; border-radius: 6px; margin-bottom: 14px; font-size: 14px; }
        .alert-danger { background-color: #fee2e2; color: #991b1b; border: 1px solid #f87171; }
        .alert-success { background-color: #dcfce7; color: #166534; border: 1px solid #4ade80; }
        .footer-link { margin-top: 14px; text-align: center; font-size: 14px; color: #475569; }
        .footer-link a { color: #ea580c; font-weight: 600; text-decoration: none; }
    </style>
</head>
<body>
    <div class="card">
        <h2>☕ Tạo Tài Khoản Mới</h2>

        <div id="error-message" class="alert alert-danger" style="${not empty errorMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${errorMessage}" />
        </div>
        <div id="success-message" class="alert alert-success" style="${not empty successMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${successMessage}" />
        </div>

        <form id="register-form" method="post" action="${pageContext.request.contextPath}/register" novalidate>
            <div class="form-group">
                <label for="fullname">Họ và tên</label>
                <input type="text" id="fullname" name="fullname" value="<c:out value='${fullname}'/>" placeholder="Trần Quang Bình">
            </div>
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" value="<c:out value='${username}'/>" placeholder="binhtq7">
            </div>
            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" placeholder="Tối thiểu 6 ký tự">
            </div>
            <div class="form-group">
                <label for="confirmPassword">Xác nhận mật khẩu</label>
                <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Nhập lại mật khẩu">
            </div>
            <div class="form-group">
                <label for="phone">Số điện thoại</label>
                <input type="text" id="phone" name="phone" value="<c:out value='${phone}'/>" placeholder="0901234567">
            </div>
            <button type="submit" id="btn-register">Đăng Ký</button>
        </form>

        <div class="footer-link">
            Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập ngay</a>
        </div>
    </div>
</body>
</html>
