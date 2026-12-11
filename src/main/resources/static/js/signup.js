document.addEventListener('DOMContentLoaded', function () {

    const signupForm = document.querySelector('#signupForm');

    signupForm.addEventListener('submit', async function (event) {

        event.preventDefault();

        const username = signupForm.querySelector('[name="username"]').value;
        const email = signupForm.querySelector('[name="email"]').value;
        const password = signupForm.querySelector('[name="password"]').value;
        const confirmPassword = signupForm.querySelector('[name="confirm-password"]').value;

        if (password !== confirmPassword) {
            alert('The passwords do not match!');
            return;
        }

        const user = {
            username: username,
            email: email,
            password: password
        };

        try {
            const response = await fetch('/req/signup', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(user)
            });

           if (response.ok) {
    window.location.href = '/login';
} else {
    const result = await response.text();
    console.error('Registration failed:', result);
}

        } catch (error) {
            console.error('Registration error:', error);
        }
    });
});