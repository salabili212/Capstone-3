// Keep the session in this tab. Only send a bearer token on private requests.
const session = JSON.parse(sessionStorage.getItem('easyshop') || 'null') || {};
function setSession(value = {}) {
    session.token = value.token;
    session.name = value.name;
    sessionStorage.setItem('easyshop', JSON.stringify(session));
}
async function request(path, method = 'GET', body, privateRoute = true) {
    const headers = {};
    if (privateRoute && session.token) headers.Authorization = 'Bearer ' + session.token;
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    const response = await fetch(config.baseUrl + path, {
        method, headers, body: JSON.stringify(body)
    });
    if (!response.ok) {
        const error = new Error('Request failed');
        error.status = response.status;
        error.expired = privateRoute && response.status === 401;
        throw error;
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}
const api = {
    products: params => request('/products?' + params, 'GET', undefined, false),
    categories: () => request('/categories', 'GET', undefined, false),
    login: data => request('/login', 'POST', data, false),
    register: data => request('/register', 'POST', {...data, role:'USER'}, false),
    profile: () => request('/profile'),
    update: data => request('/profile', 'PUT', data),
    cart: () => request('/cart'),
    add: id => request('/cart/products/' + id, 'POST'),
    quantity: (id, quantity) => request('/cart/products/' + id, 'PUT', {quantity}),
    clear: () => request('/cart', 'DELETE'),
    checkout: () => request('/orders', 'POST')
};
