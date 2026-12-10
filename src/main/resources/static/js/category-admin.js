/* =====================================================================
 * category-admin.js - CRUD + tìm kiếm + phân trang Category bằng AJAX
 * Cùng 1 giao diện, 2 cách lấy dữ liệu (chọn theo data-mode của #app):
 *   restApi    : RESTful API  /api/category/...   (FormData cho upload, PUT/DELETE như bài giảng)
 *   graphqlApi : GraphQL      /apis/graphql       (ảnh upload trước qua /api/upload, mutation chỉ gửi tên file)
 * ===================================================================== */
$(function () {

    // ======================= REST API =======================
    var restApi = {
        search: function (name, page, size) {
            return ajax({
                url: url('api/category/search'), type: 'GET', dataType: 'json',
                data: { name: name, page: page, size: size }
            }).then(function (res) { return res.body; });
        },
        get: function (id) {
            return ajax({
                url: url('api/category/getCategory'), type: 'POST', dataType: 'json', data: { id: id }
            }).then(function (res) { return res.body; });
        },
        save: function (c) {
            var fd = new FormData();
            fd.append('categoryName', c.categoryName);
            if (c.categoryId) { fd.append('categoryId', c.categoryId); }
            if (c.file) { fd.append('icon', c.file); }
            return ajax({
                url: url(c.categoryId ? 'api/category/updateCategory' : 'api/category/addCategory'),
                type: c.categoryId ? 'PUT' : 'POST',
                dataType: 'json', data: fd,
                cache: false, contentType: false, processData: false   // bắt buộc khi gửi FormData
            }).then(function (res) { return res.message; });
        },
        remove: function (id) {
            return ajax({
                url: url('api/category/deleteCategory?categoryId=' + encodeURIComponent(id)),
                type: 'DELETE', dataType: 'json'
            }).then(function (res) { return res.message; });
        }
    };

    // ======================= GraphQL =======================
    var FIELDS = 'categoryId categoryName icon';
    var graphqlApi = {
        search: function (name, page, size) {
            return gql('query ($name: String, $page: Int, $size: Int) {' +
                ' categoriesSearch(name: $name, page: $page, size: $size) {' +
                ' content { ' + FIELDS + ' } page size totalElements totalPages } }',
                { name: name, page: page, size: size }
            ).then(function (d) { return d.categoriesSearch; });
        },
        get: function (id) {
            return gql('query ($id: ID!) { categoryById(id: $id) { ' + FIELDS + ' } }', { id: id })
                .then(function (d) { return d.categoryById; });
        },
        save: function (c) {
            // 1) có chọn ảnh -> upload trước để lấy tên file; 2) gửi mutation với tên file
            var uploading = c.file ? uploadFile(c.file) : Promise.resolve(null);
            return uploading.then(function (iconName) {
                var input = { categoryName: c.categoryName, icon: iconName };
                if (c.categoryId) {
                    input.categoryId = c.categoryId;
                    return gql('mutation ($category: CategoryInput!) { updateCategory(category: $category) { categoryId } }',
                        { category: input }).then(function () { return 'Cập nhật thành công'; });
                }
                return gql('mutation ($category: CategoryInput!) { createCategory(category: $category) { categoryId } }',
                    { category: input }).then(function () { return 'Thêm thành công'; });
            });
        },
        remove: function (id) {
            return gql('mutation ($id: ID!) { deleteCategoryById(id: $id) { categoryId } }', { id: id })
                .then(function () { return 'Xóa thành công'; });
        }
    };

    var api = $('#app').data('mode') === 'graphql' ? graphqlApi : restApi;

    // ======================= Giao diện =======================
    var state = { name: '', page: 0, size: 5 };
    var modal = new bootstrap.Modal(document.getElementById('categoryModal'));
    var $tbody = $('#tbody');

    /** Tải 1 trang (page tính từ 0) rồi vẽ bảng + phân trang */
    function load(page) {
        state.page = page;
        api.search(state.name, state.page, state.size).then(function (res) {
            // vừa xóa dòng cuối của trang cuối -> lùi về trang trước
            if (res.content.length === 0 && page > 0) {
                return load(Math.max(res.totalPages - 1, 0));
            }
            renderRows(res.content);
            renderPager($('#pager'), res.page, res.totalPages, load);
            $('#info').text(res.totalElements === 0 ? 'Không có dữ liệu'
                : 'Trang ' + (res.page + 1) + '/' + res.totalPages + ' - Tổng ' + res.totalElements + ' Category');
        }).catch(function (e) {
            notify(errMsg(e), 'danger');
        });
    }

    function renderRows(list) {
        if (list.length === 0) {
            $tbody.html('<tr><td colspan="4" class="text-center text-muted py-4">Không có Category nào</td></tr>');
            return;
        }
        var html = '';
        list.forEach(function (c) {
            html += '<tr>' +
                '<td>' + esc(c.categoryId) + '</td>' +
                '<td><img class="thumb" src="' + imgSrc(c.icon) + '" alt=""></td>' +
                '<td>' + esc(c.categoryName) + '</td>' +
                '<td class="text-end text-nowrap">' +
                '<button class="btn btn-outline-primary btn-sm btn-edit" data-id="' + esc(c.categoryId) + '" title="Sửa"><i class="fa fa-pen"></i></button> ' +
                '<button class="btn btn-outline-danger btn-sm btn-delete" data-id="' + esc(c.categoryId) + '" data-name="' + esc(c.categoryName) + '" title="Xóa"><i class="fa fa-trash"></i></button>' +
                '</td></tr>';
        });
        $tbody.html(html);
    }

    // ---- Tìm kiếm ----
    $('#searchForm').on('submit', function (e) {
        e.preventDefault();
        state.name = $('#searchName').val().trim();
        state.size = parseInt($('#pageSize').val(), 10);
        load(0);
    });
    $('#btnReset').on('click', function () {
        $('#searchName').val('');
        $('#searchForm').trigger('submit');
    });
    $('#pageSize').on('change', function () { $('#searchForm').trigger('submit'); });

    // ---- Thêm ----
    function openForm(c) {
        $('#categoryForm')[0].reset();
        $('#categoryId').val(c ? c.categoryId : '');
        $('#categoryName').val(c ? c.categoryName : '');
        $('#preview').attr('src', imgSrc(c ? c.icon : null));
        $('#modalTitle').text(c ? 'Sửa Category' : 'Thêm Category');
        $('#iconHelp').text(c ? 'Không chọn ảnh mới thì giữ icon cũ.' : 'Không bắt buộc.');
        modal.show();
    }
    $('#btnAdd').on('click', function () { openForm(null); });

    // ---- Sửa: lấy dữ liệu mới nhất từ server rồi điền vào form ----
    $tbody.on('click', '.btn-edit', function () {
        api.get($(this).data('id')).then(function (c) {
            if (!c) { notify('Không tìm thấy Category', 'warning'); return; }
            openForm(c);
        }).catch(function (e) { notify(errMsg(e), 'danger'); });
    });

    // ---- Xóa ----
    $tbody.on('click', '.btn-delete', function () {
        var id = $(this).data('id');
        if (!confirm('Xóa Category "' + $(this).data('name') + '"?')) { return; }
        api.remove(id).then(function (msg) {
            notify(msg);
            load(state.page);
        }).catch(function (e) { notify(errMsg(e), 'danger'); });
    });

    // ---- Lưu (thêm hoặc sửa tùy có categoryId hay không) ----
    $('#categoryForm').on('submit', function (e) {
        e.preventDefault();
        var data = {
            categoryId: $('#categoryId').val(),
            categoryName: $('#categoryName').val().trim(),
            file: $('#icon')[0].files[0]
        };
        if (!data.categoryName) {
            notify('Tên Category không được để trống', 'warning');
            return;
        }
        $('#btnSave').prop('disabled', true);
        api.save(data).then(function (msg) {
            modal.hide();
            notify(msg);
            load(data.categoryId ? state.page : 0);   // thêm mới nằm ở đầu danh sách -> về trang 1
        }).catch(function (err) {
            notify(errMsg(err), 'danger');
        }).finally(function () {
            $('#btnSave').prop('disabled', false);
        });
    });

    bindPreview($('#icon'), $('#preview'));
    load(0);
});
