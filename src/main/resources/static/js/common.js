/* =====================================================================
 * common.js - tiện ích dùng chung cho mọi trang
 *   - url(), imgSrc(), esc(), money(), fmtDate(), notify()
 *   - ajax(): bọc $.ajax thành Promise, lỗi trả về Error có sẵn thông báo tiếng Việt
 *   - gql(): gọi GraphQL (POST /apis/graphql)
 *   - uploadFile(): upload ảnh, trả về tên file (dùng cho chế độ GraphQL)
 *   - renderPager(): vẽ thanh phân trang Bootstrap
 * ===================================================================== */

/** Ghép contextPath + đường dẫn: url('api/category') -> '/api/category' */
function url(path) {
    var base = (window.contextPath || '/').replace(/\/+$/, '');
    return base + '/' + String(path).replace(/^\/+/, '');
}

/** Escape HTML để chèn dữ liệu từ server vào chuỗi HTML an toàn (chống XSS) */
function esc(s) {
    return String(s === null || s === undefined ? '' : s).replace(/[&<>"']/g, function (c) {
        return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
}

/** Link ảnh: có tên file -> /images/{tên}, không có -> ảnh mặc định */
function imgSrc(name) {
    return name ? url('images/' + encodeURIComponent(name)) : url('img/no-image.svg');
}

function money(v) {
    return Number(v || 0).toLocaleString('vi-VN') + ' ₫';
}

function fmtDate(v) {
    if (!v) { return ''; }
    var d = new Date(v);
    return isNaN(d.getTime()) ? '' : d.toLocaleString('vi-VN');
}

/** Thông báo nổi góc phải, tự tắt sau vài giây. type: success | danger | warning | info */
function notify(message, type) {
    type = type || 'success';
    var $box = $('#toastBox');
    if ($box.length === 0) {
        $box = $('<div id="toastBox"></div>').appendTo('body');
    }
    var $t = $('<div class="alert alert-' + type + ' alert-dismissible shadow-sm py-2 mb-2" role="alert">' +
        esc(message) + '<button type="button" class="btn-close py-2" data-bs-dismiss="alert"></button></div>');
    $box.append($t);
    setTimeout(function () { $t.fadeOut(300, function () { $t.remove(); }); }, type === 'danger' ? 6000 : 3000);
}

/** Lấy nội dung lỗi từ jqXHR: ưu tiên message JSON do server trả về */
function xhrMessage(xhr) {
    if (xhr.responseJSON && xhr.responseJSON.message) { return xhr.responseJSON.message; }
    if (xhr.status === 0) { return 'Không kết nối được máy chủ'; }
    return 'Lỗi ' + xhr.status + (xhr.statusText ? ' - ' + xhr.statusText : '');
}

function errMsg(err) {
    return (err && err.message) ? err.message : String(err);
}

/** $.ajax dạng Promise: resolve(dữ liệu JSON) hoặc reject(Error(message)) */
function ajax(options) {
    return new Promise(function (resolve, reject) {
        $.ajax(options)
            .done(function (data) { resolve(data); })
            .fail(function (xhr) { reject(new Error(xhrMessage(xhr))); });
    });
}

/** Gọi GraphQL: gql('query { ... }', { biến }) -> resolve(data) hoặc reject(Error) khi có errors */
function gql(query, variables) {
    return ajax({
        url: url('apis/graphql'),
        type: 'POST',
        contentType: 'application/json',
        dataType: 'json',
        data: JSON.stringify({ query: query, variables: variables || {} })
    }).then(function (res) {
        if (res.errors && res.errors.length) {
            throw new Error(res.errors.map(function (e) { return e.message; }).join('; '));
        }
        return res.data;
    });
}

/** Upload 1 file ảnh -> Promise<tên file> (POST /api/upload) */
function uploadFile(file) {
    var fd = new FormData();
    fd.append('file', file);
    return ajax({
        url: url('api/upload'), type: 'POST', dataType: 'json',
        data: fd, cache: false, contentType: false, processData: false
    }).then(function (res) { return res.body; });
}

/** Vẽ phân trang. page tính từ 0. onGo(p) được gọi khi bấm trang p. */
function renderPager($ul, page, totalPages, onGo) {
    $ul.empty();
    if (totalPages <= 1) { return; }

    function item(label, p, disabled, active) {
        var $li = $('<li class="page-item' + (disabled ? ' disabled' : '') + (active ? ' active' : '') + '">' +
            '<a class="page-link" href="#">' + label + '</a></li>');
        $li.on('click', function (e) {
            e.preventDefault();
            if (!disabled && !active) { onGo(p); }
        });
        return $li;
    }

    $ul.append(item('&laquo;', page - 1, page === 0, false));
    var start = Math.max(0, Math.min(page - 2, totalPages - 5));
    var end = Math.min(totalPages, start + 5);
    for (var i = start; i < end; i++) {
        $ul.append(item(i + 1, i, false, i === page));
    }
    $ul.append(item('&raquo;', page + 1, page >= totalPages - 1, false));
}

/** Hiện ảnh xem trước khi chọn file vào <input type=file> */
function bindPreview($input, $img) {
    $input.on('change', function () {
        var f = this.files && this.files[0];
        if (f) { $img.attr('src', URL.createObjectURL(f)); }
    });
}
