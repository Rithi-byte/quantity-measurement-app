// Used by every page.
const byId = id => document.getElementById(id);

// the server puts this token in a cookie and expects it back in a header; other websites cannot read it
function csrfHeader() {
    const cookie = document.cookie.split('; ').find(text => text.startsWith('XSRF-TOKEN='));
    return cookie ? {'X-XSRF-TOKEN': decodeURIComponent(cookie.substring('XSRF-TOKEN='.length))} : {};
}

// sends a request, and gives back the JSON answer or throws an error with a message for the page
async function send(path, options = {}) {
    let response;
    try {
        response = await fetch(path, {...options, headers: {...options.headers, ...csrfHeader()}});
    } catch (e) {
        throw new Error('The server is not answering. Check that the application is running.');
    }
    const body = response.status === 204 ? null : await response.json().catch(() => null);
    if (!response.ok) {
        const error = new Error(body?.message ?? 'Something went wrong. Try again.');
        error.status = response.status;
        throw error;
    }
    return body;
}
