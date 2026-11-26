/**
 * CSRF helper shared by all admin pages that issue state-changing
 * fetch() requests (POST/PUT/PATCH/DELETE).
 *
 * Relies on two <meta> tags being present in the page <head>:
 *   <meta name="_csrf" content="...">
 *   <meta name="_csrf_header" content="...">
 * These are populated server-side via Thymeleaf (${_csrf.token} /
 * ${_csrf.headerName}), which Spring Security exposes automatically once
 * CSRF protection is enabled.
 */
function getCsrfToken() {
    const tag = document.querySelector('meta[name="_csrf"]');
    return tag ? tag.getAttribute('content') : null;
}

function getCsrfHeaderName() {
    const tag = document.querySelector('meta[name="_csrf_header"]');
    return tag ? tag.getAttribute('content') : null;
}

/**
 * Thin wrapper around fetch() that automatically attaches the CSRF token
 * header for state-changing requests. Safe to use for GET requests too
 * (the header is simply omitted for GET/HEAD/OPTIONS).
 */
function fetchWithCsrf(url, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const needsCsrf = !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method);

    if (needsCsrf) {
        const token = getCsrfToken();
        const headerName = getCsrfHeaderName();
        if (token && headerName) {
            options.headers = Object.assign({}, options.headers, { [headerName]: token });
        }
    }

    return fetch(url, options);
}
