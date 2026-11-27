<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Poly Coffee - Quản Lý Sản Phẩm</title>
    <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background-color: #f8fafc; margin: 0; padding: 24px; }
        .container { max-width: 900px; margin: 0 auto; background: white; padding: 28px; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1); }
        .header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 8px; }
        h2 { margin: 0; color: #1e293b; }
        .user-badge { font-size: 14px; color: #475569; }
        .user-badge a { color: #ea580c; text-decoration: none; font-weight: 600; margin-left: 8px; }
        .form-row { display: flex; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
        .form-row input, .form-row select { padding: 10px 12px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; flex: 1; min-width: 140px; }
        .form-row button { padding: 10px 20px; background-color: #ea580c; color: white; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; }
        table { width: 100%; border-collapse: collapse; margin-top: 16px; }
        th, td { padding: 12px 14px; text-align: left; border-bottom: 1px solid #e2e8f0; font-size: 14px; }
        th { background-color: #f1f5f9; color: #475569; font-weight: 600; }
        .btn-delete { padding: 6px 12px; background-color: #ef4444; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .alert { padding: 12px; border-radius: 6px; margin-bottom: 14px; font-size: 14px; }
        .alert-danger { background-color: #fee2e2; color: #991b1b; border: 1px solid #f87171; }
        .alert-success { background-color: #dcfce7; color: #166534; border: 1px solid #4ade80; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header-bar">
            <h2>☕ Quản Lý Danh Sách Sản Phẩm Poly Coffee</h2>
            <div class="user-badge">
                <c:if test="${not empty sessionScope.currentUser}">
                    Xin chào, <strong><c:out value="${sessionScope.currentUser.fullname}" /></strong>
                </c:if>
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a> |
                <a href="${pageContext.request.contextPath}/register">Đăng ký</a>
            </div>
        </div>

        <div id="error-message" class="alert alert-danger" style="${not empty errorMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${errorMessage}" />
        </div>
        <div id="success-message" class="alert alert-success" style="${not empty successMessage ? 'display:block;' : 'display:none;'}">
            <c:out value="${successMessage}" />
        </div>

        <form id="product-form" method="post" action="${pageContext.request.contextPath}/products" novalidate>
            <div class="form-row">
                <input type="text" id="name" name="name" placeholder="Tên sản phẩm (VD: Cà phê sữa)">
                <input type="number" id="price" name="price" placeholder="Đơn giá (VNĐ)" step="1000">
                <input type="number" id="quantity" name="quantity" placeholder="Số lượng">
                <select id="category" name="category">
                    <option value="Coffee">Coffee</option>
                    <option value="Tea">Tea</option>
                    <option value="Freeze">Freeze</option>
                </select>
                <button type="submit" id="btn-add-product">+ Thêm Mới</button>
            </div>
        </form>

        <table id="product-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên Món</th>
                    <th>Đơn Giá</th>
                    <th>Số Lượng</th>
                    <th>Danh Mục</th>
                    <th>Thao Tác</th>
                </tr>
            </thead>
            <tbody id="product-list">
                <c:forEach var="p" items="${products}">
                    <tr>
                        <td>${p.id}</td>
                        <td><c:out value="${p.name}" /></td>
                        <td><fmt:formatNumber value="${p.price}" maxFractionDigits="0" /> đ</td>
                        <td>${p.quantity}</td>
                        <td><c:out value="${p.category}" /></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/products" style="margin:0;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${p.id}">
                                <button type="submit" class="btn-delete">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</body>
</html>
