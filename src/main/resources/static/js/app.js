$(function () {
    // Mobile sidebar toggle
    $('#sidebarToggleBtn').on('click', function () {
        $('#dashboardSidebar').toggleClass('show');
    });

    // Registration role toggle (show company name field only for EMPLOYER)
    function toggleCompanyField() {
        const selectedRole = $('input[name="role"]:checked').val() || $('#roleSelect').val();
        if (selectedRole === 'EMPLOYER') {
            $('#companyNameGroup').slideDown(150);
        } else {
            $('#companyNameGroup').slideUp(150);
        }
    }
    $('input[name="role"], #roleSelect').on('change', toggleCompanyField);
    toggleCompanyField();

    // Confirm action prompt for destructive forms
    $(document).on('submit', 'form[data-confirm]', function (e) {
        const msg = $(this).data('confirm') || 'Are you sure you want to proceed?';
        if (!window.confirm(msg)) {
            e.preventDefault();
        }
    });

    // AJAX Save/Unsave job toggle on job detail/list pages
    $(document).on('click', '.js-ajax-save-btn', function (e) {
        e.preventDefault();
        const $btn = $(this);
        const url = $btn.data('url');
        const csrfToken = $('meta[name="_csrf"]').attr('content');
        const csrfHeader = $('meta[name="_csrf_header"]').attr('content');

        $.ajax({
            url: url,
            type: 'POST',
            beforeSend: function (xhr) {
                if (csrfToken && csrfHeader) {
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                }
            },
            success: function (res) {
                if (res.saved) {
                    $btn.removeClass('btn-outline-primary').addClass('btn-primary');
                    $btn.html('<i class="bi bi-bookmark-fill me-1"></i> Saved');
                } else {
                    $btn.removeClass('btn-primary').addClass('btn-outline-primary');
                    $btn.html('<i class="bi bi-bookmark me-1"></i> Save Job');
                }
            },
            error: function () {
                window.location.href = '/login';
            }
        });
    });

    // Auto-hide dismissible flash alerts after 5 seconds
    setTimeout(function () {
        $('.alert-dismissible').fadeOut(400);
    }, 5000);
});
