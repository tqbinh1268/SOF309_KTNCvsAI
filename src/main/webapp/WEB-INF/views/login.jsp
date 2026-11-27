<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Poly Coffee - Đăng Nhập</title>
    <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background-color: #f8fafc; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; }
        .card { background: white; padding: 32px; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1); width: 100%; max-width: 400px; box-sizing: border-box; }
        h2 { margin-top: 0; color: #1e293b; text-align: center; }
        .form-group { margin-bottom: 16px; }
        label { display: block; margin-bottom: 6px; font-weight: 500; color: #475569; }
        input { width: 100%; padding: 10px 12px; border: 1px solid #cbd5e1; border-radius: 6px; box-sizing: border-box; font-size: 14px; }
        button { width: 100%; padding: 12px; background-color: #ea580c; color: white; border: none; border-radius: 6px; font-weight: 600; font-size: 16px; cursor: pointer; }
        button:hover { background-color: #c2410c; }
        .alert { padding: 12px; border-radius: 6px; margin-bottom: 16px; font-size: 14px; }
        .alert-danger { background-color: #fee2e2; color: #991b1b; border: 1px solid #f87171; }
        .alert-success { background-color: #dcfce7; color: #166534; border: 1px solid #4ade80; }
        .footer-link { margin-top: 14px; text-align: center; font-size: 14px; color: #475569; }
        .footer-link a { color: #ea580c; font-weight: 600; text-decoration: none; }
    </style>
</head>
<body>
    <div class="card">
        <h2>☕ Poly Coffee Login</h2>

        <div id="error-message" class="alert alert-danger" style="${not empty errorMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${errorMessage}" />
        </div>
        <div id="success-message" class="alert alert-success" style="${not empty successMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${successMessage}" />
        </div>

        <form id="login-form" method="post" action="${pageContext.request.contextPath}/login" novalidate>
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" value="<c:out value='${username}'/>" placeholder="Nhập username...">
            </div>
            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" placeholder="Nhập mật khẩu...">
            </div>
            <button type="submit" id="btn-login">Đăng Nhập</button>
        </form>

        <div class="footer-link">
            Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
        </div>
    </div>

    <c:if test="${redirectToProducts}">
        <script>
            setTimeout(function () {
                window.location.href = '${pageContext.request.contextPath}/products';
            }, 1200);
        </script>
    </c:if>
</body>
</html>
