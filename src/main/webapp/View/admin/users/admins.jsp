<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Quản trị viên" active="admins" section="Tài khoản">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Quản trị viên</h1>
            <p class="page-head__sub">Quản lý các tài khoản có quyền truy cập khu vực quản trị hệ thống.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--primary" href="${ctx}/admin/admins?action=create">
                <adm:icon name="plus" size="16" />
                <span>Thêm quản trị viên</span>
            </a>
        </div>
    </div>

    <c:if test="${not hasUsersIsActive}">
        <div class="alert alert--warning" role="status">
            <adm:icon name="alert-triangle" size="18" />
            <div class="alert__body">
                Chưa chạy migration 001 (<code class="mono">DataBase/migrations/001_users_is_active.sql</code>) — chức năng Khóa/Mở khóa tạm ẩn, các chức năng khác vẫn hoạt động bình thường.
            </div>
        </div>
    </c:if>

    <div class="card">
        <div class="toolbar">
            <form class="toolbar__filters" method="get" action="${ctx}/admin/admins">
                <c:if test="${hasUsersIsActive and status ne 'all'}">
                    <input type="hidden" name="status" value="${fn:escapeXml(status)}">
                </c:if>
                <div class="search-box">
                    <adm:icon name="search" size="15" cssClass="search-box__icon" />
                    <input class="form-control" type="search" name="q"
                           value="${fn:escapeXml(q)}"
                           placeholder="Tìm mã, username, họ tên, email..."
                           aria-label="Tìm kiếm quản trị viên">
                </div>
                <button class="btn btn--secondary btn--sm" type="submit">Tìm kiếm</button>
                <c:if test="${not empty q or (hasUsersIsActive and status ne 'all')}">
                    <a class="btn btn--ghost btn--sm" href="${ctx}/admin/admins">Đặt lại</a>
                </c:if>
            </form>

            <c:if test="${hasUsersIsActive}">
                <div class="chip-bar" role="group" aria-label="Lọc theo trạng thái">
                    <c:url var="allUrl" value="/admin/admins">
                        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
                    </c:url>
                    <c:url var="activeUrl" value="/admin/admins">
                        <c:param name="status" value="active" />
                        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
                    </c:url>
                    <c:url var="lockedUrl" value="/admin/admins">
                        <c:param name="status" value="locked" />
                        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
                    </c:url>

                    <a class="chip ${status == 'all' ? 'is-active' : ''}" href="<c:out value='${allUrl}' />">
                        <span>Tất cả</span>
                        <span class="chip__count"><c:out value="${statusCounts.total}" /></span>
                    </a>
                    <a class="chip ${status == 'active' ? 'is-active' : ''}" href="<c:out value='${activeUrl}' />">
                        <span>Hoạt động</span>
                        <span class="chip__count"><c:out value="${statusCounts.active}" /></span>
                    </a>
                    <a class="chip ${status == 'locked' ? 'is-active' : ''}" href="<c:out value='${lockedUrl}' />">
                        <span>Đã khóa</span>
                        <span class="chip__count"><c:out value="${statusCounts.locked}" /></span>
                    </a>
                </div>
            </c:if>
        </div>

        <div class="card__body card__body--flush">
            <c:choose>
                <c:when test="${empty pageResult.items}">
                    <div class="empty-state">
                        <div class="empty-state__icon">
                            <adm:icon name="shield" size="22" />
                        </div>
                        <h2 class="empty-state__title">Không tìm thấy quản trị viên nào</h2>
                        <p class="empty-state__text">
                            <c:choose>
                                <c:when test="${not empty q or (hasUsersIsActive and status ne 'all')}">
                                    Không có tài khoản quản trị viên nào khớp với bộ lọc hiện tại.
                                </c:when>
                                <c:otherwise>
                                    Chưa có tài khoản quản trị viên nào trong hệ thống.
                                </c:otherwise>
                            </c:choose>
                        </p>
                        <c:if test="${not empty q or (hasUsersIsActive and status ne 'all')}">
                            <a class="btn btn--secondary" href="${ctx}/admin/admins">Xem tất cả quản trị viên</a>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Quản trị viên</th>
                                    <th>Tên đăng nhập</th>
                                    <th>Email</th>
                                    <c:if test="${hasUsersIsActive}">
                                        <th>Trạng thái</th>
                                    </c:if>
                                    <th class="cell-actions">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageResult.items}">
                                    <c:set var="isSelf" value="${item.id == currentAdminId}" />
                                    <c:set var="isLastActiveAdmin" value="${item.active and activeAdminCount <= 1}" />

                                    <c:url var="editUrl" value="/admin/admins">
                                        <c:param name="action" value="edit" />
                                        <c:param name="id" value="${item.id}" />
                                    </c:url>
                                    <c:url var="pwdUrl" value="/admin/admins">
                                        <c:param name="action" value="password" />
                                        <c:param name="id" value="${item.id}" />
                                    </c:url>
                                    <c:url var="delUrl" value="/admin/admins">
                                        <c:param name="action" value="delete" />
                                        <c:param name="id" value="${item.id}" />
                                    </c:url>

                                    <tr class="${hasUsersIsActive and not item.active ? 'is-muted' : ''}">
                                        <td>
                                            <div class="cell-media">
                                                <span class="avatar"><c:out value="${item.initials}" /></span>
                                                <div class="cell-media__info">
                                                    <span class="cell-media__title">
                                                        <c:out value="${item.fullName}" />
                                                        <c:if test="${isSelf}">
                                                            <span class="badge badge--info badge--plain">Bạn</span>
                                                        </c:if>
                                                    </span>
                                                    <span class="cell-media__sub mono"><c:out value="${item.id}" /></span>
                                                </div>
                                            </div>
                                        </td>
                                        <td class="mono nowrap"><c:out value="${item.username}" /></td>
                                        <td><c:out value="${empty item.email ? '—' : item.email}" /></td>
                                        <c:if test="${hasUsersIsActive}">
                                            <td class="nowrap">
                                                <c:choose>
                                                    <c:when test="${item.active}">
                                                        <span class="badge badge--success">Hoạt động</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge badge--danger">Đã khóa</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </c:if>
                                        <td class="cell-actions">
                                            <details class="action-menu">
                                                <summary aria-label="Thao tác cho ${fn:escapeXml(item.username)}">
                                                    <adm:icon name="more-horizontal" size="16" />
                                                </summary>
                                                <div class="action-menu__list">
                                                    <a class="menu-item" href="<c:out value='${editUrl}' />">
                                                        <adm:icon name="edit-2" size="15" />
                                                        <span>Sửa thông tin</span>
                                                    </a>
                                                    <a class="menu-item" href="<c:out value='${pwdUrl}' />">
                                                        <adm:icon name="key" size="15" />
                                                        <span>Đổi mật khẩu</span>
                                                    </a>

                                                    <c:if test="${hasUsersIsActive}">
                                                        <div class="action-menu__divider"></div>
                                                        <c:choose>
                                                            <c:when test="${not item.active}">
                                                                <form method="post" action="${ctx}/admin/admins">
                                                                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                                                    <input type="hidden" name="action" value="unlock">
                                                                    <input type="hidden" name="id" value="${fn:escapeXml(item.id)}">
                                                                    <button type="submit" class="menu-item">
                                                                        <adm:icon name="unlock" size="15" />
                                                                        <span>Mở khóa</span>
                                                                    </button>
                                                                </form>
                                                            </c:when>
                                                            <c:when test="${isSelf}">
                                                                <button type="button" class="menu-item" disabled
                                                                        title="Không thể tự khóa tài khoản đang đăng nhập">
                                                                    <adm:icon name="lock" size="15" />
                                                                    <span>Khóa (tài khoản của bạn)</span>
                                                                </button>
                                                            </c:when>
                                                            <c:when test="${isLastActiveAdmin}">
                                                                <button type="button" class="menu-item" disabled
                                                                        title="Không thể khóa quản trị viên hoạt động cuối cùng">
                                                                    <adm:icon name="lock" size="15" />
                                                                    <span>Khóa (admin cuối cùng)</span>
                                                                </button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <form method="post" action="${ctx}/admin/admins"
                                                                      data-confirm="Khóa tài khoản quản trị viên '${fn:escapeXml(item.fullName)}' (@${fn:escapeXml(item.username)})? Tài khoản sẽ bị đăng xuất ngay ở yêu cầu kế tiếp."
                                                                      data-confirm-title="Khóa quản trị viên"
                                                                      data-confirm-ok="Khóa tài khoản"
                                                                      data-confirm-danger="true">
                                                                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                                                    <input type="hidden" name="action" value="lock">
                                                                    <input type="hidden" name="id" value="${fn:escapeXml(item.id)}">
                                                                    <button type="submit" class="menu-item">
                                                                        <adm:icon name="lock" size="15" />
                                                                        <span>Khóa tài khoản</span>
                                                                    </button>
                                                                </form>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </c:if>

                                                    <div class="action-menu__divider"></div>
                                                    <c:choose>
                                                        <c:when test="${isSelf}">
                                                            <button type="button" class="menu-item menu-item--danger" disabled
                                                                    title="Không thể tự xóa tài khoản đang đăng nhập">
                                                                <adm:icon name="trash-2" size="15" />
                                                                <span>Xóa (tài khoản của bạn)</span>
                                                            </button>
                                                        </c:when>
                                                        <c:when test="${isLastActiveAdmin}">
                                                            <button type="button" class="menu-item menu-item--danger" disabled
                                                                    title="Không thể xóa quản trị viên hoạt động cuối cùng">
                                                                <adm:icon name="trash-2" size="15" />
                                                                <span>Xóa (admin cuối cùng)</span>
                                                            </button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a class="menu-item menu-item--danger"
                                                               href="<c:out value='${delUrl}' />"
                                                               data-hard-delete
                                                               data-username="${fn:escapeXml(item.username)}"
                                                               data-fullname="${fn:escapeXml(item.fullName)}"
                                                               data-action-url="${fn:escapeXml(ctx)}/admin/admins"
                                                               data-user-id="${fn:escapeXml(item.id)}"
                                                               data-csrf="${fn:escapeXml(csrfToken)}">
                                                                <adm:icon name="trash-2" size="15" />
                                                                <span>Xóa vĩnh viễn</span>
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </details>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <c:if test="${pageResult.totalItems > 0}">
            <div class="card__footer">
                <adm:pagination result="${pageResult}" />
            </div>
        </c:if>
    </div>
</adm:layout>
