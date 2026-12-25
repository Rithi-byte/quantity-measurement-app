// The login page and the register page.
const MESSAGES = {
    registered: 'Your account is ready. Log in to continue.',
    loggedOut: 'You are logged out.',
    expired: 'Your login has ended. Log in again.',
    exists: 'This email address already has an account with a password. Log in with the password instead.',
    google: 'Google could not log you in. Try again, or use your password.'
};

function showMessage(text, failed) {
    byId('message').textContent = text;
    byId('message').classList.toggle('failed', failed);
    byId('message').hidden = false;
}

async function logIn() {
    await send('/login', {
        method: 'POST',
        body: new URLSearchParams({username: byId('email').value.trim(), password: byId('password').value})
    });
    location.replace('/');
}

async function register() {
    if (byId('password').value !== byId('repeat').value) {
        throw new Error('The two passwords are not the same');
    }
    await send('/api/v1/auth/register', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({
            name: byId('name').value.trim(),
            email: byId('email').value.trim(),
            password: byId('password').value
        })
    });
    location.replace('login.html?message=registered');
}

const form = document.querySelector('form');
form.addEventListener('submit', async event => {
    event.preventDefault();
    byId('submit').disabled = true;
    try {
        await (form.id === 'login' ? logIn() : register());
    } catch (e) {
        showMessage(e.message, true);
    } finally {
        byId('submit').disabled = false;
    }
});

const query = new URLSearchParams(location.search);
const error = query.get('error');
const text = MESSAGES[error ?? query.get('message')];
if (text) {
    showMessage(text, error !== null);
}

// the Google button appears only when the server has the Google settings
send('/api/v1/auth/options').then(options => byId('google').hidden = !options.google).catch(() => {});
