/* =====================================================================
 * home.js - Trang home: dùng GraphQL + AJAX
 *   1) Hiển thị tất cả product, giá từ thấp đến cao   -> query productsByPriceAsc
 *   2) Lấy tất cả product của 01 category             -> query productsByCategory(categoryId)
 * ===================================================================== */
$(function () {

    // Các field cần lấy: GraphQL chỉ trả về đúng những field được liệt kê
    var PRODUCT_FIELDS = 'productId productName quantity unitPrice discount description images status ' +
        'category { categoryId categoryName }';

    var Q_ALL = 'query {\n  productsByPriceAsc {\n    ' + PRODUCT_FIELDS + '\n  }\n}';
    var Q_BY_CATEGORY = 'query ($categoryId: ID!) {\n  productsByCategory(categoryId: $categoryId) {\n    ' +
        PRODUCT_FIELDS + '\n  }\n}';
    var Q_CATEGORIES = 'query {\n  categories {\n    categoryId\n    categoryName\n    icon\n  }\n}';

    var $list = $('#categoryList');
    var $grid = $('#productGrid');

    // ---- Category (cột trái) ----
    function loadCategories() {
        gql(Q_CATEGORIES).then(function (data) {
            var html = '<a class="list-group-item list-group-item-action active" data-id="">' +
                '<i class="fa fa-border-all"></i> Tất cả</a>';
            data.categories.forEach(function (c) {
                html += '<a class="list-group-item list-group-item-action" data-id="' + esc(c.categoryId) + '" ' +
                    'data-name="' + esc(c.categoryName) + '">' +
                    '<img src="' + imgSrc(c.icon) + '" alt=""> ' + esc(c.categoryName) + '</a>';
            });
            $list.html(html);
        }).catch(function (e) {
            $list.html('<div class="list-group-item text-danger">' + esc(errMsg(e)) + '</div>');
        });
    }

    // bấm 1 category -> lấy product của category đó
    $list.on('click', '.list-group-item', function (e) {
        e.preventDefault();
        $list.find('.list-group-item').removeClass('active');
        $(this).addClass('active');

        var id = $(this).data('id');
        if (id === '' || id === undefined) {
            loadProducts(null, 'Tất cả sản phẩm');
        } else {
            loadProducts(String(id), $(this).data('name'));
        }
    });

    // ---- Product (cột phải) ----
    function loadProducts(categoryId, title) {
        $('#listTitle').text(title);
        $grid.html('<div class="col-12 text-center text-muted py-5"><div class="spinner-border"></div></div>');

        var request;
        if (categoryId === null) {
            $('#queryText').text(Q_ALL);
            request = gql(Q_ALL).then(function (d) { return d.productsByPriceAsc; });
        } else {
            $('#queryText').text(Q_BY_CATEGORY + '\n\n# variables: { "categoryId": "' + categoryId + '" }');
            request = gql(Q_BY_CATEGORY, { categoryId: categoryId }).then(function (d) { return d.productsByCategory; });
        }

        request.then(renderProducts).catch(function (e) {
            $('#listCount').text('');
            $grid.html('<div class="col-12"><div class="alert alert-danger">' + esc(errMsg(e)) + '</div></div>');
        });
    }

    function renderProducts(products) {
        $('#listCount').text(products.length + ' sản phẩm');
        if (products.length === 0) {
            $grid.html('<div class="col-12"><div class="alert alert-light border text-center">Chưa có sản phẩm nào.</div></div>');
            return;
        }
        var html = '';
        products.forEach(function (p) {
            var soldOut = p.status === 0 || p.quantity <= 0;
            var badge = p.status === 0
                ? '<span class="badge bg-secondary">Ngừng bán</span>'
                : (p.quantity <= 0 ? '<span class="badge bg-warning text-dark">Hết hàng</span>'
                    : '<span class="badge bg-success">Còn ' + esc(p.quantity) + '</span>');
            var discount = p.discount > 0 ? '<div class="small text-success">Giảm giá: ' + esc(p.discount) + '</div>' : '';

            html += '<div class="col-6 col-lg-4">' +
                '<div class="card h-100 shadow-sm product-card' + (soldOut ? ' out-of-stock' : '') + '">' +
                '<img class="card-img-top" src="' + imgSrc(p.images) + '" alt="' + esc(p.productName) + '">' +
                '<div class="card-body d-flex flex-column">' +
                '<div class="small text-muted mb-1">' + esc(p.category ? p.category.categoryName : '') + '</div>' +
                '<h6 class="card-title">' + esc(p.productName) + '</h6>' +
                '<p class="card-text small text-muted flex-grow-1">' + esc(p.description) + '</p>' +
                '<div class="price">' + money(p.unitPrice) + '</div>' + discount +
                '<div class="mt-2">' + badge + '</div>' +
                '</div></div></div>';
        });
        $grid.html(html);
    }

    loadCategories();
    loadProducts(null, 'Tất cả sản phẩm');
});
