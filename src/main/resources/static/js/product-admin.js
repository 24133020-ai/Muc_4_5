/* =====================================================================
 * product-admin.js - CRUD + tìm kiếm + phân trang Product bằng AJAX
 * Cùng 1 giao diện, 2 cách lấy dữ liệu (chọn theo data-mode của #app):
 *   restApi    : RESTful API  /api/product/...
 *   graphqlApi : GraphQL      /apis/graphql  (ảnh upload trước qua /api/upload, mutation chỉ gửi tên file)
 * ===================================================================== */
$(function () {

    // ======================= REST API =======================
    var restApi = {
        listCategories: function () {
            return ajax({ url: url('api/category'), type: 'GET', dataType: 'json' })
                .then(function (res) { return res.body; });
        },
        search: function (name, categoryId, page, size) {
            var data = { name: name, page: page, size: size };
            if (categoryId) { data.categoryId = categoryId; }
            return ajax({ url: url('api/product/search'), type: 'GET', dataType: 'json', data: data })
                .then(function (res) { return res.body; });
        },
        get: function (id) {
            return ajax({ url: url('api/product/getProduct'), type: 'POST', dataType: 'json', data: { id: id } })
                .then(function (res) { return res.body; });
        },
        save: function (p) {
            var fd = new FormData();
            if (p.productId) { fd.append('productId', p.productId); }
            fd.append('productName', p.productName);
            fd.append('categoryId', p.categoryId);
            fd.append('unitPrice', p.unitPrice);
            fd.append('discount', p.discount);
            fd.append('quantity', p.quantity);
            fd.append('status', p.status);
            fd.append('description', p.description);
            if (p.file) { fd.append('imageFile', p.file); }
            return ajax({
                url: url(p.productId ? 'api/product/updateProduct' : 'api/product/addProduct'),
                type: p.productId ? 'PUT' : 'POST',
                dataType: 'json', data: fd,
                cache: false, contentType: false, processData: false
            }).then(function (res) { return res.message; });
        },
        remove: function (id) {
            return ajax({
                url: url('api/product/deleteProduct?productId=' + encodeURIComponent(id)),
                type: 'DELETE', dataType: 'json'
            }).then(function (res) { return res.message; });
        }
    };

    // ======================= GraphQL =======================
    var FIELDS = 'productId productName quantity unitPrice discount description images createDate status ' +
        'category { categoryId categoryName }';
    var graphqlApi = {
        listCategories: function () {
            return gql('query { categories { categoryId categoryName } }').then(function (d) { return d.categories; });
        },
        search: function (name, categoryId, page, size) {
            return gql('query ($name: String, $categoryId: ID, $page: Int, $size: Int) {' +
                ' productsSearch(name: $name, categoryId: $categoryId, page: $page, size: $size) {' +
                ' content { ' + FIELDS + ' } page size totalElements totalPages } }',
                { name: name, categoryId: categoryId || null, page: page, size: size }
            ).then(function (d) { return d.productsSearch; });
        },
        get: function (id) {
            return gql('query ($id: ID!) { productById(id: $id) { ' + FIELDS + ' } }', { id: id })
                .then(function (d) { return d.productById; });
        },
        save: function (p) {
            var uploading = p.file ? uploadFile(p.file) : Promise.resolve(null);
            return uploading.then(function (imageName) {
                var input = {
                    productName: p.productName,
                    categoryId: p.categoryId,
                    unitPrice: p.unitPrice,
                    discount: p.discount,
                    quantity: p.quantity,
                    status: p.status,
                    description: p.description,
                    images: imageName
                };
                if (p.productId) {
                    input.productId = p.productId;
                    return gql('mutation ($product: ProductInput!) { updateProduct(product: $product) { productId } }',
                        { product: input }).then(function () { return 'Cập nhật thành công'; });
                }
                return gql('mutation ($product: ProductInput!) { createProduct(product: $product) { productId } }',
                    { product: input }).then(function () { return 'Thêm thành công'; });
            });
        },
        remove: function (id) {
            return gql('mutation ($id: ID!) { deleteProductById(id: $id) { productId } }', { id: id })
                .then(function () { return 'Xóa thành công'; });
        }
    };

    var api = $('#app').data('mode') === 'graphql' ? graphqlApi : restApi;

    // ======================= Giao diện =======================
    var state = { name: '', categoryId: '', page: 0, size: 5 };
    var modal = new bootstrap.Modal(document.getElementById('productModal'));
    var $tbody = $('#tbody');
    var categoryCount = 0;

    // Nạp danh sách Category vào ô lọc và ô chọn trong form
    function loadCategories() {
        return api.listCategories().then(function (list) {
            categoryCount = list.length;
            var opts = '';
            list.forEach(function (c) {
                opts += '<option value="' + esc(c.categoryId) + '">' + esc(c.categoryName) + '</option>';
            });
            $('#categoryId').html(opts);
            $('#filterCategory').html('<option value="">-- Tất cả Category --</option>' + opts);
        });
    }

    function load(page) {
        state.page = page;
        api.search(state.name, state.categoryId, state.page, state.size).then(function (res) {
            if (res.content.length === 0 && page > 0) {
                return load(Math.max(res.totalPages - 1, 0));
            }
            renderRows(res.content);
            renderPager($('#pager'), res.page, res.totalPages, load);
            $('#info').text(res.totalElements === 0 ? 'Không có dữ liệu'
                : 'Trang ' + (res.page + 1) + '/' + res.totalPages + ' - Tổng ' + res.totalElements + ' Product');
        }).catch(function (e) {
            notify(errMsg(e), 'danger');
        });
    }

    function renderRows(list) {
        if (list.length === 0) {
            $tbody.html('<tr><td colspan="10" class="text-center text-muted py-4">Không có Product nào</td></tr>');
            return;
        }
        var html = '';
        list.forEach(function (p) {
            var status = Number(p.status) === 1
                ? '<span class="badge bg-success">Đang bán</span>'
                : '<span class="badge bg-secondary">Ngừng bán</span>';
            html += '<tr>' +
                '<td>' + esc(p.productId) + '</td>' +
                '<td><img class="thumb" src="' + imgSrc(p.images) + '" alt=""></td>' +
                '<td>' + esc(p.productName) + '</td>' +
                '<td class="text-end text-nowrap">' + money(p.unitPrice) + '</td>' +
                '<td class="text-end">' + esc(p.discount) + '</td>' +
                '<td class="text-end">' + esc(p.quantity) + '</td>' +
                '<td>' + esc(p.category ? p.category.categoryName : '') + '</td>' +
                '<td>' + status + '</td>' +
                '<td class="small text-nowrap">' + esc(fmtDate(p.createDate)) + '</td>' +
                '<td class="text-end text-nowrap">' +
                '<button class="btn btn-outline-primary btn-sm btn-edit" data-id="' + esc(p.productId) + '" title="Sửa"><i class="fa fa-pen"></i></button> ' +
                '<button class="btn btn-outline-danger btn-sm btn-delete" data-id="' + esc(p.productId) + '" data-name="' + esc(p.productName) + '" title="Xóa"><i class="fa fa-trash"></i></button>' +
                '</td></tr>';
        });
        $tbody.html(html);
    }

    // ---- Tìm kiếm ----
    $('#searchForm').on('submit', function (e) {
        e.preventDefault();
        state.name = $('#searchName').val().trim();
        state.categoryId = $('#filterCategory').val();
        state.size = parseInt($('#pageSize').val(), 10);
        load(0);
    });
    $('#btnReset').on('click', function () {
        $('#searchName').val('');
        $('#filterCategory').val('');
        $('#searchForm').trigger('submit');
    });
    $('#pageSize, #filterCategory').on('change', function () { $('#searchForm').trigger('submit'); });

    // ---- Mở form thêm / sửa ----
    function openForm(p) {
        $('#productForm')[0].reset();
        $('#productId').val(p ? p.productId : '');
        $('#productName').val(p ? p.productName : '');
        $('#unitPrice').val(p ? p.unitPrice : '');
        $('#discount').val(p ? p.discount : 0);
        $('#quantity').val(p ? p.quantity : 0);
        $('#status').val(p ? String(p.status) : '1');
        $('#description').val(p ? p.description : '');
        if (p && p.category) { $('#categoryId').val(String(p.category.categoryId)); }
        $('#preview').attr('src', imgSrc(p ? p.images : null));
        $('#modalTitle').text(p ? 'Sửa Product' : 'Thêm Product');
        $('#imageHelp').text(p ? 'Không chọn ảnh mới thì giữ ảnh cũ.' : 'Không bắt buộc.');
        modal.show();
    }
    $('#btnAdd').on('click', function () {
        if (categoryCount === 0) {
            notify('Hãy tạo ít nhất 1 Category trước khi thêm Product', 'warning');
            return;
        }
        openForm(null);
    });

    // ---- Sửa: lấy dữ liệu mới nhất từ server ----
    $tbody.on('click', '.btn-edit', function () {
        api.get($(this).data('id')).then(function (p) {
            if (!p) { notify('Không tìm thấy Product', 'warning'); return; }
            openForm(p);
        }).catch(function (e) { notify(errMsg(e), 'danger'); });
    });

    // ---- Xóa ----
    $tbody.on('click', '.btn-delete', function () {
        var id = $(this).data('id');
        if (!confirm('Xóa sản phẩm "' + $(this).data('name') + '"?')) { return; }
        api.remove(id).then(function (msg) {
            notify(msg);
            load(state.page);
        }).catch(function (e) { notify(errMsg(e), 'danger'); });
    });

    // ---- Lưu ----
    $('#productForm').on('submit', function (e) {
        e.preventDefault();
        var data = {
            productId: $('#productId').val(),
            productName: $('#productName').val().trim(),
            categoryId: $('#categoryId').val(),
            unitPrice: $('#unitPrice').val(),
            discount: $('#discount').val() || '0',
            quantity: $('#quantity').val() || '0',
            status: $('#status').val(),
            description: $('#description').val().trim(),
            file: $('#imageFile')[0].files[0]
        };
        if (!data.productName) { notify('Tên sản phẩm không được để trống', 'warning'); return; }
        if (!data.categoryId) { notify('Vui lòng chọn Category', 'warning'); return; }
        if (data.unitPrice === '' || Number(data.unitPrice) < 0) { notify('Đơn giá phải là số >= 0', 'warning'); return; }

        // GraphQL cần kiểu số thật (Float/Int); REST gửi chuỗi trong FormData nên vẫn dùng được
        data.unitPrice = Number(data.unitPrice);
        data.discount = Number(data.discount);
        data.quantity = parseInt(data.quantity, 10);
        data.status = parseInt(data.status, 10);

        $('#btnSave').prop('disabled', true);
        api.save(data).then(function (msg) {
            modal.hide();
            notify(msg);
            load(data.productId ? state.page : 0);
        }).catch(function (err) {
            notify(errMsg(err), 'danger');
        }).finally(function () {
            $('#btnSave').prop('disabled', false);
        });
    });

    bindPreview($('#imageFile'), $('#preview'));
    loadCategories().then(function () { load(0); }).catch(function (e) { notify(errMsg(e), 'danger'); });
});
